package app.miteve.domain.model

data class ContinueWatchingEntry(
    val id: Long,
    val timeSeconds: Long,
    val content: Content,
    val episodeId: String? = null,
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
) {
    val timeLabel: String = formatTime(timeSeconds)
    /** Series only, e.g. "T1:E5". Null for movies. */
    val episodeLabel: String?
        get() = when {
            episodeId == null || episodeNumber <= 0 -> null
            seasonNumber > 0 -> "T$seasonNumber:E$episodeNumber"
            else -> "E$episodeNumber"
        }
    val progress: Float = (timeSeconds.toFloat() / (timeSeconds + 60f)).coerceIn(0f, 0.95f)
}

private fun formatTime(secs: Long): String {
    val h = secs / 3600
    val m = (secs % 3600) / 60
    val s = secs % 60
    return if (h > 0) "${h}h ${m}m" else if (m > 0) "${m}m ${s}s" else "${s}s"
}
