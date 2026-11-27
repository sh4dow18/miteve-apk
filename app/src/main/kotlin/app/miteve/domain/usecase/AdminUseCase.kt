package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.AdminBugReport
import app.miteve.domain.model.AdminContentPage
import app.miteve.domain.model.AdminNamed
import app.miteve.domain.model.AdminSuggested
import app.miteve.domain.model.AdminUser
import app.miteve.domain.model.EpisodeUpdate
import app.miteve.domain.repository.AdminRepository
import app.miteve.domain.repository.HealthRepository
import javax.inject.Inject

class GetAdminContentsUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(page: Int = 0): ApiResult<AdminContentPage> = repository.contents(page)
}

class GetAdminContainersUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(): ApiResult<List<AdminNamed>> = repository.containers()
}

class SaveContainerUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(id: Long?, name: String): ApiResult<Unit> = repository.saveContainer(id, name)
}

class GetAdminGenresUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(): ApiResult<List<AdminNamed>> = repository.genres()
}

class SaveGenreUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(id: Long?, name: String): ApiResult<Unit> = repository.saveGenre(id, name)
}

class GetBugReportsUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(): ApiResult<List<AdminBugReport>> = repository.bugReports()
}

class UpdateBugStatusUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(id: Long, statusId: Long): ApiResult<Unit> = repository.bugStatus(id, statusId)
}

class GetSuggestedReportsUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(): ApiResult<List<AdminSuggested>> = repository.suggested()
}

class UpdateSuggestedStatusUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(id: Long, statusId: Long, reason: String?): ApiResult<Unit> =
        repository.suggestedStatus(id, statusId, reason)
}

class GetAdminUsersUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(): ApiResult<List<AdminUser>> = repository.users()
}

class GetRolesUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(): ApiResult<List<AdminNamed>> = repository.roles()
}

class GetPrivilegesUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(): ApiResult<List<AdminNamed>> = repository.privileges()
}

class UpdateEpisodeUseCase @Inject constructor(
    private val repository: AdminRepository,
) {
    suspend operator fun invoke(id: String, update: EpisodeUpdate): ApiResult<Unit> =
        repository.updateEpisode(id, update)
}

class CheckHealthUseCase @Inject constructor(
    private val repository: HealthRepository,
) {
    suspend operator fun invoke(): Boolean = repository.isHealthy()
}
