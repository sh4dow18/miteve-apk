package app.miteve.data.api.dto

data class ContinueWatchingDto(
    val id: Long = 0,
    val time: Long = 0,
    val content: ContentDto? = null,
    val episode: EpisodeDto? = null,
)

data class FavoriteDto(
    val id: String = "",
)
