package app.miteve.domain.repository

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.DOWNLOAD_QUALITY_SD
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import kotlinx.coroutines.flow.Flow

interface DownloadRepository {
    fun observe(): Flow<List<Download>>

    suspend fun enqueueMovie(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        quality: String = DOWNLOAD_QUALITY_SD,
        description: String = "",
    ): ApiResult<Unit>

    suspend fun enqueueEpisode(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        season: Int,
        episode: Int,
        episodeTitle: String,
        quality: String = DOWNLOAD_QUALITY_SD,
        description: String = "",
    ): ApiResult<Unit>

    suspend fun remove(key: String)

    suspend fun pause(key: String)

    suspend fun resume(key: String)

    suspend fun findLocal(contentId: String, season: Int = 0, episode: Int = 0): Download?

    suspend fun storageInfo(): DownloadStorage

    suspend fun downloadDiskBytes(key: String): Long

    suspend fun setQuotaBytes(bytes: Long)
}
