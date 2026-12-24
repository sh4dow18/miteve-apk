package app.miteve.testing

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
import app.miteve.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeContentRepository(
    var containers: List<Container> = listOf(
        Container(id = 1, name = "Acción", items = listOf(Content(id = "c1", title = "Dune"))),
    ),
    var contents: List<Content> = listOf(Content(id = "c1", title = "Dune")),
    var genres: List<Genre> = listOf(Genre(id = 1, name = "Drama")),
    var seasons: List<Season> = emptyList(),
    var next: NextEpisode? = null,
    var metadata: Map<String, EpisodeMetadata> = emptyMap(),
    var history: List<HistoryEntry> = emptyList(),
    var cwEntries: List<ContinueWatchingEntry> = emptyList(),
    var removedCwIds: MutableList<Long> = mutableListOf(),
    var lastComment: Triple<Long, String, Int>? = null,
    var fail: Boolean = false,
) : ContentRepository {
    override fun continueWatching(): Flow<ApiResult<List<Content>>> =
        flowOf(ApiResult.Success(contents))

    override suspend fun contentById(id: String): ApiResult<Content> =
        if (fail) {
            ApiResult.Error("error")
        } else {
            ApiResult.Success(contents.firstOrNull { it.id == id } ?: Content(id = id, title = "T"))
        }

    override suspend fun recentContents(): ApiResult<List<Content>> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(contents)

    override suspend fun comingSoon(): ApiResult<List<Content>> = ApiResult.Success(emptyList())

    override suspend fun topWatched(): ApiResult<List<Content>> = ApiResult.Success(contents)

    override suspend fun moviesContainers(): ApiResult<List<Container>> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(containers)

    override suspend fun seriesContainers(): ApiResult<List<Container>> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(containers)

    override suspend fun search(title: String): ApiResult<List<Content>> =
        ApiResult.Success(contents.filter { it.title.contains(title, ignoreCase = true) })

    override suspend fun allContents(): ApiResult<List<Content>> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(contents)

    override suspend fun suggestedExists(tmdbId: Long, movie: Boolean): ApiResult<Boolean> =
        ApiResult.Success(false)

    override suspend fun genres(): ApiResult<List<Genre>> = ApiResult.Success(genres)

    override suspend fun contentsByGenre(genreId: Long, page: Int): ApiResult<PagedContent> =
        ApiResult.Success(PagedContent(items = contents, page = page, totalPages = 1))

    override suspend fun seasonsByContentId(id: String): ApiResult<List<Season>> =
        ApiResult.Success(seasons)

    override suspend fun similar(id: String): ApiResult<List<Content>> = ApiResult.Success(contents)

    override suspend fun recommendations(profileId: Long): ApiResult<List<Content>> = ApiResult.Success(contents)

    override suspend fun watchAgain(profileId: Long): ApiResult<List<Content>> = ApiResult.Success(contents)

    override suspend fun continueWatchingEntries(profileId: Long): ApiResult<List<ContinueWatchingEntry>> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(cwEntries)

    override suspend fun removeContinueWatching(id: Long): ApiResult<Unit> {
        removedCwIds.add(id)
        return if (fail) ApiResult.Error("error") else ApiResult.Success(Unit)
    }

    override suspend fun favorites(profileId: Long): ApiResult<List<Content>> = ApiResult.Success(contents)

    override suspend fun addFavorite(profileId: Long, contentId: String): ApiResult<Unit> = ApiResult.Success(Unit)

    override suspend fun removeFavorite(profileId: Long, contentId: String): ApiResult<Unit> = ApiResult.Success(Unit)

    var lastCreatedEntry: CreatedEntry? = null
    var lastUpdatedTime: Pair<Long, Long>? = null
    val createdEntries: MutableList<CreatedEntry> = mutableListOf()
    val updatedTimes: MutableList<Pair<Long, Long>> = mutableListOf()

    data class CreatedEntry(
        val profileId: Long,
        val contentId: String,
        val episodeId: String?,
        val timeSeconds: Long,
    )

    override suspend fun createContinueWatching(
        profileId: Long,
        contentId: String,
        episodeId: String?,
        timeSeconds: Long,
    ): ApiResult<Long?> {
        val entry = CreatedEntry(profileId, contentId, episodeId, timeSeconds)
        lastCreatedEntry = entry
        createdEntries.add(entry)
        return if (fail) ApiResult.Error("error") else ApiResult.Success(447L)
    }

    override suspend fun updateContinueWatchingTime(id: Long, timeSeconds: Long): ApiResult<Unit> {
        lastUpdatedTime = id to timeSeconds
        updatedTimes.add(id to timeSeconds)
        return if (fail) ApiResult.Error("error") else ApiResult.Success(Unit)
    }

    override suspend fun comments(contentId: String): ApiResult<List<Comment>> =
        ApiResult.Success(emptyList())

    override suspend fun postComment(profileId: Long, contentId: String, message: String, rating: Int): ApiResult<Unit> {
        lastComment = Triple(profileId, message, rating)
        return ApiResult.Success(Unit)
    }

    override suspend fun postBugReport(userId: Long, message: String): ApiResult<Unit> =
        ApiResult.Success(Unit)

    override suspend fun history(profileId: Long): ApiResult<List<HistoryEntry>> =
        if (fail) ApiResult.Error("error") else ApiResult.Success(history)

    override suspend fun postSuggest(userId: Long, message: String, movie: Boolean, tmdbId: Long): ApiResult<Unit> =
        ApiResult.Success(Unit)

    override suspend fun episodeMetadata(episodeId: String): ApiResult<EpisodeMetadata> =
        metadata[episodeId]?.let { ApiResult.Success(it) } ?: ApiResult.Error("no metadata")

    override suspend fun nextEpisode(episodeId: String): ApiResult<NextEpisode?> =
        ApiResult.Success(next)
}
