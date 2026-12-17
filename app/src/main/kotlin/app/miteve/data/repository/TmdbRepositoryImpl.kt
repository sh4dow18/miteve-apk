package app.miteve.data.repository

import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.datasource.TmdbRemoteDataSource
import app.miteve.domain.model.TMDB_GENRES
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbGenreRow
import app.miteve.domain.model.TmdbTitle
import app.miteve.domain.repository.TmdbRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class TmdbRepositoryImpl @Inject constructor(
    private val remote: TmdbRemoteDataSource,
    private val errorHandler: ErrorHandler,
) : TmdbRepository {
    private val rowsCache = mutableMapOf<Boolean, List<TmdbGenreRow>>()
    override suspend fun discover(movie: Boolean, genreId: Int): ApiResult<List<TmdbTitle>> = runCatchingApi {
        if (movie) {
            remote.discoverMovies(genreId)
        } else {
            remote.discoverTv(genreId)
        }
    }

    override suspend fun rows(movie: Boolean): ApiResult<List<TmdbGenreRow>> = runCatchingApi {
        rowsCache[movie]?.let { return@runCatchingApi it }
        val rows = coroutineScope {
            TMDB_GENRES.map { genre ->
                async {
                    val items = try {
                        if (movie) {
                            remote.discoverMovies(genre.id)
                        } else {
                            remote.discoverTv(genre.id)
                        }
                    } catch (_: Exception) {
                        emptyList()
                    }
                    TmdbGenreRow(genre.id, genre.name, items)
                }
            }.mapNotNull {
                val row = it.await()
                if (row.items.isEmpty()) {
                    null
                } else {
                    row
                }
            }
        }
        rowsCache[movie] = rows
        rows
    }

    override suspend fun search(movie: Boolean, query: String): ApiResult<List<TmdbTitle>> = runCatchingApi {
        if (movie) {
            remote.searchMovies(query)
        } else {
            remote.searchTv(query)
        }
    }

    override suspend fun detail(movie: Boolean, id: Long): ApiResult<TmdbDetail> = runCatchingApi {
        if (movie) {
            remote.movieDetail(id)
        } else {
            remote.tvDetail(id)
        }
    }

    override suspend fun similar(movie: Boolean, id: Long): ApiResult<List<TmdbTitle>> = runCatchingApi {
        if (movie) {
            remote.similarMovies(id)
        } else {
            remote.similarTv(id)
        }
    }

    private suspend fun <T> runCatchingApi(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }
}
