package app.miteve.data.download

import java.util.concurrent.ConcurrentHashMap

/**
 * Título visible de cada descarga en curso, solo en memoria (mismo proceso
 * que el worker y el servicio). El DownloadRequest de Media3 no guarda
 * título, y la notificación foreground lo necesita sin bloquear el hilo
 * principal con Room.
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
