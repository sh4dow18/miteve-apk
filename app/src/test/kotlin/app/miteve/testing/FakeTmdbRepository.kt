package app.miteve.testing

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbGenreRow
import app.miteve.domain.model.TmdbTitle
import app.miteve.domain.repository.TmdbRepository

class FakeTmdbRepository : TmdbRepository {
    override suspend fun discover(movie: Boolean, genreId: Int): ApiResult<List<TmdbTitle>> =
        ApiResult.Success(listOf(TmdbTitle(id = 1, title = "TMDB", movie = movie)))

    override suspend fun rows(movie: Boolean): ApiResult<List<TmdbGenreRow>> =
        ApiResult.Success(listOf(TmdbGenreRow(28, "Acción", listOf(TmdbTitle(id = 1, title = "TMDB", movie = movie)))))

    override suspend fun search(movie: Boolean, query: String): ApiResult<List<TmdbTitle>> =
        ApiResult.Success(listOf(TmdbTitle(id = 1, title = query, movie = movie)))

    override suspend fun detail(movie: Boolean, id: Long): ApiResult<TmdbDetail> =
        ApiResult.Success(TmdbDetail(id = id, title = "TMDB Detail", movie = movie))

    override suspend fun similar(movie: Boolean, id: Long): ApiResult<List<TmdbTitle>> =
        ApiResult.Success(listOf(TmdbTitle(id = id + 1, title = "Similar", movie = movie)))
}
