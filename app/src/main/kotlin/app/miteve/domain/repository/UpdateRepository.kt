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

    /** Deletes the residual APK from a previous update; safe on every startup. */
    fun cleanupResidualApk()
}
