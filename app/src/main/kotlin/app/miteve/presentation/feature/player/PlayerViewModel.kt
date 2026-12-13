package app.miteve.presentation.feature.player

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.FindLocalDownloadUseCase
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.GetEpisodeMetadataUseCase
import app.miteve.domain.usecase.GetNextEpisodeUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.TrackProgressUseCase
import app.vercel.miteve.twa.BuildConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val getContent: GetContentUseCase,
    private val getSeasons: GetSeasonsUseCase,
    private val getEpisodeMetadata: GetEpisodeMetadataUseCase,
    private val getNextEpisode: GetNextEpisodeUseCase,
    private val trackProgress: TrackProgressUseCase,
    private val findLocal: FindLocalDownloadUseCase,
    private val sessionRepository: SessionRepository,
    private val errorHandler: ErrorHandler,
    private val downloadHolder: DownloadManagerHolder,
    private val pipState: PlayerPipState,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contentId: String = checkNotNull(savedStateHandle["contentId"]) {
        "PlayerViewModel requires contentId"
    }
    private val seasonArg: Int = (savedStateHandle.get<String>("season")?.toIntOrNull())
        ?: (savedStateHandle.get<Int>("season") ?: 0)
    private val episodeArg: Int = (savedStateHandle.get<String>("episode")?.toIntOrNull())
        ?: (savedStateHandle.get<Int>("episode") ?: 0)
    private val startTimeArg: Long = (savedStateHandle.get<String>("time")?.toLongOrNull())
        ?: (savedStateHandle.get<Long>("time") ?: 0L)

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

    /** La plataforma (TV/phone) la confirma EntryPoint; aplica el mapeo inicial. */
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
    }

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
            is PlayerIntent.SkipCredits -> markEnded()
            is PlayerIntent.OnEnded -> markEnded()
            is PlayerIntent.PlayNext -> playNext()
            is PlayerIntent.CancelAutoplay -> cancelAutoplay()
            is PlayerIntent.SelectQuality -> selectQuality(intent.option, tv = false)
            is PlayerIntent.SelectTvQuality -> selectQuality(intent.option, tv = true)
            is PlayerIntent.ToggleSubtitles -> toggleSubtitles()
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
        viewModelScope.launch {
            _uiState.value = PlayerUiState.Loading
            // Preferencias del perfil actual: calidad/subtítulos iniciales.
            val profileKey = try {
                sessionRepository.session.first().profile?.id
            } catch (_: Exception) {
                null
            }
            val prefs = profileKey?.let {
                try {
                    sessionRepository.profilePrefs(it).first()
                } catch (_: Exception) {
                    null
                }
            } ?: app.miteve.domain.model.ProfilePrefs()
            val initialQuality = if (prefs.lowQualitySd) QualityOption.SD else QualityOption.AUTO
            val initialSubs = !prefs.subtitlesOff
            when (val result = getContent(contentId)) {
                is ApiResult.Success -> {
                    var epId: String? = null
                    var skipIntro: Pair<Long, Long>? = null
                    var skipCredits: Long? = null
                    var nextEp: app.miteve.domain.model.NextEpisode? = null
                    if (seasonArg > 0 && episodeArg > 0) {
                        val seasons = (getSeasons(contentId) as? ApiResult.Success)?.data.orEmpty()
                        val ep = seasons.find { it.seasonNumber == seasonArg }
                            ?.episodes?.find { it.episodeNumber == episodeArg }
                        epId = ep?.id
                        if (epId != null) {
                            val meta = (getEpisodeMetadata(epId) as? ApiResult.Success)?.data
                            if (meta?.beginIntro != null && meta.endIntro != null) {
                                skipIntro = meta.beginIntro to meta.endIntro
                            }
                            skipCredits = meta?.beginCredits
                            nextEp = (getNextEpisode(epId) as? ApiResult.Success)?.data
                        }
                    }
                    episodeId = epId
                    val local = try {
                        findLocal(contentId, seasonArg, episodeArg)
                    } catch (_: Exception) {
                        null
                    }
                    val exoPlayer = ensurePlayer()
                    val url = when {
                        local != null && local.localUri.isNotBlank() -> local.localUri
                        result.data.playbackUrl.isNotBlank() -> result.data.playbackUrl
                        else -> streamUrl(contentId, seasonArg, episodeArg)
                    }
                    exoPlayer.setMediaItem(MediaItem.fromUri(url))
                    exoPlayer.prepare()
                    if (startTimeArg > 0) {
                        exoPlayer.seekTo(startTimeArg * 1000)
                    }
                    exoPlayer.play()
                    attachEndedListener(exoPlayer)
                    // La restricción inicial se aplica cuando EntryPoint confirma
                    // la plataforma (ver setTvMode): así TV usa 360p/1080p y
                    // phone conserva su mapeo.
                    pendingInitial = initialQuality to initialSubs
                    applyPendingInitial()
                    pipState.syncPlaying(true)
                    _uiState.value = PlayerUiState.Ready(
                        content = result.data,
                        isPlaying = true,
                        player = exoPlayer,
                        season = seasonArg,
                        episode = episodeArg,
                        startTimeSeconds = startTimeArg,
                        skipIntro = skipIntro,
                        skipCredits = skipCredits,
                        nextEpisode = nextEp,
                        quality = initialQuality,
                        subtitlesEnabled = initialSubs,
                        autoSkip = prefs.autoSkip,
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

    private fun attachEndedListener(exo: ExoPlayer) {
        listener?.let { exo.removeListener(it) }
        val l = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) {
                    markEnded()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError(error)
            }
        }
        listener = l
        exo.addListener(l)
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
            saveProgress(current.currentPosition / 1000)
            _uiState.value = state.copy(isPlaying = false)
            pipState.syncPlaying(false)
        } else {
            if (state.ended) {
                cancelAutoplay()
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
    }

    private fun markEnded() {
        val state = _uiState.value
        if (state is PlayerUiState.Ready && !state.ended) {
            _uiState.value = state.copy(ended = true, isPlaying = false)
            pipState.syncPlaying(false)
            val duration = player?.duration ?: C.TIME_UNSET
            if (duration != C.TIME_UNSET && duration > 0) {
                saveProgress(duration / 1000)
            }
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
            _uiState.value = PlayerUiState.Error("No se pudo reproducir (código ${error.errorCode})")
        }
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
                _events.emit(PlayerEvent.Next(current.nextEpisode.seasonNumber, current.nextEpisode.episodeNumber))
            }
        }
    }

    private fun playNext() {
        val state = _uiState.value as? PlayerUiState.Ready ?: return
        val next = state.nextEpisode ?: return
        cancelAutoplay()
        viewModelScope.launch {
            _events.emit(PlayerEvent.Next(next.seasonNumber, next.episodeNumber))
        }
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
        if (state.quality == option) {
            return
        }
        // La elección explícita del usuario gana al mapeo inicial pendiente.
        pendingInitial = null
        _uiState.value = state.copy(quality = option)
        applyTrackSettings(option, state.subtitlesEnabled, tv)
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
            QualityOption.AUTO -> params.clearVideoSizeConstraints()
            // TV: 360p / 1080p fijos; phone conserva 480p / 720p.
            QualityOption.SD -> if (tv) params.setMaxVideoSize(640, 360) else params.setMaxVideoSize(854, 480)
            QualityOption.HD -> if (tv) params.setMaxVideoSize(1920, 1080) else params.setMaxVideoSize(1280, 720)
        }
        selector.setParameters(params.build())
    }

    private fun saveProgress(timeSeconds: Long) {
        viewModelScope.launch {
            try {
                val profileId = sessionRepository.session.first().profile?.id?.toLongOrNull() ?: return@launch
                if (timeSeconds <= 0) {
                    return@launch
                }
                trackProgress(profileId, contentId, episodeId, timeSeconds)
            } catch (_: Exception) {
            }
        }
    }

    override fun onCleared() {
        autoplayJob?.cancel()
        autoplayJob = null
        player?.let {
            try {
                if (it.currentPosition > 0 && it.duration > 0) {
                    saveProgress(it.currentPosition / 1000)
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
