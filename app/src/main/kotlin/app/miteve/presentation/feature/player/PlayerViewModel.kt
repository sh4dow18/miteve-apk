package app.miteve.presentation.feature.player

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.CreateContinueWatchingUseCase
import app.miteve.domain.usecase.FindLocalDownloadUseCase
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.GetEpisodeMetadataUseCase
import app.miteve.domain.usecase.GetNextEpisodeUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetServerProfilePrefsUseCase
import app.miteve.domain.usecase.UpdateContinueWatchingTimeUseCase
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

/**
 * Continue-watching espejo de `usePlayer.ts` web, compartido phone/TV:
 * - Cuenta segundos de reproducción REAL (avanzando, no pausado).
 * - A los 30s hace el POST inicial UNA sola vez y guarda el id devuelto
 *   (películas sin episodeId; series con el episodeId del capítulo actual).
 * - Después, PUT `continue-watching/{id}/time` cada 30s mientras reproduce.
 * - Guarda además al pausar, al hacer seek (salto detectado o [PlayerIntent.Seeked])
 *   y al terminar. El cambio de capítulo crea un VM nuevo (nueva ruta), con su
 *   propio registro e id, igual que el reset por contenido/episodio de la web.
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val getContent: GetContentUseCase,
    private val getSeasons: GetSeasonsUseCase,
    private val getEpisodeMetadata: GetEpisodeMetadataUseCase,
    private val getNextEpisode: GetNextEpisodeUseCase,
    private val createContinueWatching: CreateContinueWatchingUseCase,
    private val updateContinueWatchingTime: UpdateContinueWatchingTimeUseCase,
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
    // Capítulo activo: arranca de los args de la ruta; el siguiente capítulo
    // recarga en el mismo player mutando estas vars (sin salir del player).
    private var activeSeason: Int = (savedStateHandle.get<String>("season")?.toIntOrNull())
        ?: (savedStateHandle.get<Int>("season") ?: 0)
    private var activeEpisode: Int = (savedStateHandle.get<String>("episode")?.toIntOrNull())
        ?: (savedStateHandle.get<Int>("episode") ?: 0)
    private var activeStartTime: Long = (savedStateHandle.get<String>("time")?.toLongOrNull())
        ?: (savedStateHandle.get<Long>("time") ?: 0L)
    /**
     * Modo offline de la web (`offline=true` en la ruta, solo Descargas):
     * el player solo lee la descarga, sin red.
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
    // SD TV: override pendiente a la variante más baja (se aplica al llegar
    // los tracks; ver applySdLowestTrack).
    private var pendingSdOverride: Boolean = false
    private var pendingFullHdOverride: Boolean = false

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

        /** Segundos de reproducción real antes del POST inicial (web: 30). */
        const val CW_CREATE_AFTER_SECONDS = 30

        /** Cadencia del PUT tras crear el registro (web: 30s). */
        const val CW_PUT_EVERY_SECONDS = 30

        /** Tiempo reportado en el POST inicial (web: literal 30). */
        const val CW_CREATE_TIME_MS = 30_000L

        /** Salto de posición que cuenta como seek y fuerza guardado. */
        const val SEEK_SAVE_THRESHOLD_MS = 2_000L
    }

    // ── Continue-watching (paridad web: POST a los 30s una vez + PUT/30s) ──
    private var tickerJob: Job? = null
    private var playedSeconds: Int = 0
    private var cwId: Long? = null
    private var cwCreated: Boolean = false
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
                player?.currentPosition?.let { saveNow(it) }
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
        if (offlineArg) {
            loadOffline()
            return
        }
        pendingSdOverride = false
        pendingFullHdOverride = false
        viewModelScope.launch {
            _uiState.value = PlayerUiState.Loading
            // Preferencias del perfil actual: calidad/subtítulos/auto-skip iniciales.
            val prefs = readPrefs()
            val initialQuality = if (prefs.lowQualitySd) QualityOption.SD else QualityOption.AUTO
            val initialSubs = !prefs.subtitlesOff
            when (val result = getContent(contentId)) {
                is ApiResult.Success -> {
                    var epId: String? = null
                    var epTitle: String = ""
                    var skipIntro: Pair<Long, Long>? = null
                    var skipRecap: Pair<Long, Long>? = null
                    var skipCredits: Long? = null
                    var nextEp: app.miteve.domain.model.NextEpisode? = null
                    // Sin temporada/episodio en la ruta (p. ej. Reproducir del
                    // hero en Series): si el contenido tiene temporadas se
                    // resuelve el primer capítulo encontrado de la primera
                    // temporada que posea, igual que en TV. Las películas no
                    // tienen temporadas y quedan en 0 (URL de película).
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
                            skipCredits = meta?.beginCredits
                            nextEp = (getNextEpisode(epId) as? ApiResult.Success)?.data
                        }
                    }
                    episodeId = epId
                    val local = try {
                        findLocal(contentId, activeSeason, activeEpisode)
                    } catch (_: Exception) {
                        null
                    }
                    // Reproducción offline real: si hay descarga completa, el
                    // MediaItem se limita a los StreamKeys persistidos en el
                    // DownloadRequest de Media3 (la calidad descargada). El URI
                    // sigue siendo el manifiesto, pero los segmentos se sirven
                    // del caché compartido con el DownloadManager (cache-first,
                    // sin red cuando está offline). Sin StreamKeys guardados se
                    // usa el manifiesto remoto como antes.
                    // Límite conocido: la resolución inicial del manifiesto
                    // puede tocar red si hay conexión; offline se sirve del
                    // caché de descarga.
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
     * Lee las preferencias del perfil actual. El servidor es la fuente de la
     * verdad (igual que la web: GET /profiles/{id}); si hay red, sincroniza
     * y cachea en local; si no, usa el caché local. Si no hay perfil o falla
     * la lectura, devuelve los valores por defecto.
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
     * Player 100% offline (web: `offline=true`): solo usa el MediaItem con
     * uri+streamKeys del DownloadRequest de Media3 sobre el mismo SimpleCache
     * del DownloadManager. Sin manifiesto remoto, sin calidades (una sola en
     * disco) y sin auto-resume: si la descarga no existe, error en vez de
     * caer a streaming. Sin ticker de continue-watching (sin red).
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
            // Prefs también en offline: subtítulos y auto-skip (web también
            // respeta disableSubtitles/autoSkip; calidad única en disco).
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
                // Manifiesto recién resuelto: aplicar el override pendiente
                // (SD o Full HD) si lo hay, y la pista de subtítulos si van
                // activos y aún no hay ninguna seleccionada.
                if (pendingSdOverride) {
                    applySdLowestTrack()
                }
                if (pendingFullHdOverride) {
                    applyFullHdHighestTrack()
                }
                ensureSubtitleTrackSelected()
                // Diagnóstico: volcar pistas para saber si el manifiesto
                // trae texto y en qué formato/idioma.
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
                } else {
                    stopTicker()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError(error)
            }
        }
        listener = l
        exo.addListener(l)
    }

    /** Resetea el conteo/registro (nuevo contenido o capítulo: nuevo VM/ruta). */
    private fun resetContinueWatching() {
        stopTicker()
        playedSeconds = 0
        cwId = null
        cwCreated = false
        lastCwPut = 0
    }

    /**
     * Ticker de 1s estilo web: cuenta solo segundos de reproducción real.
     * Arranca al reproducir y muere al pausar/terminar (se reanuda al volver
     * a reproducir). Romper el bucle al pausar evita colgar tests con
     * advanceUntilIdle, donde el playback nunca es real.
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
                if (kotlin.math.abs(pos - lastPos) > SEEK_SAVE_THRESHOLD_MS) {
                    saveNow(pos)
                }
                lastPos = pos
                if (!cwCreated && playedSeconds >= CW_CREATE_AFTER_SECONDS) {
                    saveNow(CW_CREATE_TIME_MS)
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
     * Guarda el tiempo actual: PUT si ya hay registro, POST una sola vez si
     * no (flag optimista como la web; si falla se reintenta en el siguiente
     * tick). Películas sin episodeId; series con el del capítulo actual.
     */
    private fun saveNow(timeMs: Long) {
        if (offlineArg || timeMs < 0) {
            return
        }
        viewModelScope.launch {
            cwMutex.withLock {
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
                        when (val res = createContinueWatching(profileId, contentId, episodeId, timeSec)) {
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
            val pos = player?.currentPosition ?: C.TIME_UNSET
            val duration = player?.duration ?: C.TIME_UNSET
            val endMs = when {
                pos != C.TIME_UNSET && pos > 0 -> pos
                duration != C.TIME_UNSET && duration > 0 -> duration
                else -> -1L
            }
            if (endMs > 0) {
                saveNow(endMs)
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
                playNext()
            }
        }
    }

    /**
     * Siguiente capítulo sin salir del player: guarda la posición actual,
     * cambia el capítulo activo y recarga el mismo player desde el segundo 0
     * (los auto-skips se aplican solos si el perfil los tiene puestos).
     */
    private fun playNext() {
        val state = _uiState.value as? PlayerUiState.Ready ?: return
        val next = state.nextEpisode ?: return
        cancelAutoplay()
        saveNow(player?.currentPosition ?: 0L)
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
        // Re-seleccionar la misma opción reaplica el pin (el ABR puede haber
        // movido la pista); solo se emite estado si cambió.
        pendingInitial = null
        if (state.quality != option) {
            _uiState.value = state.copy(quality = option)
        }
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
            QualityOption.AUTO -> {
                pendingSdOverride = false
                pendingFullHdOverride = false
                params.clearVideoSizeConstraints().clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            }
            // TV: SD = variante de menor altura del manifiesto (nunca 640x360
            // fijo: ese cap forzaba una pista que rompe el decoder en TV de
            // gama baja). Phone conserva su 480p.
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
            // Full HD manual fija la variante de MAYOR altura con override
            // explícito también en móvil (el tope por constraints no bastaba
            // y el ABR podía dejarlo en SD). Sin tope 720p: el pin manda.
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
     * Aplica solo el flag de subtítulos: las ramas con `return` anticipado
     * eluden el `setParameters(params.build())` final y lo perderían.
     * Al activar, además selecciona pista de texto explícita (español >
     * default > primera): el auto-select de ExoPlayer no elige ninguna si
     * el manifiesto no la marca por defecto, y por eso no se veía nada.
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
     * Garantiza una pista de texto seleccionada cuando los subtítulos están
     * activos y el manifiesto aún no tenía ninguna elegida. No-op si ya hay
     * selección o si están desactivados.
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
     * Override explícito a la variante de menor altura disponible (espejo del
     * `pickLowestVariant` web: ordena por altura y desempata por bitrate; con
     * una sola pista la usa). Si los tracks aún no llegaron, queda pendiente
     * y se aplica en `onTracksChanged`.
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
     * Override explícito a la variante de MAYOR altura disponible (espejo de
     * [applySdLowestTrack]: ordena por altura y desempata por bitrate; con
     * una sola pista la usa). Si los tracks aún no llegaron, queda pendiente
     * en `pendingFullHdOverride` y se aplica en `onTracksChanged`.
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
        stopTicker()
        player?.let {
            try {
                if (it.currentPosition > 0) {
                    saveNow(it.currentPosition)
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
