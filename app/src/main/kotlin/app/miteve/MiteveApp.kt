package app.miteve

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import app.miteve.core.analytics.CrashReporter
import app.miteve.data.store.TokenStore
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltAndroidApp
class MiteveApp : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var crashReporter: CrashReporter

    @Inject
    lateinit var tokenStore: TokenStore

    override fun onCreate() {
        super.onCreate()
        installCrashHook()
    }

    private fun installCrashHook() {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        val enabled = try {
            runBlocking { tokenStore.analyticsEnabledFlow().first() }
        } catch (_: Exception) {
            true
        }
        crashReporter.enabled = enabled
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                crashReporter.recordException(throwable)
            } catch (_: Exception) {
                Log.e("MiteveCrash", "Uncaught in ${thread.name}", throwable)
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }

    override fun getWorkManagerConfiguration(): Configuration =
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
