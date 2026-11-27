package app.miteve.domain.model

data class Download(
    val key: String,
    val contentId: String,
    val title: String,
    val cover: String = "",
    val type: String = "movie",
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
    val localUri: String = "",
    val progress: Int = 0,
    val state: String = "QUEUED",
)
