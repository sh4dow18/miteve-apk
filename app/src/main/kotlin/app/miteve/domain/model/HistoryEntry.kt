package app.miteve.domain.model

data class HistoryEntry(
    val id: Long = 0,
    val contentId: String = "",
    val title: String = "",
    val cover: String = "",
    val timeSeconds: Long = 0,
    val viewedAt: String = "",
    val viewCount: Int = 0,
)
