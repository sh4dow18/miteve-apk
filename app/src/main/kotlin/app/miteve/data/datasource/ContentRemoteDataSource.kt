package app.miteve.data.datasource

import app.miteve.data.api.MiteveApi
import app.miteve.data.api.dto.BugReportRequestDto
import app.miteve.data.api.dto.CommentRequestDto
import app.miteve.data.api.dto.ContinueWatchingRequestDto
import app.miteve.data.api.dto.SuggestRequestDto
import app.miteve.data.mapper.toDomain
import app.miteve.data.mapper.tmdbImage
import app.miteve.domain.model.Container
import app.miteve.domain.model.Content
import app.miteve.domain.model.EpisodeMetadata
import app.miteve.domain.model.Genre
import app.miteve.domain.model.NextEpisode
import app.miteve.domain.model.Season
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ContentRemoteDataSource @Inject constructor(
    private val api: MiteveApi,
) {
    // DTO→domain mapping runs on Dispatchers.IO to avoid blocking Main.
    suspend fun recentContents(): List<Content> = withContext(Dispatchers.IO) {
        api.recentContents().map { it.toDomain() }
    }

    suspend fun comingSoon(): List<Content> = withContext(Dispatchers.IO) {
        api.comingSoon().map { it.toDomain() }
    }

    suspend fun topWatched(): List<Content> = withContext(Dispatchers.IO) {
        api.topWatched().map { it.toDomain() }
    }

    suspend fun contentById(id: String): Content = withContext(Dispatchers.IO) {
        api.contentById(id).toDomain()
    }

    suspend fun searchByTitle(title: String): List<Content> = withContext(Dispatchers.IO) {
        try {
            api.likeByTitle(title).map { it.toDomain() }
        } catch (_: Exception) {
            api.searchByTitle(title).content.map { it.toDomain() }
        }
    }

    suspend fun moviesContainers(): List<Container> = withContext(Dispatchers.IO) {
        api.containersByType(1).map { it.toDomain() }
    }

    suspend fun seriesContainers(): List<Container> = withContext(Dispatchers.IO) {
        api.containersByType(2).map { it.toDomain() }
    }

    suspend fun genres(): List<Genre> = withContext(Dispatchers.IO) {
        api.genres().map { it.toDomain() }
    }

    suspend fun contentsByGenre(
        genreId: Long,
        page: Int = 0,
    ): app.miteve.data.api.dto.PageResponseDto<app.miteve.data.api.dto.ContentDto> =
        api.byGenre(genreId, page)

    /** Full catalog to exclude what already exists from Suggest (like the web). */
    suspend fun allContents(): List<Content> = withContext(Dispatchers.IO) {
        api.allContents().content.map { it.toDomain() }
    }

    /** true if this title was already suggested (disables the button, like the web). */
    suspend fun suggestedExists(tmdbId: Long, movie: Boolean): Boolean =
        api.suggestedExists(tmdbId, if (movie) 1 else 2)

    suspend fun similar(id: String): List<Content> = withContext(Dispatchers.IO) {
        api.similar(id).content.map { it.toDomain() }
    }

    suspend fun recommendations(profileId: Long): List<Content> = withContext(Dispatchers.IO) {
        api.recommendations(profileId).map { it.toDomain() }
    }

    suspend fun watchAgain(profileId: Long): List<Content> = withContext(Dispatchers.IO) {
        api.watchAgain(profileId).map { it.toDomain() }
    }

    suspend fun continueWatchingEntries(profileId: Long): List<app.miteve.domain.model.ContinueWatchingEntry> =
        withContext(Dispatchers.IO) {
            api.continueWatchingByProfile(profileId).mapNotNull { it.toDomain() }
        }

    suspend fun favorites(profileId: Long): List<Content> = withContext(Dispatchers.IO) {
        api.favorites(profileId).map { it.toDomain() }
    }

    suspend fun addFavorite(profileId: Long, contentId: String) {
        api.addFavorite(profileId, contentId)
    }

    suspend fun removeFavorite(profileId: Long, contentId: String) {
        api.removeFavorite(profileId, contentId)
    }

    /**
     * Initial continue-watching POST. Returns the record id (the manual 201
     * returned `447`): accepts an object `{"id":…}` or a bare numeric
     * body. null if it could not be extracted.
     */
    suspend fun createContinueWatching(
        profileId: Long,
        contentId: String,
        episodeId: String?,
        timeSeconds: Long,
    ): Long? = try {
        val raw = api.addContinueWatching(
            ContinueWatchingRequestDto(
                profileId = profileId,
                contentId = contentId,
                episodeId = episodeId,
                time = timeSeconds,
            ),
        ).use { it.string() }
        parseContinueWatchingId(raw)
    } catch (_: Exception) {
        null
    }

    suspend fun updateContinueWatchingTime(id: Long, timeSeconds: Long) {
        api.updateContinueWatchingTime(id, mapOf("time" to timeSeconds))
    }

    suspend fun comments(contentId: String): List<app.miteve.domain.model.Comment> =
        withContext(Dispatchers.IO) {
            api.commentsByContent(contentId).map { it.toDomain() }
        }
    suspend fun postComment(profileId: Long, contentId: String, message: String, rating: Int): Unit =
        api.postComment(CommentRequestDto(profileId, contentId, message, rating.coerceIn(1, 10)))

    suspend fun removeContinueWatching(id: Long) {
        api.removeContinueWatching(id)
    }

    suspend fun postBugReport(userId: Long, message: String): Unit =
        api.postBugReport(BugReportRequestDto(userId, message))

    suspend fun postSuggest(userId: Long, message: String, movie: Boolean, tmdbId: Long = 0): Unit =
        api.postSuggest(SuggestRequestDto(userId, message, tmdbId, if (movie) 1 else 2))

    suspend fun episodeMetadata(episodeId: String): EpisodeMetadata =
        withContext(Dispatchers.IO) {
            api.episodeMetadata(episodeId).toDomain()
        }

    suspend fun nextEpisode(episodeId: String): NextEpisode? =
        withContext(Dispatchers.IO) {
            try {
                api.nextEpisode(episodeId)?.toDomain()
            } catch (_: Exception) {
                null
            }
        }

    suspend fun history(profileId: Long): List<app.miteve.domain.model.HistoryEntry> =
        withContext(Dispatchers.IO) {
            api.historyByProfile(profileId).map {
                app.miteve.domain.model.HistoryEntry(
                    id = it.id,
                    contentId = it.content.id,
                    title = it.content.title,
                    // The history cover arrived raw (TMDB relative path);
                    // it is resolved like the rest of the mappers (see fix 4025eb7).
                    cover = tmdbImage(it.content.cover),
                    timeSeconds = it.time,
                    viewedAt = it.viewedAt,
                    viewCount = it.viewCount,
                )
            }
        }

    suspend fun seasonsByContentId(id: String): List<Season> =
        withContext(Dispatchers.IO) {
            api.seasonsByContentId(id).map { season ->
                // The seasons list does not include episodes (MiniSeasonResponse);
                // they are completed per season best-effort to avoid breaking the screen.
                val episodes = try {
                    api.episodesBySeason(season.id)
                } catch (_: Exception) {
                    emptyList()
                }
                season.copy(episodesList = episodes).toDomain()
            }
        }
}

private val continueWatchingIdRegex = Regex("\"id\"\\s*:\\s*\"?(\\d+)\"?")

/** Extracts the record id from the continue-watching POST (`{"id":447}` or `447`). */
internal fun parseContinueWatchingId(raw: String): Long? =
    continueWatchingIdRegex.find(raw)?.groupValues?.getOrNull(1)?.toLongOrNull()
        ?: raw.trim().toLongOrNull()
