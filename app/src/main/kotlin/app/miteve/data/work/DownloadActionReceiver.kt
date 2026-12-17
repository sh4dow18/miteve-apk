package app.miteve.data.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.miteve.domain.repository.DownloadRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Download notification actions (Pause/Cancel). The BroadcastReceiver has
 * no coroutine scope, so it uses goAsync + IO and the repository's existing
 * use cases (same logic as the UI).
 */
@AndroidEntryPoint
class DownloadActionReceiver : BroadcastReceiver() {
    @Inject
    lateinit var repository: DownloadRepository

    override fun onReceive(context: Context?, intent: Intent?) {
        val key = intent?.getStringExtra(EXTRA_KEY) ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_PAUSE -> repository.pause(key)
                    ACTION_CANCEL -> repository.remove(key)
                }
            } catch (_: Exception) {
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_PAUSE = "app.miteve.action.PAUSE_DOWNLOAD"
        const val ACTION_CANCEL = "app.miteve.action.CANCEL_DOWNLOAD"
        const val EXTRA_KEY = "download_key"
    }
}
