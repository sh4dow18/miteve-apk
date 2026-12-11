package app.miteve.data.mapper

import app.miteve.data.api.dto.TmdbDetailDto
import app.miteve.data.api.dto.TmdbTitleDto
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbTitle

fun tmdbImage(path: String?, size: Int = 500): String =
    if (path.isNullOrBlank()) {
        ""
    } else if (path.startsWith("http")) {
        path
    } else {
        "https://image.tmdb.org/t/p/w$size$path"
    }

fun TmdbTitleDto.toDomain(movie: Boolean): TmdbTitle = TmdbTitle(
    id = id,
    title = title ?: name.orEmpty(),
    poster = tmdbImage(poster_path),
    backdrop = tmdbImage(backdrop_path, 780),
    overview = overview,
    rating = vote_average,
    year = (release_date ?: first_air_date).orEmpty().take(4).toIntOrNull() ?: 0,
    movie = movie,
)

fun TmdbDetailDto.toDomain(movie: Boolean): TmdbDetail = TmdbDetail(
    id = id,
    title = title ?: name.orEmpty(),
    poster = tmdbImage(poster_path),
    backdrop = tmdbImage(backdrop_path, 780),
    overview = overview,
    rating = vote_average,
    year = (release_date ?: first_air_date).orEmpty().take(4).toIntOrNull() ?: 0,
    movie = movie,
)
