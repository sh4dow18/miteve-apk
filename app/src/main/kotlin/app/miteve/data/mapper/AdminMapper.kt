package app.miteve.data.mapper

import app.miteve.data.api.dto.BugReportDto
import app.miteve.data.api.dto.ContentDto
import app.miteve.data.api.dto.GenreDto
import app.miteve.data.api.dto.PrivilegeDto
import app.miteve.data.api.dto.RoleDto
import app.miteve.data.api.dto.SuggestReportDto
import app.miteve.data.api.dto.UserResponseDto
import app.miteve.domain.model.AdminBugReport
import app.miteve.domain.model.AdminContent
import app.miteve.domain.model.AdminNamed
import app.miteve.domain.model.AdminSuggested
import app.miteve.domain.model.AdminUser

fun ContentDto.toAdmin(): AdminContent = AdminContent(
    id = id,
    title = title,
    year = year,
    type = type,
)

fun GenreDto.toAdmin(): AdminNamed = AdminNamed(id = id, name = name)

fun BugReportDto.toDomain(): AdminBugReport = AdminBugReport(
    id = id,
    message = message,
    userEmail = userEmail,
    status = statusName,
)

fun SuggestReportDto.toDomain(): AdminSuggested = AdminSuggested(
    id = id,
    message = message,
    userEmail = userEmail,
    status = statusName,
    tmdbId = tmdbId,
    contentType = contentTypeName,
)

fun UserResponseDto.toAdmin(): AdminUser = AdminUser(
    id = id,
    email = email,
    role = "",
)

fun RoleDto.toAdmin(): AdminNamed = AdminNamed(id = id, name = name)

fun PrivilegeDto.toAdmin(): AdminNamed = AdminNamed(id = id, name = name.ifBlank { slug })
