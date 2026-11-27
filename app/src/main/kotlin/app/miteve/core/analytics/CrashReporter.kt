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
            forwardCollectionEnabled(value)
        }

    override fun log(message: String) {
        if (enabled) {
            Log.d(TAG, message)
            forward("log", arrayOf(String::class.java), arrayOf(message))
        }
    }

    override fun recordException(throwable: Throwable) {
        if (enabled) {
            Log.e(TAG, "non-fatal", throwable)
            forward(
                "recordException",
                arrayOf(Throwable::class.java),
                arrayOf(throwable),
            )
        }
    }

    private fun firebaseInstance(): Any? = try {
        Class.forName("com.google.firebase.crashlytics.FirebaseCrashlytics")
            .getMethod("getInstance")
            .invoke(null)
    } catch (_: Exception) {
        null
    }

    private fun forward(method: String, params: Array<Class<*>>, args: Array<Any>) {
        try {
            val instance = firebaseInstance() ?: return
            instance.javaClass.getMethod(method, *params).invoke(instance, *args)
        } catch (_: Exception) {
            // Firebase ausente: se queda en Logcat.
        }
    }

    private fun forwardCollectionEnabled(value: Boolean) {
        try {
            val instance = firebaseInstance() ?: return
            instance.javaClass
                .getMethod("setCrashlyticsCollectionEnabled", java.lang.Boolean.TYPE)
                .invoke(instance, value)
        } catch (_: Exception) {
            // Firebase ausente: nada que hacer.
        }
    }

    private companion object {
        const val TAG = "MiteveCrash"
    }
}
