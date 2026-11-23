package app.miteve.domain.model

data class Content(
    val id: String,
    val title: String,
    val artworkUrl: String,
    val playbackUrl: String,
    val progress: Float = 0f,
)
