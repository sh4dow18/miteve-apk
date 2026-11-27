package app.miteve.testing

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.AdminBugReport
import app.miteve.domain.model.AdminContent
import app.miteve.domain.model.AdminContentPage
import app.miteve.domain.model.AdminNamed
import app.miteve.domain.model.AdminSuggested
import app.miteve.domain.model.AdminUser
import app.miteve.domain.model.EpisodeUpdate
import app.miteve.domain.repository.AdminRepository

class FakeAdminRepository : AdminRepository {
    var fail = false
    var lastEpisodeUpdate: Pair<String, EpisodeUpdate>? = null

    override suspend fun contents(page: Int): ApiResult<AdminContentPage> =
        if (fail) {
            ApiResult.Error("error")
        } else {
            ApiResult.Success(
                AdminContentPage(
                    items = listOf(AdminContent(id = "c1", title = "Dune", year = 2024, type = "movie")),
                    page = page,
                    totalPages = 2,
                ),
            )
        }

    override suspend fun containers(): ApiResult<List<AdminNamed>> =
        ApiResult.Success(listOf(AdminNamed(1, "Acción")))

    override suspend fun saveContainer(id: Long?, name: String): ApiResult<Unit> =
        if (name.isBlank()) ApiResult.Error("vacío") else ApiResult.Success(Unit)

    override suspend fun genres(): ApiResult<List<AdminNamed>> =
        ApiResult.Success(listOf(AdminNamed(1, "Drama")))

    override suspend fun saveGenre(id: Long?, name: String): ApiResult<Unit> =
        if (name.isBlank()) ApiResult.Error("vacío") else ApiResult.Success(Unit)

    override suspend fun bugReports(): ApiResult<List<AdminBugReport>> = ApiResult.Success(
        listOf(AdminBugReport(id = 1, message = "Falla X", userEmail = "a@b.c", status = "Reportado")),
    )

    override suspend fun bugStatus(id: Long, statusId: Long): ApiResult<Unit> = ApiResult.Success(Unit)

    override suspend fun suggested(): ApiResult<List<AdminSuggested>> = ApiResult.Success(
        listOf(AdminSuggested(id = 1, message = "Quiero Y", userEmail = "a@b.c", status = "Pendiente", tmdbId = 5, contentType = "movie")),
    )

    override suspend fun suggestedStatus(id: Long, statusId: Long, reason: String?): ApiResult<Unit> =
        ApiResult.Success(Unit)

    override suspend fun users(): ApiResult<List<AdminUser>> = ApiResult.Success(
        listOf(AdminUser(id = 1, email = "admin@miteve.app", role = "ADMIN")),
    )

    override suspend fun roles(): ApiResult<List<AdminNamed>> =
        ApiResult.Success(listOf(AdminNamed(1, "ADMIN")))

    override suspend fun privileges(): ApiResult<List<AdminNamed>> =
        ApiResult.Success(listOf(AdminNamed(1, "read-admin-page")))

    override suspend fun updateEpisode(id: String, update: EpisodeUpdate): ApiResult<Unit> {
        lastEpisodeUpdate = id to update
        return if (fail) ApiResult.Error("error") else ApiResult.Success(Unit)
    }
}
