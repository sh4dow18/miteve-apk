package app.miteve.domain.repository

import app.miteve.domain.model.Download
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    fun observe(): Flow<List<Download>>

    suspend fun enqueueMovie(contentId: String, title: String, cover: String, remoteUrl: String)

    suspend fun enqueueEpisode(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        season: Int,
        episode: Int,
        episodeTitle: String,
    )

    suspend fun remove(key: String)

    suspend fun pause(key: String)

    suspend fun resume(key: String)

    suspend fun findLocal(contentId: String, season: Int = 0, episode: Int = 0): Download?
}
