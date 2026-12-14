package app.miteve.presentation.feature.detail

import app.miteve.domain.model.Comment
import app.miteve.domain.model.Content
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.model.Download
import app.miteve.domain.model.Season

data class DetailUiState(
    val isLoading: Boolean = true,
    val content: Content? = null,
    val seasons: List<Season> = emptyList(),
    val selectedSeason: Int? = null,
    val similar: List<Content> = emptyList(),
    val isFavorite: Boolean = false,
    val comments: List<Comment> = emptyList(),
    val commentDraft: String = "",
    val commentRating: Int = 0,
    val continueWatchingId: Long? = null,
    val continueWatchingEntry: ContinueWatchingEntry? = null,
    val removingCw: Boolean = false,
    val downloads: List<Download> = emptyList(),
    val message: String? = null,
    /** Diálogo de calidad pendiente: episodio (season/episode) o película (0/0). TV lo muestra con D-pad. */
    val qualityPicker: DownloadQualityRequest? = null,
) {
    val currentSeason = seasons.find { it.seasonNumber == selectedSeason } ?: seasons.firstOrNull()

    val playLabel: String
        get() {
            val c = content ?: return "Reproducir"
            if (c.comingSoon) {
                return "Próximamente"
            }
            val e = continueWatchingEntry
            if (e != null && e.seasonNumber > 0 && e.episodeNumber > 0) {
                return "Continuar Viendo T${e.seasonNumber}E${e.episodeNumber}"
            }
            if (e != null) {
                return "Continuar Viendo"
            }
            return "Reproducir"
        }
}

sealed interface DetailIntent {
    data class Play(val id: String, val season: Int? = null, val episode: Int? = null) : DetailIntent

    data class OpenDetail(val id: String) : DetailIntent

    data class SelectSeason(val seasonNumber: Int) : DetailIntent

    data object ToggleFavorite : DetailIntent

    data class CommentChange(val value: String) : DetailIntent

    data class CommentRate(val value: Int) : DetailIntent

    data object SendComment : DetailIntent

    data object RemoveContinueWatching : DetailIntent

    data object DownloadMovie : DetailIntent

    data class DownloadEpisode(val season: Int, val episode: Int) : DetailIntent

    data object AskQualityMovie : DetailIntent

    data class AskQualityEpisode(val season: Int, val episode: Int) : DetailIntent

    data class ConfirmQuality(val quality: String) : DetailIntent

    data object DismissQuality : DetailIntent

    data object DownloadSeason : DetailIntent

    data class DownloadRange(val from: Int, val to: Int) : DetailIntent

    data class PauseDownload(val key: String) : DetailIntent

    data class ResumeDownload(val key: String) : DetailIntent

    data class RemoveDownload(val key: String) : DetailIntent

    data object Retry : DetailIntent
}

/** Destino pendiente del diálogo de calidad: película (0/0) o capítulo concreto. */
data class DownloadQualityRequest(val season: Int = 0, val episode: Int = 0)

fun playRouteForDetail(
    content: Content,
    entry: ContinueWatchingEntry?,
    season: Season?,
): String {
    if (entry != null && entry.seasonNumber > 0 && entry.episodeNumber > 0) {
        return app.miteve.presentation.navigation.playerRoute(
            content.id,
            entry.seasonNumber,
            entry.episodeNumber,
            entry.timeSeconds,
        )
    }
    if (entry != null) {
        return app.miteve.presentation.navigation.playerRoute(content.id, timeSeconds = entry.timeSeconds)
    }
    val firstEp = season?.episodes?.firstOrNull()
    if (content.type != "movie" && season != null && firstEp != null) {
        return app.miteve.presentation.navigation.playerRoute(content.id, season.seasonNumber, firstEp.episodeNumber)
    }
    return app.miteve.presentation.navigation.playerRoute(content.id)
}
