package app.miteve.data.repository

import app.miteve.data.api.HealthApi
import app.miteve.domain.repository.HealthRepository
import javax.inject.Inject

class HealthRepositoryImpl @Inject constructor(
    private val api: HealthApi,
) : HealthRepository {
    override suspend fun isHealthy(): Boolean = try {
        api.health().isSuccessful
    } catch (_: Exception) {
        false
    }
}
