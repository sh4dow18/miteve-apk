package app.miteve.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import app.miteve.data.db.DownloadDao
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.data.store.DownloadPrefs
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@UnstableApi
@HiltWorker
class DownloadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: DownloadDao,
    private val holder: DownloadManagerHolder,
    private val prefs: DownloadPrefs,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = runCatching {
        withContext(Dispatchers.IO) {
            val key = inputData.getString(KEY) ?: return@withContext Result.failure()
            val url = inputData.getString(URL) ?: return@withContext Result.failure()
            doDownload(key, url)
        }
    }.getOrElse {
        try {
            val key = inputData.getString(KEY)
            if (key != null) {
                dao.markFailed(key)
            }
        } catch (_: Exception) {
        }
        if (runAttemptCount > 5) Result.failure() else Result.retry()
    }

    private suspend fun doDownload(key: String, url: String): Result {
        dao.updateProgress(key, 5, "DOWNLOADING")
        setProgress(workDataOf(PROGRESS to 5))
        val request = DownloadRequest.Builder(key, Uri.parse(url)).build()
        val manager = holder.manager
        try {
            DownloadService.sendAddDownload(
                applicationContext,
                MiteveDownloadService::class.java,
                request,
                false,
            )
        } catch (_: Exception) {
            manager.addDownload(request)
        }
        var lastProgress = 5
        var ticks = 0
        while (true) {
            if (isStopped) {
                dao.updateProgress(key, lastProgress, "PAUSED")
                return Result.success()
            }
            ticks++
            if (ticks % 8 == 0 && isOverQuota()) {
                dao.updateProgress(key, lastProgress, "PAUSED")
                return Result.success()
            }
            val download = try {
                manager.downloadIndex.getDownload(key)
            } catch (_: Exception) {
                null
            }
            when (download?.state) {
                Download.STATE_COMPLETED -> {
                    val size = download.contentLength.coerceAtLeast(0)
                    dao.markDone(key, url, size)
                    setProgress(workDataOf(PROGRESS to 100))
                    return Result.success()
                }
                Download.STATE_FAILED -> {
                    dao.markFailed(key)
                    return if (runAttemptCount > 5) Result.failure() else Result.retry()
                }
                else -> {
                    val pct = if (download != null && download.contentLength > 0) {
                        ((download.bytesDownloaded * 100) / download.contentLength).toInt().coerceIn(5, 99)
                    } else {
                        lastProgress
                    }
                    if (pct != lastProgress) {
                        lastProgress = pct
                        dao.updateProgress(key, pct, "DOWNLOADING")
                        setProgress(workDataOf(PROGRESS to pct))
                    }
                    delay(800)
                }
            }
        }
    }

    private suspend fun isOverQuota(): Boolean = try {
        dao.downloadedBytes() >= prefs.quotaBytesFlow().first()
    } catch (_: Exception) {
        false
    }

    companion object {
        const val KEY = "key"
        const val URL = "url"
        const val PROGRESS = "progress"
    }
}
