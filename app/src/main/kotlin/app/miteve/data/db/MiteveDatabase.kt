package app.miteve.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ContentEntity::class], version = 1, exportSchema = false)
abstract class MiteveDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
}
