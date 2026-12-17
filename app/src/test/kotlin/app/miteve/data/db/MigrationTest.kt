package app.miteve.data.db

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MigrationTest {
    private val testDb = "migration-test-db"
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.getDatabasePath(testDb).delete()
    }

    @After
    fun tearDown() {
        context.getDatabasePath(testDb).delete()
    }

    private fun createV1WithRow() {
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration
            .builder(context)
            .name(testDb)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `continue_watching` (" +
                            "`id` TEXT NOT NULL, `title` TEXT NOT NULL, " +
                            "`artworkUrl` TEXT NOT NULL, `playbackUrl` TEXT NOT NULL, " +
                            "`progress` REAL NOT NULL, PRIMARY KEY(`id`))",
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.writableDatabase
        db.execSQL("INSERT INTO continue_watching VALUES('c1','Dune','a','p',0.5)")
        db.close()
    }

    private fun migratedColumns(): List<String> {
        var columns: List<String> = emptyList()
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration
            .builder(context)
            .name(testDb)
            .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                override fun onCreate(db: SupportSQLiteDatabase) = Unit
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.readableDatabase
        val cursor = db.query("PRAGMA table_info(`continue_watching`)")
        val names = mutableListOf<String>()
        while (cursor.moveToNext()) {
            names.add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
        }
        cursor.close()
        db.close()
        columns = names
        return columns
    }

    @Test
    fun migrate1To6_preservesDataAndAddsColumns() {
        createV1WithRow()

        val migrated = Room.databaseBuilder(context, MiteveDatabase::class.java, testDb)
            .addMigrations(*MITEVE_MIGRATIONS)
            .build()
        // open triggers 1 -> 6 (Room also validates final schema here)
        val row = kotlinx.coroutines.runBlocking { migrated.contentDao().cachedById("c1") }
        assertEquals("Dune", row?.title)
        assertEquals(0.5f, row?.progress)
        assertEquals("", row?.genresCsv)
        migrated.close()

        val columns = migratedColumns()
        assertTrue(columns.containsAll(listOf("tagline", "note", "genresCsv", "cover", "type")))
        assertTrue(downloadColumns().containsAll(listOf("quality", "description")))
    }

    private fun downloadColumns(): List<String> {
        val config = androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration
            .builder(context)
            .name(testDb)
            .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                override fun onCreate(db: SupportSQLiteDatabase) = Unit
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        val helper = FrameworkSQLiteOpenHelperFactory().create(config)
        val db = helper.readableDatabase
        val cursor = db.query("PRAGMA table_info(`downloads`)")
        val names = mutableListOf<String>()
        while (cursor.moveToNext()) {
            names.add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
        }
        cursor.close()
        db.close()
        return names
    }
}
