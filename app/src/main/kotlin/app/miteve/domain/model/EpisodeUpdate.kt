package app.miteve.domain.model

data class EpisodeUpdate(
    val episodeNumber: Int = 0,
    val title: String = "",
    val description: String = "",
    val beginSummary: Long? = null,
    val endSummary: Long? = null,
    val beginIntro: Long? = null,
    val endIntro: Long? = null,
    val beginCredits: Long? = null,
)
