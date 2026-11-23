package app.miteve.presentation.feature.player

import androidx.media3.exoplayer.ExoPlayer
import app.miteve.domain.model.Content

sealed interface PlayerUiState {
    data object Loading : PlayerUiState

    data class Ready(
        val content: Content,
        val isPlaying: Boolean,
        val player: ExoPlayer?,
    ) : PlayerUiState

    data class Error(val message: String) : PlayerUiState
}

sealed interface PlayerIntent {
    data object TogglePlay : PlayerIntent

    data object Retry : PlayerIntent
}
