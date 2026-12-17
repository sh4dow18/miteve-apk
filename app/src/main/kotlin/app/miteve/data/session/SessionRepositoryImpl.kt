package app.miteve.data.session

import app.miteve.core.auth.JwtDecoder
import app.miteve.data.store.TokenStore
import app.miteve.domain.model.Profile
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SessionRepositoryImpl @Inject constructor(
    private val tokenStore: TokenStore,
) : SessionRepository {
    override val session: Flow<Session> = combine(
        tokenStore.tokenFlow(),
        tokenStore.profileIdFlow(),
        tokenStore.profileNameFlow(),
    ) { token, profileId, profileName ->
        val loggedIn = !token.isNullOrBlank() && (token?.let { !JwtDecoder.isExpired(it) } == true)
        Session(
            isLoggedIn = loggedIn,
            isAdmin = token?.let { JwtDecoder.isAdmin(it) } == true && loggedIn,
            profile = if (loggedIn && !profileId.isNullOrBlank()) {
                Profile(id = profileId, name = profileName.orEmpty())
            } else {
                null
            },
        )
    }

    override val userId: Flow<Long?> = tokenStore.tokenFlow().map { token ->
        token?.let { JwtDecoder.userId(it) }
    }

    override val analyticsEnabled: Flow<Boolean> = tokenStore.analyticsEnabledFlow()

    override fun profilePrefs(profileId: String): Flow<app.miteve.domain.model.ProfilePrefs> =
        tokenStore.profilePrefsFlow(profileId)

    override suspend fun saveProfilePrefs(profileId: String, prefs: app.miteve.domain.model.ProfilePrefs) {
        tokenStore.saveProfilePrefs(profileId, prefs)
    }

    override suspend fun setAnalyticsEnabled(enabled: Boolean) {
        tokenStore.setAnalyticsEnabled(enabled)
    }

    override suspend fun logout() {
        tokenStore.clear()
    }
}
