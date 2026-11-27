package app.miteve.domain.model

data class Container(
    val id: Long,
    val name: String,
    val items: List<Content> = emptyList(),
)

data class Genre(
    val id: Long,
    val name: String,
)

data class Season(
    val id: String,
    val seasonNumber: Int,
    val episodes: List<Episode> = emptyList(),
)

data class Episode(
    val id: String,
    val episodeNumber: Int,
    val title: String,
    val description: String = "",
    val cover: String = "",
)

data class PagedContent(
    val items: List<Content> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 1,
)
