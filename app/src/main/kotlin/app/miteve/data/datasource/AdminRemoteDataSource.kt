package app.miteve.data.datasource

import app.miteve.data.api.AdminApi
import app.miteve.data.api.dto.ContainerRequestDto
import app.miteve.data.api.dto.FullEpisodeDto
import app.miteve.data.api.dto.GenreRequestDto
import app.miteve.data.api.dto.StatusUpdateDto
import app.miteve.data.mapper.toAdmin
import app.miteve.data.mapper.toDomain
import app.miteve.domain.model.AdminBugReport
import app.miteve.domain.model.AdminContent
import app.miteve.domain.model.AdminContentPage
import app.miteve.domain.model.AdminNamed
import app.miteve.domain.model.AdminSuggested
import app.miteve.domain.model.AdminUser
import javax.inject.Inject

class AdminRemoteDataSource @Inject constructor(
    private val api: AdminApi,
) {
    suspend fun contents(page: Int): AdminContentPage {
        val res = api.contents(page)
        return AdminContentPage(
            items = res.content.map { it.toAdmin() },
            page = res.number,
            totalPages = res.totalPages.coerceAtLeast(1),
        )
    }

    suspend fun containers(): List<AdminNamed> =
        api.containers().map { AdminNamed(it.id, it.name) }

    suspend fun saveContainer(id: Long?, name: String) {
        if (id == null) {
            api.insertContainer(ContainerRequestDto(name))
        } else {
            api.updateContainer(id, ContainerRequestDto(name))
        }
    }

    suspend fun genres(): List<AdminNamed> =
        api.genres().map { it.toAdmin() }

    suspend fun saveGenre(id: Long?, name: String) {
        if (id == null) {
            api.insertGenre(GenreRequestDto(name))
        } else {
            api.updateGenre(id, GenreRequestDto(name))
        }
    }

    suspend fun bugReports(): List<AdminBugReport> =
        api.bugReports().map { it.toDomain() }

    suspend fun bugStatus(id: Long, statusId: Long) {
        val res = api.bugStatus(id, StatusUpdateDto(statusId))
        check(res.isSuccessful) { "Error ${res.code()}" }
    }

    suspend fun suggested(): List<AdminSuggested> =
        api.suggested().content.map { it.toDomain() }

    suspend fun suggestedStatus(id: Long, statusId: Long, reason: String?) {
        val res = api.suggestedStatus(id, StatusUpdateDto(statusId, reason?.ifBlank { null }))
        check(res.isSuccessful) { "Error ${res.code()}" }
    }

    suspend fun users(): List<AdminUser> =
        api.users().map { it.toAdmin() }

    suspend fun roles(): List<AdminNamed> =
        api.roles().map { it.toAdmin() }

    suspend fun privileges(): List<AdminNamed> =
        api.privileges().map { it.toAdmin() }

    suspend fun updateEpisode(id: String, update: app.miteve.domain.model.EpisodeUpdate) {
        val res = api.updateEpisode(
            id,
            FullEpisodeDto(
                episodeNumber = update.episodeNumber,
                title = update.title,
                description = update.description,
                beginSummary = update.beginSummary,
                endSummary = update.endSummary,
                beginIntro = update.beginIntro,
                endIntro = update.endIntro,
                beginCredits = update.beginCredits,
            ),
        )
        check(res.isSuccessful) { "Error ${res.code()}" }
    }
}
