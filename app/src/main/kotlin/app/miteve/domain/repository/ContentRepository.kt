package app.miteve.domain.repository

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Content
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    fun continueWatching(): Flow<ApiResult<List<Content>>>

    suspend fun contentById(id: String): ApiResult<Content>
}
