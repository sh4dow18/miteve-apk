package app.miteve.domain.usecase

import app.miteve.domain.model.ProfilePrefs
import app.miteve.domain.session.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProfilePrefsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
) {
    operator fun invoke(profileId: String): Flow<ProfilePrefs> =
        sessionRepository.profilePrefs(profileId)
}

class SaveProfilePrefsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(profileId: String, prefs: ProfilePrefs) {
        sessionRepository.saveProfilePrefs(profileId, prefs)
    }
}
