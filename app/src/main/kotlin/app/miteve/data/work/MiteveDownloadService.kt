package app.miteve.data.work

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.scheduler.Requirements
import androidx.media3.exoplayer.scheduler.Scheduler
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.offline.DownloadService
import app.miteve.data.download.DownloadManagerHolder
import app.vercel.miteve.twa.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@UnstableApi
@AndroidEntryPoint
class MiteveDownloadService : DownloadService(
    1,
    1000L,
    "miteve_downloads",
    R.string.app_name,
    0,
) {
    @Inject
    lateinit var holder: DownloadManagerHolder
    private lateinit var helper: DownloadNotificationHelper

    override fun onCreate() {
        super.onCreate()
        helper = DownloadNotificationHelper(this, "miteve_downloads")
        createChannel()
    }

    private fun createChannel() {
        val mgr = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            "miteve_downloads",
            "Descargas",
            NotificationManager.IMPORTANCE_LOW,
        )
        mgr.createNotificationChannel(channel)
    }

    override fun getDownloadManager(): DownloadManager = holder.manager

    override fun getScheduler(): Scheduler? = null

    override fun getForegroundNotification(
        downloads: MutableList<Download>,
        notMetRequirements: Int,
    ): Notification = helper.buildProgressNotification(
        this,
        R.drawable.ic_notification_icon,
        null,
        null,
        downloads,
        notMetRequirements,
    )
}
