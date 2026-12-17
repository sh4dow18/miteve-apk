package app.miteve.data.api.dto

data class FullEpisodeDto(
    val episodeNumber: Int = 0,
    val title: String = "",
    val description: String = "",
    val beginSummary: Long? = null,
    val endSummary: Long? = null,
    val beginIntro: Long? = null,
    val endIntro: Long? = null,
    val beginCredits: Long? = null,
)
