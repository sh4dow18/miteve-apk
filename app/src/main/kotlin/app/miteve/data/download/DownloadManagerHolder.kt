package app.miteve.data.download

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.DownloadManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

@UnstableApi
@Singleton
class DownloadManagerHolder @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val downloadDir: File = File(context.cacheDir, "miteve_downloads").apply { mkdirs() }
    private val databaseProvider = StandaloneDatabaseProvider(context)
    val cache = SimpleCache(downloadDir, NoOpCacheEvictor(), databaseProvider)

    fun freeBytes(): Long = try {
        downloadDir.usableSpace
    } catch (_: Exception) {
        0L
    }
    val manager: DownloadManager by lazy {
        DownloadManager(
            context,
            databaseProvider,
            cache,
            DefaultDataSource.Factory(context),
            Executors.newFixedThreadPool(2),
        )
    }
}
