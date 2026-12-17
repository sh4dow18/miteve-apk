package app.miteve.data.download

import java.util.concurrent.ConcurrentHashMap

/**
 * Visible title of each in-progress download, in memory only (same process
 * as the worker and the service). Media3's DownloadRequest does not store a
 * title, and the foreground notification needs it without blocking the main
 * thread with Room.
 */
object DownloadTitleRegistry {
    private val titles = ConcurrentHashMap<String, String>()

    fun put(key: String, title: String) {
        if (title.isNotBlank()) titles[key] = title
    }

    fun titleOf(key: String): String? = titles[key]

    fun remove(key: String) {
        titles.remove(key)
    }
}
