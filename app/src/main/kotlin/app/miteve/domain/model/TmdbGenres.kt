package app.miteve.domain.model

data class TmdbGenre(
    val id: Int,
    val name: String,
)

val TMDB_GENRES = listOf(
    TmdbGenre(28, "Acción"),
    TmdbGenre(12, "Aventura"),
    TmdbGenre(16, "Animación"),
    TmdbGenre(35, "Comedia"),
    TmdbGenre(80, "Crimen"),
    TmdbGenre(18, "Drama"),
    TmdbGenre(10751, "Familiar"),
    TmdbGenre(14, "Fantasía"),
    TmdbGenre(36, "Historia"),
    TmdbGenre(27, "Terror"),
    TmdbGenre(10749, "Romance"),
    TmdbGenre(878, "Ciencia Ficción"),
    TmdbGenre(53, "Thriller"),
    TmdbGenre(10752, "Bélica"),
    TmdbGenre(37, "Western"),
    TmdbGenre(99, "Documental"),
    TmdbGenre(9648, "Misterio"),
    TmdbGenre(10402, "Musical"),
)
