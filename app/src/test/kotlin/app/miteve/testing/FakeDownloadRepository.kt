package app.miteve.testing

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import app.miteve.domain.repository.DownloadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeDownloadRepository : DownloadRepository {
    var items: List<Download> = emptyList()
    var quotaBytes: Long = 2L * 1024 * 1024 * 1024
    var usedBytes: Long = 0
    var enqueueCalls = 0

    override fun observe(): Flow<List<Download>> = flowOf(items)

    override suspend fun enqueueMovie(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        quality: String,
        description: String,
    ): ApiResult<Unit> {
        enqueueCalls++
        return if (usedBytes >= quotaBytes) {
            ApiResult.Error("Cuota de descargas llena.")
        } else {
            ApiResult.Success(Unit)
        }
    }

    override suspend fun enqueueEpisode(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        season: Int,
        episode: Int,
        episodeTitle: String,
        quality: String,
        description: String,
    ): ApiResult<Unit> {
        enqueueCalls++
        return if (usedBytes >= quotaBytes) {
            ApiResult.Error("Cuota de descargas llena.")
        } else {
            ApiResult.Success(Unit)
        }
    }

    override suspend fun remove(key: String) = Unit

    override suspend fun pause(key: String) = Unit

    override suspend fun resume(key: String) = Unit

    override suspend fun findLocal(contentId: String, season: Int, episode: Int): Download? = null

    override suspend fun storageInfo(): DownloadStorage =
        DownloadStorage(usedBytes = usedBytes, quotaBytes = quotaBytes, freeBytes = (quotaBytes - usedBytes).coerceAtLeast(0))

    override suspend fun downloadDiskBytes(key: String): Long = 0L

    override suspend fun setQuotaBytes(bytes: Long) {
        quotaBytes = bytes
    }
}
