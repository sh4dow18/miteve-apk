package app.miteve.domain.repository

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Profile
import app.miteve.domain.model.ProfilePrefs

interface AuthRepository {
    suspend fun login(email: String, password: String): ApiResult<Unit>

    suspend fun register(name: String, email: String, password: String): ApiResult<Unit>

    suspend fun profiles(): ApiResult<List<Profile>>

    suspend fun createProfile(name: String): ApiResult<Profile>

    suspend fun updateProfile(id: Long, name: String): ApiResult<Unit>

    /** Preferencias del perfil desde el servidor (fuente de la verdad web). */
    suspend fun serverProfilePrefs(profileId: String): ApiResult<ProfilePrefs>

    /** Empuja preferencias al servidor (PUT profiles/{id}, espejo web). */
    suspend fun pushProfilePrefs(profileId: String, prefs: ProfilePrefs): ApiResult<Unit>

    suspend fun selectProfile(profile: Profile)

    suspend fun logout()
}
