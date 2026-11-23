package app.miteve.core.error

import java.io.IOException
import javax.inject.Inject

class ErrorHandler @Inject constructor() {
    fun userMessage(throwable: Throwable?): String = when (throwable) {
        is IOException -> "No connection. Check your network and retry."
        else -> throwable?.message?.takeIf { it.isNotBlank() } ?: "Something went wrong."
    }
}
