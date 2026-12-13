package app.miteve.data.api.dto

data class TmdbPagedDto(
    val results: List<TmdbTitleDto> = emptyList(),
    val total_pages: Int = 0,
)

data class TmdbTitleDto(
    val id: Long = 0,
    val title: String? = null,
    val name: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val overview: String = "",
    val vote_average: Float = 0f,
    val release_date: String? = null,
    val first_air_date: String? = null,
)

data class TmdbGenresDto(
    val genres: List<TmdbGenreDto> = emptyList(),
)

data class TmdbGenreDto(
    val id: Int = 0,
    val name: String = "",
)

data class TmdbDetailDto(
    val id: Long = 0,
    val title: String? = null,
    val name: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val overview: String = "",
    val vote_average: Float = 0f,
    val release_date: String? = null,
    val first_air_date: String? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    val runtime: Int? = null,
    val episode_run_time: List<Int> = emptyList(),
    val videos: TmdbVideosDto? = null,
)

data class TmdbVideosDto(
    val results: List<TmdbVideoDto> = emptyList(),
)

data class TmdbVideoDto(
    val key: String = "",
    val site: String = "",
    val type: String = "",
    val official: Boolean = false,
)
