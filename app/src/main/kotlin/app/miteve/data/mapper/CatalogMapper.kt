package app.miteve.data.mapper

import app.miteve.data.api.dto.CommentDto
import app.miteve.data.api.dto.ContainerDto
import app.miteve.data.api.dto.ContinueWatchingDto
import app.miteve.data.api.dto.EpisodeDto
import app.miteve.data.api.dto.EpisodeMetadataDto
import app.miteve.data.api.dto.GenreDto
import app.miteve.data.api.dto.NextEpisodeDto
import app.miteve.data.api.dto.SeasonDto
import app.miteve.domain.model.Comment
import app.miteve.domain.model.Container
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.model.Episode
import app.miteve.domain.model.EpisodeMetadata
import app.miteve.domain.model.Genre
import app.miteve.domain.model.NextEpisode
import app.miteve.domain.model.Season

fun ContainerDto.toDomain(): Container = Container(
    id = id,
    name = name,
    items = elementsList.mapNotNull { it.content?.toDomain() },
)

fun GenreDto.toDomain(): Genre = Genre(
    id = id,
    name = name,
)

fun SeasonDto.toDomain(): Season = Season(
    id = id,
    seasonNumber = seasonNumber,
    episodes = episodesList.map { it.toDomain() },
)

fun EpisodeDto.toDomain(): Episode = Episode(
    id = id,
    episodeNumber = episodeNumber,
    title = title,
    description = description.orEmpty(),
    cover = cover,
)

fun ContinueWatchingDto.toDomain(): ContinueWatchingEntry? {
    val dtoContent = content ?: return null
    return ContinueWatchingEntry(
        id = id,
        timeSeconds = time,
        content = dtoContent.toDomain(),
        episodeId = episode?.id,
        episodeNumber = episode?.episodeNumber ?: 0,
    )
}

fun CommentDto.toDomain(): Comment = Comment(
    id = id,
    message = message,
    rating = rating,
    profileName = profileName,
)

fun EpisodeMetadataDto.toDomain(): EpisodeMetadata = EpisodeMetadata(
    episodeId = id,
    beginIntro = beginIntro,
    endIntro = endIntro,
    beginCredits = beginCredits,
)

fun NextEpisodeDto.toDomain(): NextEpisode = NextEpisode(
    episodeId = id,
    seasonNumber = seasonNumber,
    episodeNumber = episodeNumber,
)
