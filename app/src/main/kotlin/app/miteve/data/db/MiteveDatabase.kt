package app.miteve.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ContentEntity::class, DownloadEntity::class], version = 5, exportSchema = false)
abstract class MiteveDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao

    abstract fun downloadDao(): DownloadDao
}
