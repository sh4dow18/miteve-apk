package app.miteve.core.error

import java.io.IOException
import javax.inject.Inject

class ErrorHandler @Inject constructor() {
    fun userMessage(throwable: Throwable?): String = when (throwable) {
        is IOException -> "Sin conexión. Revisa tu red e inténtalo de nuevo."
        else -> "Algo salió mal. Inténtalo de nuevo."
    }
}
