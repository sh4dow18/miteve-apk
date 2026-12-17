package app.miteve.data.work

import android.content.Context
import android.net.Uri
import androidx.hilt.work.HiltWorker
import androidx.media3.common.MediaItem
import androidx.media3.common.StreamKey
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadHelper
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import app.miteve.data.db.DownloadDao
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.data.store.DownloadPrefs
import app.miteve.domain.model.DOWNLOAD_QUALITY_FULL_HD
import app.miteve.domain.model.DOWNLOAD_QUALITY_SD
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.delay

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
        // Quality chosen by the user and persisted in Room: SD downloads
        // only the first variant <= 720p (web mirror); Full HD downloads the
        // full manifest (including the high variant).
        val quality = inputData.getString(QUALITY) ?: DOWNLOAD_QUALITY_SD
        val requestBuilder = DownloadRequest.Builder(key, Uri.parse(url))
        if (quality != DOWNLOAD_QUALITY_FULL_HD) {
            sdStreamKeys(url)?.takeIf { it.isNotEmpty() }?.let { requestBuilder.setStreamKeys(it) }
        }
        val request = requestBuilder.build()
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
                    // Actual size on disk: downloaded bytes (contentLength in
                    // DASH may be unknown and would persist 0 B).
                    val size = download.bytesDownloaded.takeIf { it > 0 }
                        ?: download.contentLength.coerceAtLeast(0)
                    dao.markDone(key, url, size)
                    setProgress(workDataOf(PROGRESS to 100))
                    return Result.success()
                }
                Download.STATE_FAILED -> {
                    dao.markFailed(key)
                    return if (runAttemptCount > 5) Result.failure() else Result.retry()
                }
                else -> {
                    // Real progress: bytes over length when known;
                    // otherwise (DASH with unknown length), Media3's
                    // percentDownloaded (0-100 over downloaded tracks).
                    val pct = when {
                        download != null && download.contentLength > 0 ->
                            ((download.bytesDownloaded * 100) / download.contentLength).toInt()
                        download != null && download.percentDownloaded >= 0 ->
                            download.percentDownloaded.toInt()
                        else -> lastProgress
                    }.coerceIn(5, 99)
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

    /**
     * Resolves the manifest's SD StreamKeys (mirror of web
     * `useBulkOfflineDownload`): per period, first video variant with height <= 720 (or the
     * lowest bitrate if none); all other tracks (audio/subtitles) complete.
     * null if it could not be resolved (downloads as before).
     */
    private suspend fun sdStreamKeys(url: String): List<StreamKey>? {
        var helper: DownloadHelper? = null
        try {
            return withTimeoutOrNull(SD_MANIFEST_TIMEOUT_MS) {
                withContext(Dispatchers.Main) {
                    val result = CompletableDeferred<List<StreamKey>?>()
                    try {
                        helper = DownloadHelper.forMediaItem(applicationContext, MediaItem.fromUri(url))
                    } catch (_: Exception) {
                        result.complete(null)
                        return@withContext result.await()
                    }
                    val resolved = helper ?: return@withContext null
                    resolved.prepare(object : DownloadHelper.Callback {
                        override fun onPrepared(helper: DownloadHelper) {
                            val keys = try {
                                buildSdStreamKeys(helper)
                            } catch (_: Exception) {
                                null
                            }
                            result.complete(keys)
                        }

                        override fun onPrepareError(helper: DownloadHelper, e: IOException) {
                            result.complete(null)
                        }
                    })
                    result.await()
                }
            }
        } catch (_: Exception) {
            return null
        } finally {
            try {
                helper?.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun buildSdStreamKeys(helper: DownloadHelper): List<StreamKey>? {
        val keys = mutableListOf<StreamKey>()
        var pickedVideo = false
        for (period in 0 until helper.periodCount) {
            val groups = helper.getTrackGroups(period)
            data class Variant(val group: Int, val track: Int, val height: Int, val bitrate: Int)
            val videos = mutableListOf<Variant>()
            for (g in 0 until groups.length) {
                val group = groups.get(g)
                for (i in 0 until group.length) {
                    val format = group.getFormat(i)
                    if ((format.sampleMimeType ?: "").startsWith("video") && format.height > 0) {
                        videos.add(Variant(g, i, format.height, format.bitrate))
                    }
                }
            }
            val chosen = videos.firstOrNull { it.height <= 720 }
                ?: videos.minWithOrNull(compareBy({ if (it.bitrate > 0) it.bitrate else Int.MAX_VALUE }, { it.height }))
            if (chosen != null) {
                keys.add(StreamKey(period, chosen.group, chosen.track))
                pickedVideo = true
            }
            // Rest: all non-video tracks (audio, subtitles, images).
            for (g in 0 until groups.length) {
                val group = groups.get(g)
                val hasVideo = (0 until group.length).any {
                    (group.getFormat(it).sampleMimeType ?: "").startsWith("video")
                }
                if (!hasVideo) {
                    for (i in 0 until group.length) {
                        keys.add(StreamKey(period, g, i))
                    }
                }
            }
        }
        return if (pickedVideo) keys else null
    }

    companion object {
        const val KEY = "key"
        const val URL = "url"
        const val QUALITY = "quality"
        const val PROGRESS = "progress"
        const val SD_MANIFEST_TIMEOUT_MS = 20_000L
    }
}
