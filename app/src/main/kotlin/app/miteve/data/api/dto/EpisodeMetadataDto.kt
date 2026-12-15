package app.miteve.data.api.dto

data class EpisodeMetadataDto(
    val id: String = "",
    val title: String = "",
    val episodeNumber: Int = 0,
    val beginIntro: Long? = null,
    val endIntro: Long? = null,
    val beginSummary: Long? = null,
    val endSummary: Long? = null,
    val beginCredits: Long? = null,
)

data class NextEpisodeDto(
    val id: String = "",
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
)
