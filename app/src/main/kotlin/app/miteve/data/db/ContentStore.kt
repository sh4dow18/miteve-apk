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
    val cover: String = "",
    val background: String = "",
    val description: String = "",
    val tagline: String? = null,
    val note: String? = null,
    val genresCsv: String = "",
    val rating: Float = 0f,
    val age: Int = 0,
    val year: Int = 0,
    val type: String = "",
    val artworkUrl: String = "",
    val playbackUrl: String = "",
    val progress: Float = 0f,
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
