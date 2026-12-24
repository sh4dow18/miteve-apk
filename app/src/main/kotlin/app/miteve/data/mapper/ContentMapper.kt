package app.miteve.data.mapper

import app.miteve.data.api.dto.ContentDto
import app.miteve.data.db.ContentEntity
import app.miteve.domain.model.Content

fun ContentDto.toDomain(): Content = Content(
    id = id,
    title = title,
    // Card poster at w342; backdrops stay at w780.
    cover = tmdbImage(cover, 342),
    background = tmdbImage(background, 780),
    description = description,
    tagline = tagline,
    rating = rating,
    age = age,
    year = year,
    type = type,
    trailer = trailer,
    comingSoon = comingSoon,
    artworkUrl = tmdbImage(artworkUrl.ifBlank { cover }, 342),
    playbackUrl = playbackUrl,
    progress = progress,
    endTime = endTime,
    note = note,
    genres = genresList.map { it.toDomain() },
)

fun ContentEntity.toDomain(): Content = Content(
    id = id,
    title = title,
    cover = tmdbImage(cover, 342),
    background = tmdbImage(background, 780),
    description = description,
    tagline = tagline,
    rating = rating,
    age = age,
    year = year,
    type = type,
    artworkUrl = tmdbImage(cover, 342),
    progress = progress,
    note = note,
    genres = genresCsv.split("|").filter { it.isNotBlank() }.map {
        val parts = it.split(":", limit = 2)
        app.miteve.domain.model.Genre(parts.getOrNull(0)?.toLongOrNull() ?: 0, parts.getOrNull(1).orEmpty())
    },
)

fun Content.toEntity(): ContentEntity = ContentEntity(
    id = id,
    title = title,
    cover = cover.ifBlank { artworkUrl },
    background = background,
    description = description,
    tagline = tagline,
    note = note,
    genresCsv = genres.joinToString("|") { "${it.id}:${it.name}" },
    rating = rating,
    age = age,
    year = year,
    type = type,
    progress = progress,
)
