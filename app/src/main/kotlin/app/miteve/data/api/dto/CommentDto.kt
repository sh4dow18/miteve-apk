package app.miteve.data.api.dto

data class CommentDto(
    val id: Long = 0,
    val message: String = "",
    val rating: Int = 0,
    val profileId: Long = 0,
    val profileName: String = "",
)

data class CommentRequestDto(
    val profileId: Long = 0,
    val contentId: String = "",
    val message: String = "",
    val rating: Int = 5,
)
