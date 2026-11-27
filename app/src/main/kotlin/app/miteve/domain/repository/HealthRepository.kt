package app.miteve.domain.repository

interface HealthRepository {
    suspend fun isHealthy(): Boolean
}
