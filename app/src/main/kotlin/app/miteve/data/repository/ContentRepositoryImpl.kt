package app.miteve.data.repository

import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.datasource.ContentLocalDataSource
import app.miteve.data.datasource.ContentRemoteDataSource
import app.miteve.data.mapper.toDomain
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class ContentRepositoryImpl @Inject constructor(
    private val remote: ContentRemoteDataSource,
    private val local: ContentLocalDataSource,
    private val errorHandler: ErrorHandler,
) : ContentRepository {
    override fun continueWatching(): Flow<ApiResult<List<Content>>> = flow {
        emit(ApiResult.Loading)
        val cached = local.cachedContinueWatching()
        if (cached.isNotEmpty()) {
            emit(ApiResult.Success(cached))
        }
        try {
            val fresh = remote.recentContents()
            local.saveAll(fresh)
            emit(ApiResult.Success(fresh))
        } catch (throwable: Throwable) {
            if (cached.isEmpty()) {
                emit(ApiResult.Error(errorHandler.userMessage(throwable), throwable))
            }
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun contentById(id: String): ApiResult<Content> = try {
        val content = remote.contentById(id)
        if (content.id.isBlank() && content.title.isBlank()) {
            // 200 con cuerpo vacío (id de lista sin detalle): tratar como
            // ausencia para que los fallbacks con imágenes apliquen.
            val cached = local.cachedById(id)
            if (cached != null) {
                ApiResult.Success(cached)
            } else {
                ApiResult.Error("Contenido no encontrado")
            }
        } else {
            ApiResult.Success(content)
        }
    } catch (throwable: Throwable) {
        val cached = local.cachedById(id)
        if (cached != null) {
            ApiResult.Success(cached)
        } else {
            ApiResult.Error(errorHandler.userMessage(throwable), throwable)
        }
    }

    override suspend fun recentContents(): ApiResult<List<Content>> = runCatchingApi {
        remote.recentContents()
    }

    override suspend fun comingSoon(): ApiResult<List<Content>> = runCatchingApi {
        remote.comingSoon()
    }

    override suspend fun topWatched(): ApiResult<List<Content>> = runCatchingApi {
        remote.topWatched()
    }

    override suspend fun moviesContainers(): ApiResult<List<Container>> = runCatchingApi {
        remote.moviesContainers()
    }

    override suspend fun seriesContainers(): ApiResult<List<Container>> = runCatchingApi {
        remote.seriesContainers()
    }

    override suspend fun search(title: String): ApiResult<List<Content>> = runCatchingApi {
        remote.searchByTitle(title)
    }

    override suspend fun allContents(): ApiResult<List<Content>> = runCatchingApi {
        remote.allContents()
    }

    override suspend fun genres(): ApiResult<List<Genre>> = runCatchingApi {
        remote.genres()
    }

    override suspend fun contentsByGenre(genreId: Long, page: Int): ApiResult<PagedContent> = runCatchingApi {
        val response = remote.contentsByGenre(genreId, page)
        PagedContent(
            items = response.content.map { it.toDomain() },
            page = response.number,
            totalPages = response.totalPages.coerceAtLeast(1),
        )
    }

    override suspend fun seasonsByContentId(id: String): ApiResult<List<Season>> = runCatchingApi {
        remote.seasonsByContentId(id)
    }

    override suspend fun similar(id: String): ApiResult<List<Content>> = runCatchingApi {
        remote.similar(id)
    }

    override suspend fun recommendations(profileId: Long): ApiResult<List<Content>> = runCatchingApi {
        remote.recommendations(profileId)
    }

    override suspend fun watchAgain(profileId: Long): ApiResult<List<Content>> = runCatchingApi {
        remote.watchAgain(profileId)
    }

    override suspend fun continueWatchingEntries(profileId: Long): ApiResult<List<ContinueWatchingEntry>> = runCatchingApi {
        remote.continueWatchingEntries(profileId)
    }

    override suspend fun favorites(profileId: Long): ApiResult<List<Content>> = runCatchingApi {
        remote.favorites(profileId)
    }

    override suspend fun addFavorite(profileId: Long, contentId: String): ApiResult<Unit> = runCatchingApi {
        remote.addFavorite(profileId, contentId)
    }

    override suspend fun removeFavorite(profileId: Long, contentId: String): ApiResult<Unit> = runCatchingApi {
        remote.removeFavorite(profileId, contentId)
    }

    override suspend fun createContinueWatching(
        profileId: Long,
        contentId: String,
        episodeId: String?,
        timeSeconds: Long,
    ): ApiResult<Long?> = runCatchingApi {
        remote.createContinueWatching(profileId, contentId, episodeId, timeSeconds)
    }

    override suspend fun updateContinueWatchingTime(id: Long, timeSeconds: Long): ApiResult<Unit> = runCatchingApi {
        remote.updateContinueWatchingTime(id, timeSeconds)
    }

    override suspend fun comments(contentId: String): ApiResult<List<Comment>> = runCatchingApi {
        remote.comments(contentId)
    }

    override suspend fun postComment(profileId: Long, contentId: String, message: String, rating: Int): ApiResult<Unit> = runCatchingApi {
        remote.postComment(profileId, contentId, message, rating)
    }

    override suspend fun removeContinueWatching(id: Long): ApiResult<Unit> = runCatchingApi {
        remote.removeContinueWatching(id)
    }

    override suspend fun postBugReport(userId: Long, message: String): ApiResult<Unit> = runCatchingApi {
        remote.postBugReport(userId, message)
    }

    override suspend fun postSuggest(userId: Long, message: String, movie: Boolean, tmdbId: Long): ApiResult<Unit> = runCatchingApi {
        remote.postSuggest(userId, message, movie, tmdbId)
    }

    override suspend fun suggestedExists(tmdbId: Long, movie: Boolean): ApiResult<Boolean> = runCatchingApi {
        remote.suggestedExists(tmdbId, movie)
    }

    override suspend fun episodeMetadata(episodeId: String): ApiResult<EpisodeMetadata> = runCatchingApi {
        remote.episodeMetadata(episodeId)
    }

    override suspend fun nextEpisode(episodeId: String): ApiResult<NextEpisode?> = runCatchingApi {
        remote.nextEpisode(episodeId)
    }

    override suspend fun history(profileId: Long): ApiResult<List<HistoryEntry>> = runCatchingApi {
        remote.history(profileId)
    }

    private suspend fun <T> runCatchingApi(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }
}
