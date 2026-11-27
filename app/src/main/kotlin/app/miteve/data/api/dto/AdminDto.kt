package app.miteve.data.api.dto

data class ContainerRequestDto(
    val name: String = "",
)

data class GenreRequestDto(
    val name: String = "",
)

data class BugReportDto(
    val id: Long = 0,
    val message: String = "",
    val userEmail: String = "",
    val statusName: String = "",
)

data class SuggestReportDto(
    val id: Long = 0,
    val message: String = "",
    val userEmail: String = "",
    val statusName: String = "",
    val tmdbId: Long = 0,
    val contentTypeName: String = "",
)

data class StatusUpdateDto(
    val statusId: Long = 0,
    val rejectionReason: String? = null,
)

data class RoleDto(
    val id: Long = 0,
    val name: String = "",
)

data class PrivilegeDto(
    val id: Long = 0,
    val name: String = "",
    val slug: String = "",
)
