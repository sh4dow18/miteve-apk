package app.miteve.presentation.feature.detail

import app.miteve.domain.model.Comment
import app.miteve.domain.model.Content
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
    val removingCw: Boolean = false,
    val downloads: List<Download> = emptyList(),
    val message: String? = null,
) {
    val currentSeason = seasons.find { it.seasonNumber == selectedSeason } ?: seasons.firstOrNull()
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

    data object DownloadSeason : DetailIntent

    data class DownloadRange(val from: Int, val to: Int) : DetailIntent

    data class PauseDownload(val key: String) : DetailIntent

    data class ResumeDownload(val key: String) : DetailIntent

    data class RemoveDownload(val key: String) : DetailIntent

    data object Retry : DetailIntent
}
