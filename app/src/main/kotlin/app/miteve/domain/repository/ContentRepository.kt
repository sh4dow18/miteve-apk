package app.miteve.domain.repository

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Comment
import app.miteve.domain.model.Container
import app.miteve.domain.model.Content
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.model.EpisodeMetadata
import app.miteve.domain.model.Genre
import app.miteve.domain.model.HistoryEntry
import app.miteve.domain.model.NextEpisode
import app.miteve.domain.model.PagedContent
import app.miteve.domain.model.Season
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    fun continueWatching(): Flow<ApiResult<List<Content>>>

    suspend fun contentById(id: String): ApiResult<Content>

    suspend fun recentContents(): ApiResult<List<Content>>

    suspend fun comingSoon(): ApiResult<List<Content>>

    suspend fun topWatched(): ApiResult<List<Content>>

    suspend fun moviesContainers(): ApiResult<List<Container>>

    suspend fun seriesContainers(): ApiResult<List<Container>>

    suspend fun search(title: String): ApiResult<List<Content>>

    suspend fun allContents(): ApiResult<List<Content>>

    suspend fun genres(): ApiResult<List<Genre>>

    suspend fun contentsByGenre(genreId: Long, page: Int = 0): ApiResult<PagedContent>

    suspend fun seasonsByContentId(id: String): ApiResult<List<Season>>

    suspend fun similar(id: String): ApiResult<List<Content>>

    suspend fun recommendations(profileId: Long): ApiResult<List<Content>>

    suspend fun watchAgain(profileId: Long): ApiResult<List<Content>>

    suspend fun continueWatchingEntries(profileId: Long): ApiResult<List<ContinueWatchingEntry>>

    suspend fun favorites(profileId: Long): ApiResult<List<Content>>

    suspend fun addFavorite(profileId: Long, contentId: String): ApiResult<Unit>

    suspend fun removeFavorite(profileId: Long, contentId: String): ApiResult<Unit>

    suspend fun createContinueWatching(
        profileId: Long,
        contentId: String,
        episodeId: String?,
        timeSeconds: Long,
    ): ApiResult<Long?>

    suspend fun updateContinueWatchingTime(id: Long, timeSeconds: Long): ApiResult<Unit>

    suspend fun comments(contentId: String): ApiResult<List<Comment>>

    suspend fun postComment(profileId: Long, contentId: String, message: String, rating: Int): ApiResult<Unit>

    suspend fun removeContinueWatching(id: Long): ApiResult<Unit>

    suspend fun postBugReport(userId: Long, message: String): ApiResult<Unit>

    suspend fun postSuggest(userId: Long, message: String, movie: Boolean, tmdbId: Long = 0): ApiResult<Unit>

    suspend fun suggestedExists(tmdbId: Long, movie: Boolean): ApiResult<Boolean>

    suspend fun episodeMetadata(episodeId: String): ApiResult<EpisodeMetadata>

    suspend fun nextEpisode(episodeId: String): ApiResult<NextEpisode?>

    suspend fun history(profileId: Long): ApiResult<List<HistoryEntry>>
}
