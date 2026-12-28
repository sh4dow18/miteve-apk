package app.miteve.data.repository

import app.miteve.data.api.HealthApi
import app.miteve.domain.repository.HealthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import javax.inject.Inject

class HealthRepositoryImpl @Inject constructor(
    private val api: HealthApi,
) : HealthRepository {
    // A single slow/failed probe must not gate the app into maintenance:
    // the backend answered the QA cold starts only after several seconds.
    override suspend fun isHealthy(): Boolean {
        repeat(MAX_ATTEMPTS) { attempt ->
            try {
                if (api.health().isSuccessful) return true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // fall through to the next attempt
            }
            if (attempt < MAX_ATTEMPTS - 1) delay(RETRY_DELAY_MS)
        }
        return false
    }

    private companion object {
        const val MAX_ATTEMPTS = 3
        const val RETRY_DELAY_MS = 750L
    }
}
