package app.miteve.data.api.dto

data class MiniContentDto(
    val id: String = "",
    val cover: String = "",
    val title: String = "",
    val trailer: String = "",
    val age: Short = 0,
)

data class HistoryDto(
    val id: Long = 0,
    val content: MiniContentDto = MiniContentDto(),
    val time: Long = 0,
    val viewedAt: String = "",
    val viewCount: Int = 0,
)

data class UpdateProfileNameRequest(
    val name: String = "",
)
