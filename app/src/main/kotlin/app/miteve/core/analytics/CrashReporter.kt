package app.miteve.core.analytics

import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

interface CrashReporter {
    var enabled: Boolean

    fun log(message: String)

    fun recordException(throwable: Throwable)
}

@Singleton
class LogcatCrashReporter @Inject constructor() : CrashReporter {
    private val flag = AtomicBoolean(true)

    override var enabled: Boolean
        get() = flag.get()
        set(value) {
            flag.set(value)
        }

    override fun log(message: String) {
        if (enabled) {
            Log.d(TAG, message)
        }
    }

    override fun recordException(throwable: Throwable) {
        if (enabled) {
            Log.e(TAG, "non-fatal", throwable)
        }
    }

    private companion object {
        const val TAG = "MiteveCrash"
    }
}
