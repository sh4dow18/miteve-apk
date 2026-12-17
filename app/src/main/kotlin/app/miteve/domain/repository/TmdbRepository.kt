package app.miteve.domain.repository

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbGenreRow
import app.miteve.domain.model.TmdbTitle

interface TmdbRepository {
    suspend fun discover(movie: Boolean, genreId: Int): ApiResult<List<TmdbTitle>>

    suspend fun rows(movie: Boolean): ApiResult<List<TmdbGenreRow>>

    suspend fun search(movie: Boolean, query: String): ApiResult<List<TmdbTitle>>

    suspend fun detail(movie: Boolean, id: Long): ApiResult<TmdbDetail>

    suspend fun similar(movie: Boolean, id: Long): ApiResult<List<TmdbTitle>>
}
