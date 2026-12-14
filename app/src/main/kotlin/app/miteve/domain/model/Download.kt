package app.miteve.domain.model

/** Calidad elegida por el usuario al descargar: SD (variante ≤720p, espejo web) o Full HD (manifiesto completo). */
const val DOWNLOAD_QUALITY_SD = "SD"
const val DOWNLOAD_QUALITY_FULL_HD = "FULL_HD"

data class Download(
    val key: String,
    val contentId: String,
    val title: String,
    val cover: String = "",
    val type: String = "movie",
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
    val episodeTitle: String = "",
    val description: String = "",
    val localUri: String = "",
    val sizeBytes: Long = 0,
    val progress: Int = 0,
    val state: String = "QUEUED",
    val quality: String = DOWNLOAD_QUALITY_SD,
)

data class DownloadStorage(
    val usedBytes: Long = 0,
    val quotaBytes: Long = 0,
    val freeBytes: Long = 0,
    val locationLabel: String = "Almacenamiento interno",
)
