package app.miteve.domain.model

data class Profile(
    val id: String,
    val name: String,
    val avatar: String? = null,
)
