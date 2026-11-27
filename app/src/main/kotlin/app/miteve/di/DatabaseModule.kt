package app.miteve.di

import android.content.Context
import androidx.room.Room
import app.miteve.data.db.ContentDao
import app.miteve.data.db.DownloadDao
import app.miteve.data.db.MITEVE_MIGRATIONS
import app.miteve.data.db.MiteveDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MiteveDatabase =
        Room.databaseBuilder(context, MiteveDatabase::class.java, "miteve.db")
            .addMigrations(*MITEVE_MIGRATIONS)
            .build()

    @Provides
    fun provideContentDao(database: MiteveDatabase): ContentDao = database.contentDao()

    @Provides
    fun provideDownloadDao(database: MiteveDatabase): DownloadDao = database.downloadDao()
}
