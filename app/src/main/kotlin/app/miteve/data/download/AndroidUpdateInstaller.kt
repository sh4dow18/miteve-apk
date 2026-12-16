package app.miteve.data.download

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import app.miteve.domain.model.UpdateDownloadStatus
import app.miteve.domain.repository.UpdateInstaller
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidUpdateInstaller @Inject constructor(
    @ApplicationContext private val context: Context,
) : UpdateInstaller {
    override fun enqueue(apkUrl: String): Long? = try {
        apkFile()?.takeIf { it.exists() }?.delete()
        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle("Miteve")
            .setDescription("Descargando actualización")
            .setMimeType(APK_MIME)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, APK_NAME)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        manager().enqueue(request)
    } catch (_: Exception) {
        null
    }

    override fun status(downloadId: Long): UpdateDownloadStatus = try {
        val cursor = manager().query(DownloadManager.Query().setFilterById(downloadId))
        cursor.use {
            if (!it.moveToFirst()) {
                UpdateDownloadStatus.Failed
            } else {
                val status = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> UpdateDownloadStatus.Success
                    DownloadManager.STATUS_FAILED -> UpdateDownloadStatus.Failed
                    else -> {
                        val done = it.getLong(
                            it.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR),
                        )
                        val total = it.getLong(
                            it.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES),
                        )
                        val percent = if (total > 0) {
                            ((done * 100) / total).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        UpdateDownloadStatus.Running(percent)
                    }
                }
            }
        }
    } catch (_: Exception) {
        UpdateDownloadStatus.Failed
    }

    override fun install(): Boolean {
        return try {
            val file = apkFile()?.takeIf { it.exists() } ?: return false
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, APK_MIME)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun cleanupResidualApk() {
        try {
            apkFile()?.takeIf { it.exists() }?.delete()
        } catch (_: Exception) {
        }
    }

    private fun manager(): DownloadManager =
        context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    private fun apkFile(): File? =
        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { File(it, APK_NAME) }

    private companion object {
        const val APK_MIME = "application/vnd.android.package-archive"
        const val APK_NAME = "miteve-update.apk"
    }
}
