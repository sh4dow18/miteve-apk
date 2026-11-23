package app.miteve.data.mapper

import app.miteve.data.api.dto.ContentDto
import app.miteve.data.db.ContentEntity
import app.miteve.domain.model.Content

fun ContentDto.toDomain(): Content = Content(
    id = id,
    title = title,
    artworkUrl = artworkUrl,
    playbackUrl = playbackUrl,
    progress = progress,
)

fun ContentEntity.toDomain(): Content = Content(
    id = id,
    title = title,
    artworkUrl = artworkUrl,
    playbackUrl = playbackUrl,
    progress = progress,
)

fun Content.toEntity(): ContentEntity = ContentEntity(
    id = id,
    title = title,
    artworkUrl = artworkUrl,
    playbackUrl = playbackUrl,
    progress = progress,
)
