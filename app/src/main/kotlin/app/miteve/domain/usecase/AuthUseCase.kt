package app.miteve.domain.usecase

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Profile
import app.miteve.domain.repository.AuthRepository
import app.miteve.domain.session.SessionRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val auth: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): ApiResult<Unit> =
        auth.login(email.trim(), password)
}

class RegisterUseCase @Inject constructor(
    private val auth: AuthRepository,
) {
    suspend operator fun invoke(name: String, email: String, password: String): ApiResult<Unit> =
        auth.register(name.trim(), email.trim(), password)
}

class GetProfilesUseCase @Inject constructor(
    private val auth: AuthRepository,
) {
    suspend operator fun invoke(): ApiResult<List<Profile>> = auth.profiles()
}

class CreateProfileUseCase @Inject constructor(
    private val auth: AuthRepository,
) {
    suspend operator fun invoke(name: String): ApiResult<Profile> = auth.createProfile(name)
}

class SelectProfileUseCase @Inject constructor(
    private val auth: AuthRepository,
) {
    suspend operator fun invoke(profile: Profile) = auth.selectProfile(profile)
}

class UpdateProfileNameUseCase @Inject constructor(
    private val auth: AuthRepository,
) {
    suspend operator fun invoke(id: Long, name: String): ApiResult<Unit> = auth.updateProfile(id, name)
}

class LogoutUseCase @Inject constructor(
    private val session: SessionRepository,
    private val auth: AuthRepository,
) {
    suspend operator fun invoke() {
        auth.logout()
        session.logout()
    }
}
