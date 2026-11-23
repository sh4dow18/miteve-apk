package app.miteve.presentation.feature.player

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.domain.usecase.GetContentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val getContent: GetContentUseCase,
    private val errorHandler: ErrorHandler,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val contentId: String = checkNotNull(savedStateHandle["contentId"]) {
        "PlayerViewModel requires contentId"
    }

    private val _uiState = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var player: ExoPlayer? = null

    init {
        load()
    }

    fun onIntent(intent: PlayerIntent) {
        when (intent) {
            is PlayerIntent.TogglePlay -> togglePlay()
            is PlayerIntent.Retry -> load()
        }
    }

    fun playerInstance(): ExoPlayer? = player

    private fun load() {
        viewModelScope.launch {
            _uiState.value = PlayerUiState.Loading
            when (val result = getContent(contentId)) {
                is ApiResult.Success -> {
                    val exoPlayer = ensurePlayer()
                    if (result.data.playbackUrl.isNotBlank()) {
                        exoPlayer.setMediaItem(MediaItem.fromUri(result.data.playbackUrl))
                        exoPlayer.prepare()
                        exoPlayer.play()
                    }
                    _uiState.value = PlayerUiState.Ready(
                        content = result.data,
                        isPlaying = result.data.playbackUrl.isNotBlank(),
                        player = exoPlayer,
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

    private fun ensurePlayer(): ExoPlayer {
        val current = player
        if (current != null) {
            return current
        }
        val created = ExoPlayer.Builder(context).build()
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
        } else {
            current.play()
        }
        _uiState.value = state.copy(isPlaying = current.isPlaying)
    }

    override fun onCleared() {
        player?.release()
        player = null
        super.onCleared()
    }
}
