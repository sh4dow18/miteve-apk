package app.miteve.data.db

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey @ColumnInfo(name = "download_key") val key: String,
    val contentId: String,
    val title: String,
    val cover: String = "",
    val type: String = "movie",
    val seasonNumber: Int = 0,
    val episodeNumber: Int = 0,
    val episodeTitle: String = "",
    val quality: String = "SD",
    val description: String = "",
    val localUri: String = "",
    val remoteUrl: String = "",
    val sizeBytes: Long = 0,
    val state: String = "QUEUED",
    val progress: Int = 0,
    val downloadedAt: Long = 0,
)

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY downloadedAt DESC")
    fun observeAll(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE download_key = :dlKey LIMIT 1")
    suspend fun byKey(dlKey: String): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: DownloadEntity)

    @Query("UPDATE downloads SET progress = :progress, state = :state WHERE download_key = :dlKey")
    suspend fun updateProgress(dlKey: String, progress: Int, state: String)

    @Query("UPDATE downloads SET localUri = :uri, sizeBytes = :size, state = 'DONE', progress = 100 WHERE download_key = :dlKey")
    suspend fun markDone(dlKey: String, uri: String, size: Long)

    @Query("UPDATE downloads SET state = 'FAILED' WHERE download_key = :dlKey")
    suspend fun markFailed(dlKey: String)

    @Query("SELECT COALESCE(SUM(sizeBytes), 0) FROM downloads WHERE state = 'DONE'")
    suspend fun downloadedBytes(): Long

    @Query("SELECT * FROM downloads WHERE state = 'DONE'")
    suspend fun doneDownloads(): List<DownloadEntity>

    @Query("DELETE FROM downloads WHERE download_key = :dlKey")
    suspend fun deleteByKey(dlKey: String)
}

fun buildDownloadKey(contentId: String, season: Int? = null, episode: Int? = null): String =
    if (season != null && episode != null) {
        "$contentId-s$season-e$episode"
    } else {
        contentId
    }
