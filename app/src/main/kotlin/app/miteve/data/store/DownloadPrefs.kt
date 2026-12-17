package app.miteve.data.store

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.downloadDataStore by preferencesDataStore(name = "miteve_downloads")

@Singleton
class DownloadPrefs @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val quotaKey = longPreferencesKey("download_quota_bytes")

    fun quotaBytesFlow(): Flow<Long> =
        context.downloadDataStore.data.map { it[quotaKey] ?: DEFAULT_QUOTA_BYTES }

    suspend fun setQuotaBytes(bytes: Long) {
        context.downloadDataStore.edit { it[quotaKey] = bytes.coerceAtLeast(MIN_QUOTA_BYTES) }
    }

    companion object {
        const val DEFAULT_QUOTA_BYTES = 2L * 1024 * 1024 * 1024
        const val MIN_QUOTA_BYTES = 256L * 1024 * 1024
        val PRESET_QUOTAS = listOf(
            1L * 1024 * 1024 * 1024,
            2L * 1024 * 1024 * 1024,
            5L * 1024 * 1024 * 1024,
            10L * 1024 * 1024 * 1024,
        )
    }
}
