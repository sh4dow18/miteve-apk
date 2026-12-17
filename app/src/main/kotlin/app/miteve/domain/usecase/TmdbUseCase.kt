package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbGenreRow
import app.miteve.domain.model.TmdbTitle
import app.miteve.domain.repository.TmdbRepository
import javax.inject.Inject

class GetTmdbRowsUseCase @Inject constructor(
    private val repository: TmdbRepository,
) {
    suspend operator fun invoke(movie: Boolean): ApiResult<List<TmdbGenreRow>> = repository.rows(movie)
}

class SearchTmdbUseCase @Inject constructor(
    private val repository: TmdbRepository,
) {
    suspend operator fun invoke(movie: Boolean, query: String): ApiResult<List<TmdbTitle>> =
        repository.search(movie, query)
}

class GetTmdbDetailUseCase @Inject constructor(
    private val repository: TmdbRepository,
) {
    suspend operator fun invoke(movie: Boolean, id: Long): ApiResult<TmdbDetail> =
        repository.detail(movie, id)
}

class GetTmdbSimilarUseCase @Inject constructor(
    private val repository: TmdbRepository,
) {
    suspend operator fun invoke(movie: Boolean, id: Long): ApiResult<List<TmdbTitle>> =
        repository.similar(movie, id)
}
