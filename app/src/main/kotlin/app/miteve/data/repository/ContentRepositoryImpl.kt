package app.miteve.data.repository

import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.datasource.ContentLocalDataSource
import app.miteve.data.datasource.ContentRemoteDataSource
import app.miteve.domain.model.Content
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
            val fresh = remote.continueWatching()
            local.saveAll(fresh)
            emit(ApiResult.Success(fresh))
        } catch (throwable: Throwable) {
            if (cached.isEmpty()) {
                emit(ApiResult.Error(errorHandler.userMessage(throwable), throwable))
            }
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun contentById(id: String): ApiResult<Content> = try {
        ApiResult.Success(remote.contentById(id))
    } catch (throwable: Throwable) {
        val cached = local.cachedById(id)
        if (cached != null) {
            ApiResult.Success(cached)
        } else {
            ApiResult.Error(errorHandler.userMessage(throwable), throwable)
        }
    }
}
