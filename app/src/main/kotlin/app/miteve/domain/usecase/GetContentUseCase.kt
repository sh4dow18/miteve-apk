package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Content
import app.miteve.domain.repository.ContentRepository
import javax.inject.Inject

class GetContentUseCase @Inject constructor(
    private val repository: ContentRepository,
) {
    suspend operator fun invoke(id: String): ApiResult<Content> = repository.contentById(id)
}
