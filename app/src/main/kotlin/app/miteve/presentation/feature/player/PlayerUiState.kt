package app.miteve.presentation.feature.player

import androidx.media3.exoplayer.ExoPlayer
import app.miteve.domain.model.Content
import app.miteve.domain.model.NextEpisode

enum class QualityOption(val label: String) {
    AUTO("Automática"),
    SD("SD (480p)"),
    HD("HD (720p)"),
}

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
        val skipRecap: Pair<Long, Long>? = null,
        val skipCredits: Long? = null,
        val ended: Boolean = false,
        val nextEpisode: NextEpisode? = null,
        val autoplayIn: Int? = null,
        val quality: QualityOption = QualityOption.AUTO,
        val subtitlesEnabled: Boolean = true,
        /** Auto-skip intros (TV) using EpisodeMetadata; see ProfilePrefs. */
        val autoSkip: Boolean = false,
        /**
         * Title of the episode being played (from the season list already
         * loaded when opening the player; no extra call to the domain).
         */
        val episodeTitle: String = "",
        /**
         * Offline mode: the MediaItem was built with uri+streamKeys from the
         * DownloadRequest (only the downloaded quality). With a single quality
         * on disk there is nothing to change: the quality button is hidden.
         */
        val isOffline: Boolean = false,
    ) : PlayerUiState

    data class Error(val message: String) : PlayerUiState
}

sealed interface PlayerIntent {
    data object TogglePlay : PlayerIntent

    /** A manual seek (TV) just moved the position: save current time. */
    data object Seeked : PlayerIntent

    data object Retry : PlayerIntent

    data object SkipIntro : PlayerIntent

    data object SkipRecap : PlayerIntent

    data object SkipCredits : PlayerIntent

    data object OnEnded : PlayerIntent

    data object PlayNext : PlayerIntent

    data object CancelAutoplay : PlayerIntent

    data class SelectQuality(val option: QualityOption) : PlayerIntent

    /** TV only: SD = lowest variant of the manifest; Full HD = 1080p cap. */
    data class SelectTvQuality(val option: QualityOption) : PlayerIntent

    data object ToggleSubtitles : PlayerIntent
}

sealed interface PlayerEvent {
    data class Next(val season: Int, val episode: Int) : PlayerEvent
}
