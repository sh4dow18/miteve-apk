package app.miteve.data.repository

import app.miteve.core.auth.JwtDecoder
import app.miteve.core.error.ErrorHandler
import app.miteve.core.result.ApiResult
import app.miteve.data.api.AuthApi
import app.miteve.data.api.NoAuth
import app.miteve.data.api.dto.CreateProfileRequest
import app.miteve.data.api.dto.ProfileDto
import app.miteve.data.api.dto.RegisterRequest
import app.miteve.data.store.TokenStore
import app.miteve.domain.model.Profile
import app.miteve.domain.model.ProfilePrefs
import app.miteve.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenStore: TokenStore,
    private val errorHandler: ErrorHandler,
) : AuthRepository {
    override suspend fun login(email: String, password: String): ApiResult<Unit> = try {
        val response = api.login(mapOf("email" to email, "password" to password))
        if (!response.isSuccessful) {
            ApiResult.Error("Credenciales incorrectas")
        } else {
            val header = response.headers()["Authorization"] ?: response.headers()["authorization"]
            val token = header?.removePrefix("Bearer ")?.trim().orEmpty()
            if (token.isBlank()) {
                ApiResult.Error("Token vacío")
            } else {
                tokenStore.saveToken(token)
                val userId = JwtDecoder.userId(token)
                if (userId != null) {
                    try {
                        val main = api.mainProfile(userId)
                        // Do not persist a blank id: it would leave the session without a profile.
                        if (main.stringId.isNotBlank()) {
                            tokenStore.saveProfile(main.stringId, main.name)
                        }
                    } catch (_: Exception) {
                    }
                }
                ApiResult.Success(Unit)
            }
        }
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }

    override suspend fun register(name: String, email: String, password: String): ApiResult<Unit> = try {
        api.register(RegisterRequest(roleId = 2, name = name, email = email, password = password))
        ApiResult.Success(Unit)
    } catch (throwable: Throwable) {
        val message = if (throwable is HttpException && throwable.code() == 409) {
            "Este correo ya está registrado"
        } else {
            errorHandler.userMessage(throwable)
        }
        ApiResult.Error(message, throwable)
    }

    override suspend fun profiles(): ApiResult<List<Profile>> = try {
        val token = currentToken() ?: return ApiResult.Error("Sin sesión")
        val userId = JwtDecoder.userId(token) ?: return ApiResult.Error("Token inválido")
        val user = api.userById(userId)
        ApiResult.Success(user.profilesList.map { it.toDomain() })
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }

    override suspend fun createProfile(name: String): ApiResult<Profile> = try {
        val token = currentToken() ?: return ApiResult.Error("Sin sesión")
        val userId = JwtDecoder.userId(token) ?: return ApiResult.Error("Token inválido")
        val created = api.createProfile(userId, CreateProfileRequest(name.trim()))
        ApiResult.Success(created.toDomain())
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }

    override suspend fun selectProfile(profile: Profile) {
        // Ignore blank id instead of persisting it (it would break the session).
        if (profile.id.isBlank()) {
            return
        }
        tokenStore.saveProfile(profile.id, profile.name)
    }

    override suspend fun updateProfile(id: Long, name: String): ApiResult<Unit> = try {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            ApiResult.Error("El nombre no puede estar vacío")
        } else {
            val response = api.updateProfile(id, mapOf("name" to trimmed))
            if (!response.isSuccessful) {
                ApiResult.Error("No se pudo actualizar el perfil")
            } else {
                // Refresh the stored name if it is the active profile.
                try {
                    val currentId = tokenStore.profileIdFlow().first()
                    if (currentId == id.toString()) {
                        tokenStore.saveProfile(id.toString(), trimmed)
                    }
                } catch (_: Exception) {
                }
                ApiResult.Success(Unit)
            }
        }
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }

    override suspend fun logout() {
        tokenStore.clear()
    }

    override suspend fun serverProfilePrefs(profileId: String): ApiResult<ProfilePrefs> = try {
        val id = profileId.toLongOrNull() ?: return ApiResult.Error("Perfil inválido")
        val dto = api.profileById(id)
        ApiResult.Success(
            ProfilePrefs(
                autoSkip = dto.autoSkip ?: false,
                lowQualitySd = dto.lowQuality ?: false,
                subtitlesOff = dto.disableSubtitles ?: false,
                adultProfile = dto.adultProfile ?: false,
                personalizedRecs = dto.allowPersonalizedRecommendations ?: true,
            ),
        )
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }

    override suspend fun pushProfilePrefs(profileId: String, prefs: ProfilePrefs): ApiResult<Unit> = try {
        val id = profileId.toLongOrNull() ?: return ApiResult.Error("Perfil inválido")
        val response = api.updateProfilePrefs(
            id,
            mapOf(
                "autoSkip" to prefs.autoSkip,
                "lowQuality" to prefs.lowQualitySd,
                "disableSubtitles" to prefs.subtitlesOff,
                "adultProfile" to prefs.adultProfile,
                "allowPersonalizedRecommendations" to prefs.personalizedRecs,
            ),
        )
        if (!response.isSuccessful) {
            ApiResult.Error("No se pudieron guardar las preferencias")
        } else {
            ApiResult.Success(Unit)
        }
    } catch (throwable: Throwable) {
        ApiResult.Error(errorHandler.userMessage(throwable), throwable)
    }

    private suspend fun currentToken(): String? = tokenStore.tokenFlow().first()

    private fun ProfileDto.toDomain(): Profile = Profile(id = stringId, name = name, avatar = avatar)
}
