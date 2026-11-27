package app.miteve.presentation.feature.player

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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

    private var player: ExoPlayer? = null
    private var episodeId: String? = null
    private var listener: Player.Listener? = null

    init {
        load()
    }

    fun onIntent(intent: PlayerIntent) {
        when (intent) {
            is PlayerIntent.TogglePlay -> togglePlay()
            is PlayerIntent.Retry -> load()
            is PlayerIntent.SkipIntro -> skipIntro()
            is PlayerIntent.OnEnded -> markEnded()
        }
    }

    fun playerInstance(): ExoPlayer? = player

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
        val created = ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(cacheDataSource))
            .build()
        player = created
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
        } else {
            if (state.ended) {
                current.seekTo(0)
                _uiState.value = state.copy(ended = false, isPlaying = true)
            } else {
                _uiState.value = state.copy(isPlaying = true)
            }
            current.play()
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
            val duration = player?.duration ?: C.TIME_UNSET
            if (duration != C.TIME_UNSET && duration > 0) {
                saveProgress(duration / 1000)
            }
        }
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
