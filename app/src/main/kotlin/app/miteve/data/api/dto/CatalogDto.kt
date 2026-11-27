package app.miteve.data.api.dto

data class GenreDto(
    val id: Long = 0,
    val name: String = "",
)

data class SeasonDto(
    val id: String = "",
    val seasonNumber: Int = 0,
    val comingSoon: Boolean = false,
    val episodesList: List<EpisodeDto> = emptyList(),
)

data class EpisodeDto(
    val id: String = "",
    val episodeNumber: Int = 0,
    val title: String = "",
    val description: String? = null,
    val cover: String = "",
)
