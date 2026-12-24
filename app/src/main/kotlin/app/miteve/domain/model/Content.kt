package app.miteve.domain.model

data class Content(
    val id: String,
    val title: String,
    val cover: String = "",
    val background: String = "",
    val description: String = "",
    val tagline: String? = null,
    val rating: Float = 0f,
    val age: Int = 0,
    val year: Int = 0,
    val type: String = "",
    val trailer: String = "",
    val comingSoon: Boolean = false,
    val artworkUrl: String = "",
    val playbackUrl: String = "",
    val progress: Float = 0f,
    val note: String? = null,
    val genres: List<Genre> = emptyList(),
    /** Marked end (seconds) on the content itself; web EndTime overlay. Movies carry the mark here. */
    val endTime: Long? = null,
) {
    val displayArtwork: String = cover.ifBlank { artworkUrl }

    /** The hero (and cards) need at least one resolvable image. */
    val hasImages: Boolean get() = background.isNotBlank() || displayArtwork.isNotBlank()
}
