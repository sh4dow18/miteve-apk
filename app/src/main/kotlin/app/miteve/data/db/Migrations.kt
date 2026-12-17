package app.miteve.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `cover` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `background` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `description` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `rating` REAL NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `age` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `year` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `type` TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `downloads` (" +
                "`download_key` TEXT NOT NULL, " +
                "`contentId` TEXT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`cover` TEXT NOT NULL, " +
                "`type` TEXT NOT NULL, " +
                "`seasonNumber` INTEGER NOT NULL, " +
                "`episodeNumber` INTEGER NOT NULL, " +
                "`episodeTitle` TEXT NOT NULL, " +
                "`localUri` TEXT NOT NULL, " +
                "`remoteUrl` TEXT NOT NULL, " +
                "`sizeBytes` INTEGER NOT NULL, " +
                "`state` TEXT NOT NULL, " +
                "`progress` INTEGER NOT NULL, " +
                "`downloadedAt` INTEGER NOT NULL, " +
                "PRIMARY KEY(`download_key`))",
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `tagline` TEXT")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `note` TEXT")
        db.execSQL("ALTER TABLE `continue_watching` ADD COLUMN `genresCsv` TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `downloads` ADD COLUMN `quality` TEXT NOT NULL DEFAULT 'SD'")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `downloads` ADD COLUMN `description` TEXT NOT NULL DEFAULT ''")
    }
}

val MITEVE_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
