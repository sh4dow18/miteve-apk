package app.miteve.domain.model

data class Comment(
    val id: Long,
    val message: String,
    val rating: Int,
    val profileName: String,
)
