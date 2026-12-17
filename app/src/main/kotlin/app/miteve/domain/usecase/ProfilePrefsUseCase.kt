package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.ProfilePrefs
import app.miteve.domain.repository.AuthRepository
import app.miteve.domain.session.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfilePrefsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
) {
    operator fun invoke(profileId: String): Flow<ProfilePrefs> =
        sessionRepository.profilePrefs(profileId)
}

/** Preferences from the server (web source of truth). */
class GetServerProfilePrefsUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(profileId: String): ApiResult<ProfilePrefs> =
        authRepository.serverProfilePrefs(profileId)
}

class SaveProfilePrefsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(profileId: String, prefs: ProfilePrefs) {
        sessionRepository.saveProfilePrefs(profileId, prefs)
        // Push to the server (web mirror); if it fails (offline) the local
        // cache remains and the player syncs it on open.
        try {
            authRepository.pushProfilePrefs(profileId, prefs)
        } catch (_: Exception) {
        }
    }
}
