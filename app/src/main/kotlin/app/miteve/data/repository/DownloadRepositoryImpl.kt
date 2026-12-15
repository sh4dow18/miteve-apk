package app.miteve.data.repository

import androidx.media3.common.util.UnstableApi
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import app.miteve.core.result.ApiResult
import app.miteve.data.db.DownloadDao
import app.miteve.data.db.DownloadEntity
import app.miteve.data.db.buildDownloadKey
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.data.download.DownloadTitleRegistry
import app.miteve.data.mapper.toDomain
import app.miteve.data.store.DownloadPrefs
import app.miteve.data.work.DownloadWorker
import app.miteve.domain.model.Download
import app.miteve.domain.model.DOWNLOAD_QUALITY_SD
import app.miteve.domain.model.DownloadStorage
import app.miteve.domain.repository.DownloadRepository
import app.vercel.miteve.twa.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@UnstableApi
class DownloadRepositoryImpl @Inject constructor(
    private val dao: DownloadDao,
    private val workManager: WorkManager,
    private val holder: DownloadManagerHolder,
    private val prefs: DownloadPrefs,
) : DownloadRepository {
    override fun observe(): Flow<List<Download>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun enqueueMovie(
        contentId: String,
        title: String,
        cover: String,
        remoteUrl: String,
        quality: String,
        description: String,
    ): ApiResult<Unit> {
        checkQuota()?.let { return it }
        val key = buildDownloadKey(contentId)
        val url = remoteUrl.ifBlank { defaultUrl(contentId, null, null) }
        dao.upsert(
            DownloadEntity(
                key = key,
                contentId = contentId,
                title = title,
                cover = cover,
                type = "movie",
                remoteUrl = url,
                quality = quality,
                description = description,
                state = "QUEUED",
                downloadedAt = System.currentTimeMillis(),
            ),
        )
        DownloadTitleRegistry.put(key, title)
        enqueueWork(key, url, quality)
        return ApiResult.Success(Unit)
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
        checkQuota()?.let { return it }
        val key = buildDownloadKey(contentId, season, episode)
        val url = remoteUrl.ifBlank { defaultUrl(contentId, season, episode) }
        dao.upsert(
            DownloadEntity(
                key = key,
                contentId = contentId,
                title = title,
                cover = cover,
                type = "tv-show",
                seasonNumber = season,
                episodeNumber = episode,
                episodeTitle = episodeTitle,
                remoteUrl = url,
                quality = quality,
                description = description,
                state = "QUEUED",
                downloadedAt = System.currentTimeMillis(),
            ),
        )
        DownloadTitleRegistry.put(key, title)
        enqueueWork(key, url, quality)
        return ApiResult.Success(Unit)
    }

    override suspend fun remove(key: String) {
        try {
            dao.byKey(key)?.let {
                if (it.localUri.isNotBlank()) {
                    try {
                        java.io.File(it.localUri).delete()
                    } catch (_: Exception) {
                    }
                }
                try {
                    holder.manager.removeDownload(key)
                } catch (_: Exception) {
                }
            }
        } catch (_: Exception) {
        }
        dao.deleteByKey(key)
        workManager.cancelUniqueWork(key)
        DownloadTitleRegistry.remove(key)
    }

    override suspend fun pause(key: String) {
        try {
            val current = dao.byKey(key) ?: return
            dao.updateProgress(key, current.progress, "PAUSED")
        } catch (_: Exception) {
        }
        workManager.cancelUniqueWork(key)
    }

    override suspend fun resume(key: String) {
        val row = try {
            dao.byKey(key)
        } catch (_: Exception) {
            null
        } ?: return
        if (row.state == "DONE") {
            return
        }
        dao.updateProgress(key, row.progress, "QUEUED")
        enqueueWork(key, row.remoteUrl, row.quality)
    }

    override suspend fun findLocal(contentId: String, season: Int, episode: Int): Download? {        val key = if (season > 0 && episode > 0) {
            buildDownloadKey(contentId, season, episode)
        } else {
            buildDownloadKey(contentId)
        }
        return try {
            val row = dao.byKey(key) ?: return null
            if (row.state != "DONE") {
                return null
            }
            val completed = try {
                holder.manager.downloadIndex.getDownload(key)?.state ==
                    androidx.media3.exoplayer.offline.Download.STATE_COMPLETED
            } catch (_: Exception) {
                false
            }
            if (!completed) {
                return null
            }
            row.toDomain().copy(localUri = row.remoteUrl)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Cuota consistente: usados = suma del tamaño real de cada descarga DONE
     * (sizeBytes persistido o, si quedó en 0, el índice de Media3);
     * libres = remanente de la cuota (nunca espacio del dispositivo). La
     * lógica de límite (checkQuota) no cambia: bloquea al superar la cuota.
     */
    override suspend fun storageInfo(): DownloadStorage {
        val quota = try {
            prefs.quotaBytesFlow().first()
        } catch (_: Exception) {
            DownloadPrefs.DEFAULT_QUOTA_BYTES
        }
        val used = try {
            dao.doneDownloads().sumOf { row ->
                if (row.sizeBytes > 0) row.sizeBytes else downloadDiskBytes(row.key)
            }
        } catch (_: Exception) {
            0L
        }
        return DownloadStorage(
            usedBytes = used,
            quotaBytes = quota,
            freeBytes = (quota - used).coerceAtLeast(0),
        )
    }

    /**
     * Bytes en disco según el índice de Media3 (cache real). Respaldo para
     * cards DONE cuyo sizeBytes persistido es 0.
     */
    override suspend fun downloadDiskBytes(key: String): Long = try {
        holder.manager.downloadIndex.getDownload(key)?.bytesDownloaded?.coerceAtLeast(0) ?: 0L
    } catch (_: Exception) {
        0L
    }

    override suspend fun setQuotaBytes(bytes: Long) {
        prefs.setQuotaBytes(bytes)
    }

    private suspend fun checkQuota(): ApiResult.Error? {
        val info = storageInfo()
        if (info.usedBytes < info.quotaBytes) return null
        return ApiResult.Error(
            "Cuota de descargas llena. Libera espacio o aumenta la cuota en Descargas.",
        )
    }

    private fun defaultUrl(contentId: String, season: Int?, episode: Int?): String {
        val base = BuildConfig.STREAM_HOST.trimEnd('/')
        return if (season != null && episode != null && season > 0 && episode > 0) {
            "$base/$contentId/season-$season/episode-$episode/manifest.mpd"
        } else {
            "$base/$contentId/manifest.mpd"
        }
    }

    private fun enqueueWork(key: String, url: String, quality: String = DOWNLOAD_QUALITY_SD) {
        // Sin requiresCharging: el emulador TV reporta batería ausente/UNKNOWN
        // (status=1, present=false) y el Work nunca arrancaba (0% eterno).
        // En TV real siempre hay corriente; se exige solo red no medida.
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .build()
        val request = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setConstraints(constraints)
            .setInputData(
                workDataOf(
                    DownloadWorker.KEY to key,
                    DownloadWorker.URL to url,
                    DownloadWorker.QUALITY to quality,
                ),
            )
            .addTag("miteve-download")
            .build()
        workManager.enqueueUniqueWork(key, ExistingWorkPolicy.REPLACE, request)
    }
}
