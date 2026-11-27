package app.miteve.domain.session

import kotlinx.coroutines.flow.Flow
import app.miteve.domain.model.Profile

data class Session(
    val isLoggedIn: Boolean = false,
    val isAdmin: Boolean = false,
    val profile: Profile? = null,
)

interface SessionRepository {
    val session: Flow<Session>

    val userId: Flow<Long?>

    val analyticsEnabled: Flow<Boolean>

    suspend fun setAnalyticsEnabled(enabled: Boolean)

    suspend fun logout()
}
