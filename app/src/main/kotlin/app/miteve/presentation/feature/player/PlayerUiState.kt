package app.miteve.presentation.feature.player

import androidx.media3.exoplayer.ExoPlayer
import app.miteve.domain.model.Content
import app.miteve.domain.model.NextEpisode

sealed interface PlayerUiState {
    data object Loading : PlayerUiState

    data class Ready(
        val content: Content,
        val isPlaying: Boolean,
        val player: ExoPlayer?,
        val season: Int = 0,
        val episode: Int = 0,
        val startTimeSeconds: Long = 0,
        val skipIntro: Pair<Long, Long>? = null,
        val skipCredits: Long? = null,
        val ended: Boolean = false,
        val nextEpisode: NextEpisode? = null,
    ) : PlayerUiState

    data class Error(val message: String) : PlayerUiState
}

sealed interface PlayerIntent {
    data object TogglePlay : PlayerIntent

    data object Retry : PlayerIntent

    data object SkipIntro : PlayerIntent

    data object OnEnded : PlayerIntent
}
