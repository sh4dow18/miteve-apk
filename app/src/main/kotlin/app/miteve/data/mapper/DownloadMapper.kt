package app.miteve.data.mapper

import app.miteve.data.db.DownloadEntity
import app.miteve.domain.model.Download

fun DownloadEntity.toDomain(): Download = Download(
    key = key,
    contentId = contentId,
    title = title,
    cover = cover,
    type = type,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
    episodeTitle = episodeTitle,
    description = description,
    localUri = localUri,
    sizeBytes = sizeBytes,
    progress = progress,
    state = state,
    quality = quality,
)
