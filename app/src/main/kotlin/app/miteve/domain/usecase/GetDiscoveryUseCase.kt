package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Comment
import app.miteve.domain.model.Content
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.model.EpisodeMetadata
import app.miteve.domain.model.Genre
import app.miteve.domain.model.HistoryEntry
import app.miteve.domain.model.NextEpisode
import app.miteve.domain.model.PagedContent
import app.miteve.domain.model.Season
import app.miteve.domain.repository.ContentRepository
import javax.inject.Inject

class SearchContentsUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(title: String): ApiResult<List<Content>> = repository.search(title)
}

class GetTopWatchedUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): ApiResult<List<Content>> = repository.topWatched()
}

class GetGenresUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): ApiResult<List<Genre>> = repository.genres()
}

class GetContentsByGenreUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(genreId: Long, page: Int = 0): ApiResult<PagedContent> =
        repository.contentsByGenre(genreId, page)
}

class GetDetailUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: String): ApiResult<Content> = repository.contentById(id)
}

class GetSeasonsUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: String): ApiResult<List<Season>> =
        repository.seasonsByContentId(id)
}

class GetSimilarUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: String): ApiResult<List<Content>> = repository.similar(id)
}

class GetRecommendationsUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(profileId: Long): ApiResult<List<Content>> =
        repository.recommendations(profileId)
}

class GetWatchAgainUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(profileId: Long): ApiResult<List<Content>> =
        repository.watchAgain(profileId)
}

class GetContinueWatchingEntriesUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(profileId: Long): ApiResult<List<ContinueWatchingEntry>> =
        repository.continueWatchingEntries(profileId)
}

class GetFavoritesUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(profileId: Long): ApiResult<List<Content>> =
        repository.favorites(profileId)
}

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend fun add(profileId: Long, contentId: String): ApiResult<Unit> =
        repository.addFavorite(profileId, contentId)

    suspend fun remove(profileId: Long, contentId: String): ApiResult<Unit> =
        repository.removeFavorite(profileId, contentId)
}

class TrackProgressUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(
        profileId: Long,
        contentId: String,
        episodeId: String?,
        timeSeconds: Long,
    ): ApiResult<Unit> = repository.trackProgress(profileId, contentId, episodeId, timeSeconds)
}

class GetCommentsUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(contentId: String): ApiResult<List<Comment>> =
        repository.comments(contentId)
}

class PostCommentUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(profileId: Long, contentId: String, message: String, rating: Int): ApiResult<Unit> =
        repository.postComment(profileId, contentId, message, rating)
}

class RemoveContinueWatchingUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: Long): ApiResult<Unit> = repository.removeContinueWatching(id)
}

class SubmitBugUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(userId: Long, message: String): ApiResult<Unit> =
        repository.postBugReport(userId, message)
}

class SubmitSuggestUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(userId: Long, message: String, movie: Boolean, tmdbId: Long = 0): ApiResult<Unit> =
        repository.postSuggest(userId, message, movie, tmdbId)
}

class GetEpisodeMetadataUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(episodeId: String): ApiResult<EpisodeMetadata> =
        repository.episodeMetadata(episodeId)
}

class GetNextEpisodeUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(episodeId: String): ApiResult<NextEpisode?> =
        repository.nextEpisode(episodeId)
}

class GetHistoryUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(profileId: Long): ApiResult<List<HistoryEntry>> =
        repository.history(profileId)
}
