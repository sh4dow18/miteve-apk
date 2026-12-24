package app.miteve.data.api.dto

data class ContentDto(
    val id: String = "",
    val title: String = "",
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
    val endTime: Long? = null,
    val note: String? = null,
    val genresList: List<GenreDto> = emptyList(),
)

data class ContainerDto(
    val id: Long = 0,
    val name: String = "",
    val elementsList: List<ContainerElementDto> = emptyList(),
)

data class ContainerElementDto(
    val id: Long = 0,
    val position: Int = 0,
    val content: ContentDto? = null,
)

data class ContinueWatchingRequestDto(
    val profileId: Long = 0,
    val contentId: String = "",
    val episodeId: String? = null,
    val time: Long = 0,
)

data class PageResponseDto<T>(
    val content: List<T> = emptyList(),
    val totalPages: Int = 0,
    val totalElements: Long = 0,
    val number: Int = 0,
)
