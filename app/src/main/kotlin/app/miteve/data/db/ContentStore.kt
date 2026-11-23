package app.miteve.data.db

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

@Entity(tableName = "continue_watching")
data class ContentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artworkUrl: String,
    val playbackUrl: String,
    val progress: Float,
)

@Dao
interface ContentDao {
    @Query("SELECT * FROM continue_watching ORDER BY progress DESC")
    suspend fun cachedContinueWatching(): List<ContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAll(items: List<ContentEntity>)

    @Query("SELECT * FROM continue_watching WHERE id = :id LIMIT 1")
    suspend fun cachedById(id: String): ContentEntity?
}
