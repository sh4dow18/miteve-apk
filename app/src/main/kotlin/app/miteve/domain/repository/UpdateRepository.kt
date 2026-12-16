package app.miteve.domain.repository

import app.miteve.domain.model.ReleaseInfo
import app.miteve.domain.model.UpdateDownloadStatus

interface UpdateRepository {
    suspend fun latestRelease(): ReleaseInfo?
}

interface UpdateInstaller {
    fun enqueue(apkUrl: String): Long?
    fun status(downloadId: Long): UpdateDownloadStatus
    fun install(): Boolean

    /** Borra el APK residual de una actualización anterior; seguro en cada arranque. */
    fun cleanupResidualApk()
}
