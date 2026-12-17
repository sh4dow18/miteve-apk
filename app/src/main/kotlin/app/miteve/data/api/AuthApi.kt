package app.miteve.data.api

import app.miteve.data.api.dto.CreateProfileRequest
import app.miteve.data.api.dto.ProfileDto
import app.miteve.data.api.dto.RegisterRequest
import app.miteve.data.api.dto.UserResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AuthApi {
    @NoAuth
    @POST("login")
    suspend fun login(@Body body: Map<String, String>): Response<Unit>

    @NoAuth
    @POST("users")
    suspend fun register(@Body body: RegisterRequest): UserResponseDto

    @GET("users/{id}")
    suspend fun userById(@Path("id") id: Long): UserResponseDto

    @GET("profiles/user/{userId}/main")
    suspend fun mainProfile(@Path("userId") userId: Long): ProfileDto

    @GET("profiles/{id}")
    suspend fun profileById(@Path("id") id: Long): ProfileDto

    @POST("profiles/user/{userId}")
    suspend fun createProfile(
        @Path("userId") userId: Long,
        @Body body: CreateProfileRequest,
    ): ProfileDto

    @PUT("profiles/{id}")
    suspend fun updateProfile(
        @Path("id") id: Long,
        @Body body: Map<String, String>,
    ): Response<Unit>

    @PUT("profiles/{id}")
    suspend fun updateProfilePrefs(
        @Path("id") id: Long,
        @Body body: Map<String, Boolean>,
    ): Response<Unit>
}
