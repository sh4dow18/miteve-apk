package app.miteve.domain.repository

import app.miteve.core.result.ApiResult
import app.miteve.domain.model.Profile

interface AuthRepository {
    suspend fun login(email: String, password: String): ApiResult<Unit>

    suspend fun register(name: String, email: String, password: String): ApiResult<Unit>

    suspend fun profiles(): ApiResult<List<Profile>>

    suspend fun createProfile(name: String): ApiResult<Profile>

    suspend fun updateProfile(id: Long, name: String): ApiResult<Unit>

    suspend fun selectProfile(profile: Profile)

    suspend fun logout()
}
