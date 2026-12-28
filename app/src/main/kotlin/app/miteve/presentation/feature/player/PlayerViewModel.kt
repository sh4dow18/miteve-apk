package app.miteve.presentation.feature.player

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.domain.model.NextEpisode
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.CreateContinueWatchingUseCase
import app.miteve.domain.usecase.FindLocalDownloadUseCase
import app.miteve.domain.usecase.GetContinueWatchingEntriesUseCase
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.GetEpisodeMetadataUseCase
import app.miteve.domain.usecase.GetNextEpisodeUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetServerProfilePrefsUseCase
import app.miteve.domain.usecase.RemoveContinueWatchingUseCase
import app.miteve.domain.usecase.UpdateContinueWatchingTimeUseCase
import app.miteve.BuildConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

/**
 * Continue-watching mirror of the web `usePlayer.ts`, shared phone/TV:
 * - Counts REAL playback seconds (advancing, not paused).
 * - At 30s it does the initial POST ONCE and saves the returned id
 *   (movies without episodeId; series with the current episode's episodeId).
 * - Then, PUT `continue-watching/{id}/time` every 30s while playing.
 * - Also saves on pause, on seek (jump detected or [PlayerIntent.Seeked])
 *   and on finish. Episode change creates a new VM (new route), with its
 *   own record and id, same as the web's reset by content/episode.
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val getContent: GetContentUseCase,
    private val getSeasons: GetSeasonsUseCase,
    private val getEpisodeMetadata: GetEpisodeMetadataUseCase,
    private val getNextEpisode: GetNextEpisodeUseCase,
    private val createContinueWatching: CreateContinueWatchingUseCase,
    private val updateContinueWatchingTime: UpdateContinueWatchingTimeUseCase,
    private val removeContinueWatching: RemoveContinueWatchingUseCase,
    private val getContinueWatchingEntries: GetContinueWatchingEntriesUseCase,
    private val findLocal: FindLocalDownloadUseCase,
    private val sessionRepository: SessionRepository,
    private val getServerPrefs: GetServerProfilePrefsUseCase,
    private val errorHandler: ErrorHandler,
    private val downloadHolder: DownloadManagerHolder,
    private val pipState: PlayerPipState,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contentId: String = checkNotNull(savedStateHandle["contentId"]) {
        "PlayerViewModel requires contentId"
    }
    // Active episode: starts from the route args; the next episode
    // reloads in the same player by mutating these vars (without leaving the player).
    private var activeSeason: Int = (savedStateHandle.get<String>("season")?.toIntOrNull())
        ?: (savedStateHandle.get<Int>("season") ?: 0)
    private var activeEpisode: Int = (savedStateHandle.get<String>("episode")?.toIntOrNull())
        ?: (savedStateHandle.get<Int>("episode") ?: 0)
    private var activeStartTime: Long = (savedStateHandle.get<String>("time")?.toLongOrNull())
        ?: (savedStateHandle.get<Long>("time") ?: 0L)
    /**
     * Web offline mode (`offline=true` in the route, Downloads only):
     * the player only reads the download, no network.
     */
    private val offlineArg: Boolean =
        savedStateHandle.get<String>("offline")?.toBooleanStrictOrNull() == true

    private val _uiState = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PlayerEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<PlayerEvent> = _events.asSharedFlow()

    private var player: ExoPlayer? = null
    private var trackSelector: DefaultTrackSelector? = null
    private var episodeId: String? = null
    private var listener: Player.Listener? = null
    private var autoplayJob: Job? = null

    private var tvMode: Boolean? = null
    private var pendingInitial: Pair<QualityOption, Boolean>? = null
    // TV SD: pending override to the lowest variant (applied when
    // tracks arrive; see applySdLowestTrack).
    private var pendingSdOverride: Boolean = false
    private var pendingFullHdOverride: Boolean = false
    // Issue #8: some Fire Sticks never render a video frame under Auto
    // (audio plays, position advances, no decoder error surfaces). The
    // watchdog below detects that and falls back once to the lowest track.
    private var videoWatchdogJob: Job? = null
    private var videoFrameRendered: Boolean = false
    private var renderedVideoKey: String? = null
    private var videoFallbackAttempted: Boolean = false

    /** The platform (TV/phone) is confirmed by EntryPoint; applies the initial mapping. */
    fun setTvMode(tv: Boolean) {
        tvMode = tv
        applyPendingInitial()
    }

    private fun applyPendingInitial() {
        val tv = tvMode ?: return
        val pending = pendingInitial ?: return
        pendingInitial = null
        applyTrackSettings(pending.first, pending.second, tv)
    }

    companion object {
        const val AUTOPLAY_SECONDS = 10

        /** Real playback seconds before the initial POST (web: 30). */
        const val CW_CREATE_AFTER_SECONDS = 30

        /** PUT cadence after creating the record (web: 30s). */
        const val CW_PUT_EVERY_SECONDS = 30

        /** Position jump that counts as a seek and forces a save. */
        const val SEEK_SAVE_THRESHOLD_MS = 2_000L

        /** Grace while playing with advancing position before declaring
         *  "no video frame" (issue #8 watchdog). */
        const val VIDEO_FRAME_TIMEOUT_MS = 8_000L

        /** HTTP 404 from the stream host: title manifest/file unavailable. */
        const val HTTP_NOT_FOUND = 404
    }

    // ── Continue-watching (web parity: POST at 30s once + PUT/30s) ──
    private var tickerJob: Job? = null
    private var playedSeconds: Int = 0
    private var cwId: Long? = null
    private var cwCreated: Boolean = false
    // True once playback reached the end: the CW entry is removed and no
    // further save may recreate it (late ticker/seek saves included).
    private var cwFinished: Boolean = false
    // True once the next episode's CW entry at 0 was pre-created (end mark
    // crossed or markEnded): later paths must not POST it again.
    private var nextCwCreatedAtZero: Boolean = false
    private var lastCwPut: Int = 0
    private val cwMutex = Mutex()

    init {
        load()
    }

    fun onIntent(intent: PlayerIntent) {
        when (intent) {
            is PlayerIntent.TogglePlay -> togglePlay()
            is PlayerIntent.Retry -> {
                cancelAutoplay()
                load()
            }
            is PlayerIntent.SkipIntro -> skipIntro()
            is PlayerIntent.SkipRecap -> skipRecap()
            is PlayerIntent.SkipCredits -> markEnded()
            is PlayerIntent.OnEnded -> markEnded()
            is PlayerIntent.PlayNext -> playNext()
            is PlayerIntent.CancelAutoplay -> cancelAutoplay()
            is PlayerIntent.SelectQuality -> selectQuality(intent.option, tv = false)
            is PlayerIntent.SelectTvQuality -> selectQuality(intent.option, tv = true)
            is PlayerIntent.ToggleSubtitles -> toggleSubtitles()
            is PlayerIntent.Seeked -> {
                player?.currentPosition?.let { pos ->
                    // Seeked past the marked end (credits start): drop CW
                    // now instead of saving a position at/past the mark.
                    handleEndMarkCrossed(pos)
                    saveNow(pos)
                }
            }
        }
    }

    fun playerInstance(): ExoPlayer? = player

    fun pipEnter() {
        pipState.enter()
    }

    fun pipExit() {
        pipState.exit()
    }

    private fun streamUrl(contentId: String, season: Int, episode: Int): String {
        val base = BuildConfig.STREAM_HOST.trimEnd('/')
        return if (season > 0 && episode > 0) {
            "$base/$contentId/season-$season/episode-$episode/manifest.mpd"
        } else {
            "$base/$contentId/manifest.mpd"
        }
    }

    private fun load() {
        resetContinueWatching()
        videoWatchdogJob?.cancel()
        videoWatchdogJob = null
        videoFrameRendered = false
        renderedVideoKey = null
        videoFallbackAttempted = false
        if (offlineArg) {
            loadOffline()
            return
        }
        pendingSdOverride = false
        pendingFullHdOverride = false
        viewModelScope.launch {
            _uiState.value = PlayerUiState.Loading
            // Current profile preferences: initial quality/subtitles/auto-skip.
            val prefs = readPrefs()
            val initialQuality = if (prefs.lowQualitySd) QualityOption.SD else QualityOption.AUTO
            val initialSubs = !prefs.subtitlesOff
            when (val result = getContent(contentId)) {
                is ApiResult.Success -> {
                    val contentEndTime = result.data.endTime
                    var epId: String? = null
                    var epTitle: String = ""
                    var skipIntro: Pair<Long, Long>? = null
                    var skipRecap: Pair<Long, Long>? = null
                    var skipCredits: Long? = null
                    var nextEp: app.miteve.domain.model.NextEpisode? = null
                    // Without season/episode in the route (e.g. Play from the
                    // hero on Series): if the content has seasons the first
                    // episode found of the first season it has is resolved,
                    // same as on TV. Movies do not have seasons and stay at
                    // 0 (movie URL).
                    var seasons = emptyList<app.miteve.domain.model.Season>()
                    if (activeSeason <= 0 || activeEpisode <= 0) {
                        seasons = (getSeasons(contentId) as? ApiResult.Success)?.data.orEmpty()
                        val firstSeason = seasons
                            .filter { it.episodes.isNotEmpty() }
                            .minByOrNull { it.seasonNumber }
                        val firstEpisode = firstSeason?.episodes?.firstOrNull()
                        if (firstSeason != null && firstEpisode != null) {
                            activeSeason = firstSeason.seasonNumber
                            activeEpisode = firstEpisode.episodeNumber
                        }
                    }
                    if (activeSeason > 0 && activeEpisode > 0) {
                        if (seasons.isEmpty()) {
                            seasons = (getSeasons(contentId) as? ApiResult.Success)?.data.orEmpty()
                        }
                        val ep = seasons.find { it.seasonNumber == activeSeason }
                            ?.episodes?.find { it.episodeNumber == activeEpisode }
                        epId = ep?.id
                        epTitle = ep?.title.orEmpty()
                        if (epId != null) {
                            val meta = (getEpisodeMetadata(epId) as? ApiResult.Success)?.data
                            if (meta?.beginIntro != null && meta.endIntro != null) {
                                skipIntro = meta.beginIntro to meta.endIntro
                            }
                            if (meta?.beginSummary != null && meta.endSummary != null) {
                                skipRecap = meta.beginSummary to meta.endSummary
                            }
                            // Series: marca = beginCredits de la tabla de episodios (ultimo ep. de ultima temporada
                            // elimina sin crear siguiente). content.endTime es solo peliculas.
                            skipCredits = meta?.beginCredits
                            nextEp = (getNextEpisode(epId) as? ApiResult.Success)?.data
                        }
                    } else {
                        // Movie: no episode row/metadata; the marked end
                        // time lives on the content itself (web EndTime
                        // overlay reads content.endTime). Reaching it
                        // (natural playback or seek) drops the CW entry.
                        skipCredits = contentEndTime
                    }
                    episodeId = epId
                    val local = try {
                        findLocal(contentId, activeSeason, activeEpisode)
                    } catch (_: Exception) {
                        null
                    }
                    // Real offline playback: if there is a complete download, the
                    // MediaItem is limited to the StreamKeys persisted in
                    // Media3's DownloadRequest (the downloaded quality). The URI
                    // is still the manifest, but segments are served
                    // from the cache shared with the DownloadManager (cache-first,
                    // no network when offline). Without saved StreamKeys the
                    // remote manifest is used as before.
                    // Known limitation: the manifest's initial resolution
                    // may hit the network if connected; offline it is served from
                    // the download cache.
                    val offlineItem = try {
                        local?.takeIf { it.localUri.isNotBlank() }?.let { dl ->
                            downloadHolder.manager.downloadIndex.getDownload(dl.key)
                                ?.takeIf { it.state == Download.STATE_COMPLETED }
                                ?.request?.takeIf { it.streamKeys.isNotEmpty() }
                                ?.let { req ->
                                    MediaItem.Builder()
                                        .setUri(req.uri)
                                        .setStreamKeys(req.streamKeys)
                                        .build()
                                }
                        }
                    } catch (_: Exception) {
                        null
                    }
                    val exoPlayer = ensurePlayer()
                    val url = when {
                        local != null && local.localUri.isNotBlank() -> local.localUri
                        result.data.playbackUrl.isNotBlank() -> result.data.playbackUrl
                        else -> streamUrl(contentId, activeSeason, activeEpisode)
                    }
                    exoPlayer.setMediaItem(offlineItem ?: MediaItem.fromUri(url))
                    exoPlayer.prepare()
                    if (activeStartTime > 0) {
                        exoPlayer.seekTo(activeStartTime * 1000)
                    }
                    exoPlayer.play()
                    attachEndedListener(exoPlayer)
                    if (exoPlayer.isPlaying) {
                        startTicker()
                    }
                    // The initial restriction is applied when EntryPoint confirms
                    // the platform (see setTvMode): so TV uses 360p/1080p and
                    // phone keeps its mapping.
                    pendingInitial = initialQuality to initialSubs
                    applyPendingInitial()
                    pipState.syncPlaying(true)
                    _uiState.value = PlayerUiState.Ready(
                        content = result.data,
                        isPlaying = true,
                        player = exoPlayer,
                        season = activeSeason,
                        episode = activeEpisode,
                        startTimeSeconds = activeStartTime,
                        skipIntro = skipIntro,
                        skipRecap = skipRecap,
                        skipCredits = skipCredits,
                        nextEpisode = nextEp,
                        quality = initialQuality,
                        subtitlesEnabled = initialSubs,
                        autoSkip = prefs.autoSkip,
                        episodeTitle = epTitle,
                        isOffline = offlineItem != null,
                    )
                }
                is ApiResult.Error -> {
                    _uiState.value = PlayerUiState.Error(result.message)
                }
                is ApiResult.Loading -> {
                    _uiState.value = PlayerUiState.Loading
                }
            }
        }
    }

    /**
     * Reads the current profile preferences. The server is the source of
     * truth (same as the web: GET /profiles/{id}); if there is network, it syncs
     * and caches locally; if not, it uses the local cache. If there is no profile or
     * reading fails, it returns the default values.
     */
    private suspend fun readPrefs(): app.miteve.domain.model.ProfilePrefs {
        val profileKey = try {
            sessionRepository.session.first().profile?.id
        } catch (_: Exception) {
            null
        } ?: return app.miteve.domain.model.ProfilePrefs()
        return try {
            when (val server = getServerPrefs(profileKey)) {
                is ApiResult.Success -> {
                    try {
                        sessionRepository.saveProfilePrefs(profileKey, server.data)
                    } catch (_: Exception) {
                    }
                    server.data
                }
                else -> sessionRepository.profilePrefs(profileKey).first()
            }
        } catch (_: Exception) {
            try {
                sessionRepository.profilePrefs(profileKey).first()
            } catch (_: Exception) {
                app.miteve.domain.model.ProfilePrefs()
            }
        }
    }

    /**
     * 100% offline player (web: `offline=true`): only uses the MediaItem with
     * uri+streamKeys from Media3's DownloadRequest over the same SimpleCache
     * of the DownloadManager. No remote manifest, no qualities (only one on
     * disk) and no auto-resume: if the download does not exist, error instead of
     * falling back to streaming. No continue-watching ticker (no network).
     */
    private fun loadOffline() {
        viewModelScope.launch {
            _uiState.value = PlayerUiState.Loading
            val dl = try {
                findLocal(contentId, activeSeason, activeEpisode)
            } catch (_: Exception) {
                null
            }
            val request = try {
                dl?.let {
                    downloadHolder.manager.downloadIndex.getDownload(it.key)
                        ?.takeIf { d -> d.state == Download.STATE_COMPLETED }
                        ?.request
                }
            } catch (_: Exception) {
                null
            }
            if (dl == null || request == null) {
                _uiState.value = PlayerUiState.Error("Descarga no encontrada en este dispositivo")
                return@launch
            }
            val exoPlayer = ensurePlayer()
            val offlineItem = MediaItem.Builder()
                .setUri(request.uri)
                .apply { if (request.streamKeys.isNotEmpty()) setStreamKeys(request.streamKeys) }
                .build()
            exoPlayer.setMediaItem(offlineItem)
            exoPlayer.prepare()
            exoPlayer.play()
            attachEndedListener(exoPlayer)
            pipState.syncPlaying(true)
            // Prefs also offline: subtitles and auto-skip (web also
            // respects disableSubtitles/autoSkip; single quality on disk).
            val prefs = readPrefs()
            val initialSubs = !prefs.subtitlesOff
            pendingInitial = QualityOption.AUTO to initialSubs
            applyPendingInitial()
            _uiState.value = PlayerUiState.Ready(
                content = app.miteve.domain.model.Content(
                    id = contentId,
                    title = dl.title,
                    cover = dl.cover,
                ),
                isPlaying = true,
                player = exoPlayer,
                season = activeSeason,
                episode = activeEpisode,
                startTimeSeconds = 0,
                episodeTitle = dl.episodeTitle,
                quality = QualityOption.AUTO,
                subtitlesEnabled = initialSubs,
                autoSkip = prefs.autoSkip,
                isOffline = true,
            )
        }
    }

    private fun attachEndedListener(exo: ExoPlayer) {
        listener?.let { exo.removeListener(it) }
        val l = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) {
                    stopTicker()
                    markEnded()
                }
            }
            override fun onTracksChanged(tracks: Tracks) {
                // New video selection (initial, ABR switch, manual pin):
                // it has not rendered yet, so re-arm the issue #8 watchdog
                // unless this exact track already rendered a frame.
                val videoKey = selectedVideoKey(tracks)
                if (videoKey != null && videoKey != renderedVideoKey) {
                    videoFrameRendered = false
                    armVideoWatchdog()
                }
                // Manifest just resolved: apply the pending override
                // (SD or Full HD) if any, and the subtitle track if
                // enabled and none is selected yet.
                if (pendingSdOverride) {
                    applySdLowestTrack()
                }
                if (pendingFullHdOverride) {
                    applyFullHdHighestTrack()
                }
                ensureSubtitleTrackSelected()
                // Diagnostic: dump tracks to know if the manifest
                // brings text and in what format/language.
                try {
                    val sb = StringBuilder("tracks resolved: ")
                    for (g in 0 until tracks.groups.size) {
                        val group = tracks.groups[g]
                        sb.append("[type=").append(group.type)
                            .append(" selected=").append(group.isSelected)
                            .append(" len=").append(group.length)
                        for (i in 0 until group.length) {
                            val f = group.getTrackFormat(i)
                            sb.append(" {lang=").append(f.language)
                                .append(" mime=").append(f.sampleMimeType)
                                .append(" codecs=").append(f.codecs)
                                .append(" selFlags=").append(f.selectionFlags)
                                .append(" w=").append(f.width)
                                .append(" h=").append(f.height)
                                .append(" fps=").append(f.frameRate)
                                .append(" br=").append(f.bitrate)
                                .append('}')
                        }
                        sb.append("] ")
                    }
                    Log.d("PlayerSubs", sb.toString())
                } catch (_: Exception) {
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    startTicker()
                    armVideoWatchdog()
                } else {
                    stopTicker()
                }
            }

            override fun onRenderedFirstFrame() {
                videoFrameRendered = true
                renderedVideoKey = player?.videoFormat?.let { videoFormatKey(it) }
                videoWatchdogJob?.cancel()
                videoWatchdogJob = null
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError(error)
            }
        }
        listener = l
        exo.addListener(l)
    }

    private fun videoFormatKey(format: Format): String =
        "${format.codecs}|${format.width}x${format.height}|${format.frameRate}|${format.bitrate}"

    private fun selectedVideoKey(tracks: Tracks): String? {
        for (g in 0 until tracks.groups.size) {
            val group = tracks.groups[g]
            if (group.type != C.TRACK_TYPE_VIDEO || !group.isSelected) {
                continue
            }
            for (i in 0 until group.length) {
                val format = group.getTrackFormat(i)
                return videoFormatKey(format)
            }
        }
        return null
    }

    /**
     * Issue #8 watchdog: on some Fire Sticks the selected video track never
     * renders a frame (black video, audio plays, no decoder error), so the
     * player looks healthy while showing nothing. If playback is advancing
     * for [VIDEO_FRAME_TIMEOUT_MS] with no first frame, fall back once to
     * the lowest track (decoder-safe); if that also renders nothing, surface
     * an error instead of a permanent black screen. No-op once the current
     * selection has rendered a frame, and re-armed per new selection.
     */
    private fun armVideoWatchdog() {
        if (videoFrameRendered || videoWatchdogJob?.isActive == true || player == null) {
            return
        }
        videoWatchdogJob = viewModelScope.launch {
            var waitedMs = 0L
            var startPos = player?.currentPosition ?: 0L
            while (true) {
                delay(1_000)
                waitedMs += 1_000
                if (videoFrameRendered) {
                    break
                }
                val p = player ?: break
                if (!p.isPlaying) {
                    break // buffering/paused: resume re-arms via onIsPlayingChanged
                }
                if (waitedMs < VIDEO_FRAME_TIMEOUT_MS) {
                    continue
                }
                if (p.currentPosition - startPos < VIDEO_FRAME_TIMEOUT_MS / 2) {
                    startPos = p.currentPosition
                    waitedMs = 0
                    continue // stalled: restart the grace window
                }
                if (!videoFallbackAttempted) {
                    videoFallbackAttempted = true
                    Log.w(
                        "PlayerSubs",
                        "no video frame while playing (issue #8); falling back " +
                            "to lowest track, selected=${p.videoFormat}",
                    )
                    pendingSdOverride = true
                    applySdLowestTrack()
                    val state = _uiState.value
                    if (state is PlayerUiState.Ready && state.quality != QualityOption.SD) {
                        _uiState.value = state.copy(quality = QualityOption.SD)
                    }
                    startPos = p.currentPosition
                    waitedMs = 0
                    continue // give the lowest track a full grace window
                }
                Log.w(
                    "PlayerSubs",
                    "no video frame even on lowest track (issue #8): ${p.videoFormat}",
                )
                val state = _uiState.value
                if (state is PlayerUiState.Ready) {
                    cancelAutoplay()
                    pipState.syncPlaying(false)
                    _uiState.value = PlayerUiState.Error("No se pudo reproducir el video")
                }
                break
            }
        }
    }

    /** Resets the count/record (new content or episode: new VM/route). */
    private fun resetContinueWatching() {
        stopTicker()
        playedSeconds = 0
        cwId = null
        cwCreated = false
        cwFinished = false
        nextCwCreatedAtZero = false
        lastCwPut = 0
    }

    /**
     * 1s web-style ticker: counts only real playback seconds.
     * Starts on play and dies on pause/finish (resumes on playing
     * again). Breaking the loop on pause avoids hanging tests with
     * advanceUntilIdle, where playback is never real.
     */
    private fun startTicker() {
        if (tickerJob?.isActive == true) {
            return
        }
        tickerJob = viewModelScope.launch {
            var lastPos = player?.currentPosition ?: 0L
            while (true) {
                delay(1_000)
                val p = player ?: break
                if (!p.isPlaying) {
                    break
                }
                playedSeconds++
                val pos = p.currentPosition
                // Reached the marked end time while playing (or a seek while
                // playing jumped past it): drop CW before any save below.
                handleEndMarkCrossed(pos)
                if (kotlin.math.abs(pos - lastPos) > SEEK_SAVE_THRESHOLD_MS) {
                    saveNow(pos)
                }
                lastPos = pos
                if (!cwCreated && playedSeconds >= CW_CREATE_AFTER_SECONDS) {
                    saveNow(pos)
                } else if (cwCreated && cwId != null && playedSeconds - lastCwPut >= CW_PUT_EVERY_SECONDS) {
                    lastCwPut = playedSeconds
                    saveNow(pos)
                }
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    /**
     * Saves the current time: PUT if there is already a record, POST once if
     * not (optimistic flag like the web; if it fails it retries on the next
     * tick). Movies without episodeId; series with the current episode's.
     */
    private fun saveNow(timeMs: Long) {
        if (offlineArg || cwFinished || timeMs < 0) {
            return
        }
        val episodeSnapshot = episodeId
        viewModelScope.launch {
            persistContinueWatching(timeMs, episodeSnapshot)
        }
    }

    private suspend fun persistContinueWatching(timeMs: Long, episodeIdSnapshot: String?) {
        cwMutex.withLock {
            // A save queued before the end must not recreate the entry
            // after markEnded removed it.
            if (cwFinished) return@withLock
            val profileId = try {
                sessionRepository.session.first().profile?.id?.toLongOrNull()
            } catch (_: Exception) {
                null
            } ?: return@withLock
            val timeSec = timeMs / 1000
            val existingId = cwId
            if (cwCreated && existingId != null) {
                try {
                    updateContinueWatchingTime(existingId, timeSec)
                } catch (_: Exception) {
                }
            } else if (!cwCreated) {
                cwCreated = true
                try {
                    when (val res = createContinueWatching(profileId, contentId, episodeIdSnapshot, timeSec)) {
                        is ApiResult.Success -> {
                            val id = res.data
                            if (id != null) {
                                cwId = id
                                lastCwPut = playedSeconds
                            } else {
                                cwCreated = false
                            }
                        }
                        else -> cwCreated = false
                    }
                } catch (_: Exception) {
                    cwCreated = false
                }
            }
        }
    }

    /**
     * Playback position reached the marked end time (credits start), by
     * natural playback or by seek — while the stream itself has not ended.
     * Removes this entry from Continue Watching right away; for series the
     * next episode is pre-created at 0 (guarded against duplicates).
     * Does NOT flip the ended UI: that stays with [markEnded] (stream end
     * or the skip-credits button). Idempotent via [cwFinished]; later
     * saves no-op because removal sets that flag synchronously.
     */
    private fun handleEndMarkCrossed(posMs: Long) {
        if (cwFinished) {
            return
        }
        val state = _uiState.value as? PlayerUiState.Ready ?: return
        if (state.ended) {
            return
        }
        val creditsAt = state.skipCredits ?: return
        if (posMs < creditsAt * 1000) {
            return
        }
        removeFinishedContinueWatching()
        state.nextEpisode?.let { saveNextEpisodeAtZero(it) }
    }

    /**
     * Removes this content/episode's continue-watching entry at the end of
     * playback. Uses the in-session id when known; otherwise (entry from a
     * previous session, VM never reached the 30s POST) looks it up by
     * content+episode. Runs under [cwMutex] so it serializes against any
     * in-flight save, and [cwFinished] blocks later saves from recreating it.
     */
    private fun removeFinishedContinueWatching() {
        if (offlineArg) {
            return
        }
        cwFinished = true
        val episodeSnapshot = episodeId
        viewModelScope.launch {
            cwMutex.withLock {
                val profileId = try {
                    sessionRepository.session.first().profile?.id?.toLongOrNull()
                } catch (_: Exception) {
                    null
                } ?: return@withLock
                val idToRemove = cwId ?: try {
                    (getContinueWatchingEntries(profileId) as? ApiResult.Success)
                        ?.data
                        ?.firstOrNull { entry ->
                            entry.content.id == contentId &&
                                entry.episodeId == episodeSnapshot
                        }
                        ?.id
                } catch (_: Exception) {
                    null
                }
                if (idToRemove != null) {
                    try {
                        removeContinueWatching(idToRemove)
                    } catch (_: Exception) {
                    }
                }
                cwId = null
                cwCreated = false
            }
        }
    }

    /**
     * Pre-creates the next episode's continue-watching at 0 (web mirror: POST
     * before navigating so it shows up in Continue Watching immediately).
     */
    private fun saveNextEpisodeAtZero(next: NextEpisode) {
        if (offlineArg || nextCwCreatedAtZero) {
            return
        }
        nextCwCreatedAtZero = true
        viewModelScope.launch {
            cwMutex.withLock {
                val profileId = try {
                    sessionRepository.session.first().profile?.id?.toLongOrNull()
                } catch (_: Exception) {
                    null
                } ?: return@withLock
                try {
                    createContinueWatching(profileId, contentId, next.episodeId, 0L)
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun ensurePlayer(): ExoPlayer {
        val current = player
        if (current != null) {
            return current
        }
        // Cache-first: offline segments served from disk, misses go to network.
        val cacheDataSource = CacheDataSource.Factory()
            .setCache(downloadHolder.cache)
            .setUpstreamDataSourceFactory(
                DefaultHttpDataSource.Factory().setUserAgent("Miteve"),
            )
        val selector = DefaultTrackSelector(context)
        trackSelector = selector
        val created = ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(cacheDataSource))
            .setTrackSelector(selector)
            .build()
        created.setHandleAudioBecomingNoisy(true)
        player = created
        val ready = _uiState.value as? PlayerUiState.Ready
        applyTrackSettings(ready?.quality ?: QualityOption.AUTO, ready?.subtitlesEnabled ?: true)
        return created
    }

    private fun togglePlay() {
        val current = player ?: return
        val state = _uiState.value
        if (state !is PlayerUiState.Ready) {
            return
        }
        if (current.isPlaying) {
            current.pause()
            saveNow(current.currentPosition)
            _uiState.value = state.copy(isPlaying = false)
            pipState.syncPlaying(false)
        } else {
            if (state.ended) {
                cancelAutoplay()
                // Rewatch: allow continue-watching to register again.
                resetContinueWatching()
                current.seekTo(0)
                _uiState.value = state.copy(ended = false, isPlaying = true, autoplayIn = null)
            } else {
                _uiState.value = state.copy(isPlaying = true)
            }
            current.play()
            pipState.syncPlaying(true)
        }
    }

    private fun skipIntro() {
        val current = player ?: return
        val state = _uiState.value
        if (state !is PlayerUiState.Ready) {
            return
        }
        val end = state.skipIntro?.second ?: return
        current.seekTo(end * 1000)
        saveNow(end * 1000)
    }

    private fun skipRecap() {
        val current = player ?: return
        val state = _uiState.value
        if (state !is PlayerUiState.Ready) {
            return
        }
        val end = state.skipRecap?.second ?: return
        current.seekTo(end * 1000)
        saveNow(end * 1000)
    }

    private fun markEnded() {
        val state = _uiState.value
        if (state is PlayerUiState.Ready && !state.ended) {
            _uiState.value = state.copy(ended = true, isPlaying = false)
            pipState.syncPlaying(false)
            stopTicker()
            // Reached the marked end time: drop the entry from Continue
            // Watching instead of saving the final position (which kept
            // the finished content/episode in the rail). Series: the rail
            // moves to the next episode at 0 right now, even if the user
            // leaves from this screen before autoplay. Movie/finale: the
            // entry just disappears, nothing is created.
            removeFinishedContinueWatching()
            state.nextEpisode?.let { saveNextEpisodeAtZero(it) }
            if (state.nextEpisode != null) {
                startAutoplay()
            }
        }
    }

    private fun playbackError(error: PlaybackException) {
        val state = _uiState.value
        if (state is PlayerUiState.Ready) {
            cancelAutoplay()
            pipState.syncPlaying(false)
            // A 404 from the stream host means this title's manifest/file is
            // missing server-side: say so in user terms instead of leaking a
            // raw numeric code (QA finding: rotating hero 404'd on cold play).
            val message =
                if (hasHttpStatus(error, HTTP_NOT_FOUND)) {
                    "Este contenido no está disponible por el momento"
                } else {
                    "No se pudo reproducir (código ${error.errorCode})"
                }
            _uiState.value = PlayerUiState.Error(message)
        }
    }

    private fun hasHttpStatus(error: Throwable, status: Int): Boolean {
        var cause: Throwable? = error
        while (cause != null) {
            if (cause is HttpDataSource.InvalidResponseCodeException &&
                cause.responseCode == status
            ) {
                return true
            }
            cause = cause.cause
        }
        return false
    }

    private fun startAutoplay() {
        autoplayJob?.cancel()
        autoplayJob = viewModelScope.launch {
            for (second in AUTOPLAY_SECONDS downTo 1) {
                val current = _uiState.value
                if (current !is PlayerUiState.Ready || !current.ended || current.nextEpisode == null) {
                    return@launch
                }
                _uiState.value = current.copy(autoplayIn = second)
                delay(1000)
            }
            val current = _uiState.value
            if (current is PlayerUiState.Ready && current.ended && current.nextEpisode != null) {
                _uiState.value = current.copy(autoplayIn = null)
                playNext()
            }
        }
    }

    /**
     * Next episode without leaving the player: saves the current position and
     * the next episode at 0, changes the active episode and reloads the same
     * player from second 0 (auto-skips apply on their own if the profile has
     * them set).
     */
    private fun playNext() {
        val state = _uiState.value as? PlayerUiState.Ready ?: return
        val next = state.nextEpisode ?: return
        cancelAutoplay()
        val posMs = player?.currentPosition ?: 0L
        val creditsAt = state.skipCredits
        if (!state.ended && creditsAt != null && posMs >= creditsAt * 1000) {
            // "Siguiente episodio" pressed at/after the marked credits
            // start without going through markEnded: drop CW as finished
            // instead of saving the final position.
            removeFinishedContinueWatching()
        } else {
            // No-op when already ended (cwFinished): markEnded removed it.
            saveNow(posMs)
        }
        // Already ended: markEnded created the next episode at 0; don't duplicate.
        if (!state.ended) saveNextEpisodeAtZero(next)
        resetContinueWatching()
        activeSeason = next.seasonNumber
        activeEpisode = next.episodeNumber
        activeStartTime = 0
        load()
    }

    private fun cancelAutoplay() {
        autoplayJob?.cancel()
        autoplayJob = null
        val state = _uiState.value
        if (state is PlayerUiState.Ready && state.autoplayIn != null) {
            _uiState.value = state.copy(autoplayIn = null)
        }
    }

    private fun selectQuality(option: QualityOption, tv: Boolean = false) {
        val state = _uiState.value as? PlayerUiState.Ready ?: return
        // Re-selecting the same option reapplies the pin (ABR may have
        // moved the track); state is only emitted if it changed.
        pendingInitial = null
        // Manual (re)selection gets a fresh issue #8 fallback chance, but a
        // pin resolving to the already-rendered track must not trip the
        // watchdog: keep renderedVideoKey so onTracksChanged only re-arms
        // when the selection actually changes.
        videoWatchdogJob?.cancel()
        videoWatchdogJob = null
        videoFrameRendered = renderedVideoKey != null
        videoFallbackAttempted = false
        if (state.quality != option) {
            _uiState.value = state.copy(quality = option)
        }
        applyTrackSettings(option, state.subtitlesEnabled, tv)
        armVideoWatchdog()
    }

    private fun toggleSubtitles() {
        val state = _uiState.value as? PlayerUiState.Ready ?: return
        _uiState.value = state.copy(subtitlesEnabled = !state.subtitlesEnabled)
        applyTrackSettings(state.quality, !state.subtitlesEnabled)
    }

    private fun applyTrackSettings(option: QualityOption, subtitlesEnabled: Boolean, tv: Boolean = false) {
        val selector = trackSelector ?: return
        val params = selector.buildUponParameters()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !subtitlesEnabled)
        when (option) {
            QualityOption.AUTO -> {
                pendingSdOverride = false
                pendingFullHdOverride = false
                // Cap at the advertised ladder ceiling (1080p): never let ABR
                // pick above it on sticks whose decoder advertises more than
                // it can render (issue #8).
                params.setMaxVideoSize(1920, 1080).clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            }
            // TV: SD = lowest-height variant of the manifest (never fixed
            // 640x360: that cap forced a track that breaks the decoder on
            // low-end TVs). Phone keeps its 480p.
            QualityOption.SD -> if (tv) {
                pendingSdOverride = true
                pendingFullHdOverride = false
                applySubtitleTrack(subtitlesEnabled)
                applySdLowestTrack()
                return
            } else {
                pendingSdOverride = false
                pendingFullHdOverride = false
                params.setMaxVideoSize(854, 480)
            }
            // Manual Full HD fixes the HIGHEST-height variant with explicit
            // override also on mobile (the constraint cap was not enough
            // and ABR could leave it at SD). No 720p cap: the pin rules.
            QualityOption.HD -> {
                pendingSdOverride = false
                pendingFullHdOverride = true
                applySubtitleTrack(subtitlesEnabled)
                applyFullHdHighestTrack()
                return
            }
        }
        selector.setParameters(params.build())
        applySubtitleTrack(subtitlesEnabled)
    }

    /**
     * Applies only the subtitles flag: branches with early `return`
     * bypass the final `setParameters(params.build())` and would lose it.
     * When enabling, it also selects an explicit text track (Spanish >
     * default > first): ExoPlayer's auto-select does not choose any if
     * the manifest does not mark it by default, and that is why nothing was shown.
     */
    private fun applySubtitleTrack(subtitlesEnabled: Boolean) {
        val selector = trackSelector ?: return
        if (!subtitlesEnabled) {
            selector.setParameters(
                selector.buildUponParameters()
                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    .build(),
            )
            return
        }
        selector.setParameters(
            selector.buildUponParameters()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .build(),
        )
        ensureSubtitleTrackSelected()
    }

    /**
     * Ensures a selected text track when subtitles are
     * active and the manifest did not have one chosen yet. No-op if there is already a
     * selection or if disabled.
     */
    private fun ensureSubtitleTrackSelected() {
        val ready = _uiState.value as? PlayerUiState.Ready ?: return
        if (!ready.subtitlesEnabled) {
            return
        }
        val selector = trackSelector ?: return
        val groups = player?.currentTracks?.groups ?: return
        for (g in 0 until groups.size) {
            val group = groups[g]
            if (group.type == C.TRACK_TYPE_TEXT && group.isSelected) {
                return
            }
        }
        var fallbackGroup: TrackGroup? = null
        var fallbackTrack = -1
        var defaultGroup: TrackGroup? = null
        var defaultTrack = -1
        var esGroup: TrackGroup? = null
        var esTrack = -1
        for (g in 0 until groups.size) {
            val group = groups[g]
            if (group.type != C.TRACK_TYPE_TEXT) {
                continue
            }
            for (i in 0 until group.length) {
                val format = group.getTrackFormat(i)
                if (fallbackTrack < 0) {
                    fallbackGroup = group.mediaTrackGroup
                    fallbackTrack = i
                }
                if (defaultTrack < 0 && (format.selectionFlags and C.SELECTION_FLAG_DEFAULT) != 0) {
                    defaultGroup = group.mediaTrackGroup
                    defaultTrack = i
                }
                val lang = format.language
                if (esTrack < 0 && lang != null &&
                    (lang == "es" || lang.startsWith("es-") || lang.startsWith("es_"))
                ) {
                    esGroup = group.mediaTrackGroup
                    esTrack = i
                }
            }
        }
        val selGroup = esGroup ?: defaultGroup ?: fallbackGroup ?: return
        val selTrack = if (selGroup === esGroup) {
            esTrack
        } else if (selGroup === defaultGroup) {
            defaultTrack
        } else {
            fallbackTrack
        }
        selector.setParameters(
            selector.buildUponParameters()
                .setOverrideForType(TrackSelectionOverride(selGroup, selTrack)),
        )
    }

    /**
     * Explicit override to the lowest-height variant available (mirror of the
     * web `pickLowestVariant`: sorts by height and breaks ties by bitrate; with
     * a single track it uses it). If tracks have not arrived yet, it stays pending
     * and is applied in `onTracksChanged`.
     */
    private fun applySdLowestTrack() {
        val selector = trackSelector ?: return
        val groups = player?.currentTracks?.groups
        var bestGroup: TrackGroup? = null
        var bestTrack = -1
        var bestHeight = Int.MAX_VALUE
        var bestBitrate = Int.MAX_VALUE
        if (groups != null) {
            for (g in 0 until groups.size) {
                val group = groups[g]
                if (group.type != C.TRACK_TYPE_VIDEO) {
                    continue
                }
                for (i in 0 until group.length) {
                    val format = group.getTrackFormat(i)
                    val height = if (format.height > 0) format.height else Int.MAX_VALUE
                    val bitrate = if (format.bitrate > 0) format.bitrate else Int.MAX_VALUE
                    if (height < bestHeight || (height == bestHeight && bitrate < bestBitrate)) {
                        bestGroup = group.mediaTrackGroup
                        bestTrack = i
                        bestHeight = height
                        bestBitrate = bitrate
                    }
                }
            }
        }
        val group = bestGroup
        if (group == null || bestTrack < 0) {
            return
        }
        pendingSdOverride = false
        selector.setParameters(
            selector.buildUponParameters()
                .setOverrideForType(TrackSelectionOverride(group, bestTrack)),
        )
    }

    /**
     * Explicit override to the HIGHEST-height variant available (mirror of
     * [applySdLowestTrack]: sorts by height and breaks ties by bitrate; with
     * a single track it uses it). If tracks have not arrived yet, it stays pending
     * in `pendingFullHdOverride` and is applied in `onTracksChanged`.
     */
    private fun applyFullHdHighestTrack() {
        val selector = trackSelector ?: return
        val groups = player?.currentTracks?.groups
        var bestGroup: TrackGroup? = null
        var bestTrack = -1
        var bestHeight = -1
        var bestBitrate = -1
        if (groups != null) {
            for (g in 0 until groups.size) {
                val group = groups[g]
                if (group.type != C.TRACK_TYPE_VIDEO) {
                    continue
                }
                for (i in 0 until group.length) {
                    val format = group.getTrackFormat(i)
                    val height = if (format.height > 0) format.height else -1
                    val bitrate = if (format.bitrate > 0) format.bitrate else -1
                    if (height > bestHeight || (height == bestHeight && bitrate > bestBitrate)) {
                        bestGroup = group.mediaTrackGroup
                        bestTrack = i
                        bestHeight = height
                        bestBitrate = bitrate
                    }
                }
            }
        }
        val group = bestGroup
        if (group == null || bestTrack < 0) {
            return
        }
        pendingFullHdOverride = false
        selector.setParameters(
            selector.buildUponParameters()
                .setOverrideForType(TrackSelectionOverride(group, bestTrack)),
        )
    }

    override fun onCleared() {
        autoplayJob?.cancel()
        autoplayJob = null
        videoWatchdogJob?.cancel()
        videoWatchdogJob = null
        stopTicker()
        player?.let {
            try {
                val pos = it.currentPosition
                if (pos > 0) {
                    val episodeSnapshot = episodeId
                    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                        persistContinueWatching(pos, episodeSnapshot)
                    }
                }
            } catch (_: Exception) {
            }
            listener?.let { l -> it.removeListener(l) }
            it.release()
        }
        player = null
        super.onCleared()
    }
}
