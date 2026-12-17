package app.miteve.di

import app.miteve.core.analytics.CrashReporter
import app.miteve.core.analytics.LogcatCrashReporter
import app.miteve.data.download.AndroidUpdateInstaller
import app.miteve.data.repository.AdminRepositoryImpl
import app.miteve.data.repository.AuthRepositoryImpl
import app.miteve.data.repository.ContentRepositoryImpl
import app.miteve.data.repository.DownloadRepositoryImpl
import app.miteve.data.repository.HealthRepositoryImpl
import app.miteve.data.repository.TmdbRepositoryImpl
import app.miteve.data.repository.UpdateRepositoryImpl
import app.miteve.data.session.SessionRepositoryImpl
import app.miteve.domain.repository.AdminRepository
import app.miteve.domain.repository.AuthRepository
import app.miteve.domain.repository.ContentRepository
import app.miteve.domain.repository.DownloadRepository
import app.miteve.domain.repository.HealthRepository
import app.miteve.domain.repository.TmdbRepository
import app.miteve.domain.repository.UpdateInstaller
import app.miteve.domain.repository.UpdateRepository
import app.miteve.domain.session.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindContentRepository(impl: ContentRepositoryImpl): ContentRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindDownloadRepository(impl: DownloadRepositoryImpl): DownloadRepository

    @Binds
    @Singleton
    abstract fun bindTmdbRepository(impl: TmdbRepositoryImpl): TmdbRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository

    @Binds
    @Singleton
    abstract fun bindHealthRepository(impl: HealthRepositoryImpl): HealthRepository

    @Binds
    @Singleton
    abstract fun bindCrashReporter(impl: LogcatCrashReporter): CrashReporter

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository

    @Binds
    @Singleton
    abstract fun bindUpdateRepository(impl: UpdateRepositoryImpl): UpdateRepository

    @Binds
    @Singleton
    abstract fun bindUpdateInstaller(impl: AndroidUpdateInstaller): UpdateInstaller
}
