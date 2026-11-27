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
    val sizeBytes: Long = 0,
    val progress: Int = 0,
    val state: String = "QUEUED",
)

data class DownloadStorage(
    val usedBytes: Long = 0,
    val quotaBytes: Long = 0,
    val freeBytes: Long = 0,
    val locationLabel: String = "Almacenamiento interno",
)
