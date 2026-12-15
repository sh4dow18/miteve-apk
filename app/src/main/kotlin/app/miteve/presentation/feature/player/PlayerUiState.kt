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
        /** Auto-saltar intros (TV) usando EpisodeMetadata; ver ProfilePrefs. */
        val autoSkip: Boolean = false,
        /**
         * Título del capítulo en reproducción (de la lista de temporadas ya
         * cargada al abrir el player; sin llamada extra al dominio).
         */
        val episodeTitle: String = "",
        /**
         * Modo offline: el MediaItem se armó con uri+streamKeys del
         * DownloadRequest (solo la calidad descargada). Con una sola calidad
         * en disco no hay nada que cambiar: el botón de calidad se oculta.
         */
        val isOffline: Boolean = false,
    ) : PlayerUiState

    data class Error(val message: String) : PlayerUiState
}

sealed interface PlayerIntent {
    data object TogglePlay : PlayerIntent

    /** Un seek manual (TV) acaba de mover la posición: guardar tiempo actual. */
    data object Seeked : PlayerIntent

    data object Retry : PlayerIntent

    data object SkipIntro : PlayerIntent

    data object SkipRecap : PlayerIntent

    data object SkipCredits : PlayerIntent

    data object OnEnded : PlayerIntent

    data object PlayNext : PlayerIntent

    data object CancelAutoplay : PlayerIntent

    data class SelectQuality(val option: QualityOption) : PlayerIntent

    /** Solo TV: SD = variante más baja del manifiesto; Full HD = tope 1080p. */
    data class SelectTvQuality(val option: QualityOption) : PlayerIntent

    data object ToggleSubtitles : PlayerIntent
}

sealed interface PlayerEvent {
    data class Next(val season: Int, val episode: Int) : PlayerEvent
}
