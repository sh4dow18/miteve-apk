package app.miteve.domain.repository

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.AdminBugReport
import app.miteve.domain.model.AdminContent
import app.miteve.domain.model.AdminContentPage
import app.miteve.domain.model.AdminNamed
import app.miteve.domain.model.AdminSuggested
import app.miteve.domain.model.AdminUser
import app.miteve.domain.model.EpisodeUpdate
import app.miteve.domain.model.PagedContent

interface AdminRepository {
    suspend fun contents(page: Int = 0): ApiResult<AdminContentPage>

    suspend fun containers(): ApiResult<List<AdminNamed>>

    suspend fun saveContainer(id: Long?, name: String): ApiResult<Unit>

    suspend fun genres(): ApiResult<List<AdminNamed>>

    suspend fun saveGenre(id: Long?, name: String): ApiResult<Unit>

    suspend fun bugReports(): ApiResult<List<AdminBugReport>>

    suspend fun bugStatus(id: Long, statusId: Long): ApiResult<Unit>

    suspend fun suggested(): ApiResult<List<AdminSuggested>>

    suspend fun suggestedStatus(id: Long, statusId: Long, reason: String?): ApiResult<Unit>

    suspend fun users(): ApiResult<List<AdminUser>>

    suspend fun roles(): ApiResult<List<AdminNamed>>

    suspend fun privileges(): ApiResult<List<AdminNamed>>

    suspend fun updateEpisode(id: String, update: EpisodeUpdate): ApiResult<Unit>
}
