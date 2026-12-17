package app.miteve.domain.model

data class TmdbTitle(
    val id: Long,
    val title: String,
    val poster: String = "",
    val backdrop: String = "",
    val overview: String = "",
    val rating: Float = 0f,
    val year: Int = 0,
    val movie: Boolean = true,
)

data class TmdbGenreRow(
    val genreId: Int,
    val genreName: String,
    val items: List<TmdbTitle> = emptyList(),
)

data class TmdbDetail(
    val id: Long,
    val title: String,
    val poster: String = "",
    val backdrop: String = "",
    val overview: String = "",
    val rating: Float = 0f,
    val year: Int = 0,
    val movie: Boolean = true,
    val genres: List<String> = emptyList(),
    val runtimeMinutes: Int? = null,
    val trailerKey: String = "",
)
