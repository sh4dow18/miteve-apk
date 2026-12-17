package app.miteve.data.work

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.scheduler.Scheduler
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.media3.exoplayer.offline.DownloadService
import app.miteve.core.device.isTvDevice
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.data.download.DownloadTitleRegistry
import app.miteve.presentation.MobileActivity
import app.miteve.presentation.TvActivity
import app.miteve.R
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

    override fun onCreate() {
        super.onCreate()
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
    ): Notification {
        val first = downloads.firstOrNull()
        val key = first?.request?.id
        val title = key?.let { DownloadTitleRegistry.titleOf(it) }
            ?: getString(R.string.app_name)
        // Same calculation as the worker: known bytes or percentDownloaded;
        // without length it sticks at the fallback (5%).
        val pct = when {
            first != null && first.contentLength > 0 ->
                ((first.bytesDownloaded * 100) / first.contentLength).toInt()

            first != null && first.percentDownloaded >= 0 ->
                first.percentDownloaded.toInt()

            else -> 5
        }.coerceIn(0, 100)
        val activityClass = if (isTvDevice(this)) {
            TvActivity::class.java
        } else {
            MobileActivity::class.java
        }
        // Explicit intent to the foreground activity according to the
        // device (avoids the chooser with both activities) + deep link
        // to the Downloads page.
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(Intent.ACTION_VIEW, Uri.parse("miteve://downloads"))
                .setClass(this, activityClass),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        fun actionIntent(action: String): PendingIntent = PendingIntent.getBroadcast(
            this,
            (key ?: action).hashCode() + action.length,
            Intent(action).setClass(this, DownloadActionReceiver::class.java)
                .putExtra(DownloadActionReceiver.EXTRA_KEY, key),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return NotificationCompat.Builder(this, "miteve_downloads")
            .setSmallIcon(R.drawable.ic_notification_icon)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("$pct% · $title")
            .setContentIntent(contentIntent)
            .setProgress(100, pct, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(
                android.R.drawable.ic_media_pause,
                "Pausar",
                actionIntent(DownloadActionReceiver.ACTION_PAUSE),
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Cancelar",
                actionIntent(DownloadActionReceiver.ACTION_CANCEL),
            )
            .build()
    }
}
