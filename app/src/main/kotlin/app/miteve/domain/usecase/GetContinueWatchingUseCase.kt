package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Content
import app.miteve.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetContinueWatchingUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    operator fun invoke(): Flow<ApiResult<List<Content>>> = repository.continueWatching()
}
