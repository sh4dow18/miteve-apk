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
)
