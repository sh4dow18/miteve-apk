package app.miteve.domain.model

data class AdminContent(
    val id: String,
    val title: String,
    val year: Int = 0,
    val type: String = "",
)

data class AdminNamed(
    val id: Long,
    val name: String,
)

data class AdminBugReport(
    val id: Long,
    val message: String,
    val userEmail: String,
    val status: String,
)

data class AdminSuggested(
    val id: Long,
    val message: String,
    val userEmail: String,
    val status: String,
    val tmdbId: Long = 0,
    val contentType: String = "",
)

data class AdminUser(
    val id: Long,
    val email: String,
    val role: String,
)

data class AdminContentPage(
    val items: List<AdminContent> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
)
