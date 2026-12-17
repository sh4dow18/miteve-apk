package app.miteve.data.api.dto

data class BugReportRequestDto(
    val userId: Long = 0,
    val message: String = "",
)

data class SuggestRequestDto(
    val userId: Long = 0,
    val message: String = "",
    val tmdbId: Long = 0,
    val contentTypeId: Long = 1,
)
