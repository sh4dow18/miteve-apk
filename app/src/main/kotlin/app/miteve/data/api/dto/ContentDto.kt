package app.miteve.data.api.dto

data class ContentDto(
    val id: String = "",
    val title: String = "",
    val artworkUrl: String = "",
    val playbackUrl: String = "",
    val progress: Float = 0f,
)
