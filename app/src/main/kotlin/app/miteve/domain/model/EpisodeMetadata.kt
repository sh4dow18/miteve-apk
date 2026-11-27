package app.miteve.domain.model

data class EpisodeMetadata(
    val episodeId: String,
    val beginIntro: Long? = null,
    val endIntro: Long? = null,
    val beginCredits: Long? = null,
)

data class NextEpisode(
    val episodeId: String,
    val seasonNumber: Int,
    val episodeNumber: Int,
)
