package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Container
import app.miteve.domain.repository.ContentRepository
import javax.inject.Inject

class GetMoviesContainersUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): ApiResult<List<Container>> = repository.moviesContainers()
}

class GetSeriesContainersUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(): ApiResult<List<Container>> = repository.seriesContainers()
}
