package app.miteve.data.repository

import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.datasource.AdminRemoteDataSource
import app.miteve.domain.model.AdminBugReport
import app.miteve.domain.model.AdminContentPage
import app.miteve.domain.model.AdminNamed
import app.miteve.domain.model.AdminSuggested
import app.miteve.domain.model.AdminUser
import app.miteve.domain.model.EpisodeUpdate
import app.miteve.domain.repository.AdminRepository
import javax.inject.Inject

class AdminRepositoryImpl @Inject constructor(
    private val remote: AdminRemoteDataSource,
    private val errorHandler: ErrorHandler,
) : AdminRepository {
    override suspend fun contents(page: Int): ApiResult<AdminContentPage> = runCatchingApi {
        remote.contents(page)
    }

    override suspend fun containers(): ApiResult<List<AdminNamed>> = runCatchingApi {
        remote.containers()
    }

    override suspend fun saveContainer(id: Long?, name: String): ApiResult<Unit> = runCatchingApi {
        remote.saveContainer(id, name.trim())
    }

    override suspend fun genres(): ApiResult<List<AdminNamed>> = runCatchingApi {
        remote.genres()
    }

    override suspend fun saveGenre(id: Long?, name: String): ApiResult<Unit> = runCatchingApi {
        remote.saveGenre(id, name.trim())
    }

    override suspend fun bugReports(): ApiResult<List<AdminBugReport>> = runCatchingApi {
        remote.bugReports()
    }

    override suspend fun bugStatus(id: Long, statusId: Long): ApiResult<Unit> = runCatchingApi {
        remote.bugStatus(id, statusId)
    }

    override suspend fun suggested(): ApiResult<List<AdminSuggested>> = runCatchingApi {
        remote.suggested()
    }

    override suspend fun suggestedStatus(id: Long, statusId: Long, reason: String?): ApiResult<Unit> = runCatchingApi {
        remote.suggestedStatus(id, statusId, reason)
    }

    override suspend fun users(): ApiResult<List<AdminUser>> = runCatchingApi {
        remote.users()
    }

    override suspend fun roles(): ApiResult<List<AdminNamed>> = runCatchingApi {
        remote.roles()
    }

    override suspend fun privileges(): ApiResult<List<AdminNamed>> = runCatchingApi {
        remote.privileges()
    }

    override suspend fun updateEpisode(id: String, update: EpisodeUpdate): ApiResult<Unit> = runCatchingApi {
        remote.updateEpisode(id, update)
    }

    private suspend fun <T> runCatchingApi(block: suspend () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }
}
