package app.miteve.data.mapper

import app.miteve.data.api.dto.TmdbDetailDto
import app.miteve.data.api.dto.TmdbTitleDto
import app.miteve.data.api.dto.TmdbVideosDto
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbTitle

fun tmdbImage(path: String?, size: Int = 500): String =
    if (path.isNullOrBlank()) {
        ""
    } else if (path.startsWith("http")) {
        // URLs absolutas de TMDB pueden venir en /original/ o /w1280/:
        // se normalizan al tamaño pedido para no descargar full-size.
        path.replace("/original/", "/w$size/").replace("/w1280/", "/w$size/")
    } else {
        "https://image.tmdb.org/t/p/w$size$path"
    }

fun TmdbTitleDto.toDomain(movie: Boolean): TmdbTitle = TmdbTitle(
    id = id,
    title = title ?: name.orEmpty(),
    // Póster de card a w342; los backdrops siguen a w780.
    poster = tmdbImage(poster_path, 342),
    backdrop = tmdbImage(backdrop_path, 780),
    overview = overview,
    rating = vote_average,
    year = (release_date ?: first_air_date).orEmpty().take(4).toIntOrNull() ?: 0,
    movie = movie,
)

fun TmdbDetailDto.toDomain(movie: Boolean): TmdbDetail = TmdbDetail(
    id = id,
    title = title ?: name.orEmpty(),
    // Se mantiene w500: TmdbDetail.poster es fallback del arte grande del hero.
    poster = tmdbImage(poster_path),
    backdrop = tmdbImage(backdrop_path, 780),
    overview = overview,
    rating = vote_average,
    year = (release_date ?: first_air_date).orEmpty().take(4).toIntOrNull() ?: 0,
    movie = movie,
    genres = genres.mapNotNull { it.name.takeIf(String::isNotBlank) },
    runtimeMinutes = runtime ?: episode_run_time.firstOrNull(),
    trailerKey = videos?.youtubeTrailerKey().orEmpty(),
)

/** Tráiler oficial de YouTube si lo hay; si no, el primer video de YouTube. */
private fun TmdbVideosDto.youtubeTrailerKey(): String? {
    val youTube = results.filter { it.site.equals("YouTube", ignoreCase = true) }
    return (youTube.firstOrNull { it.type.equals("trailer", ignoreCase = true) && it.official }
        ?: youTube.firstOrNull { it.type.equals("trailer", ignoreCase = true) }
        ?: youTube.firstOrNull())?.key?.takeIf { it.isNotBlank() }
}
