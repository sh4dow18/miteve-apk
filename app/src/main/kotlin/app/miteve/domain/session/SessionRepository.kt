package app.miteve.domain.session

import app.miteve.domain.model.Profile
import app.miteve.domain.model.ProfilePrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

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

    /** Per-profile preferences (DataStore). Default no-op to avoid breaking fakes. */
    fun profilePrefs(profileId: String): Flow<ProfilePrefs> = flowOf(ProfilePrefs())

    /** Persists [ProfilePrefs]. Default no-op to avoid breaking fakes. */
    suspend fun saveProfilePrefs(profileId: String, prefs: ProfilePrefs) = Unit

    suspend fun logout()
}
