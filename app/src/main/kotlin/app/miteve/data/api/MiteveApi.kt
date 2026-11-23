package app.miteve.data.api

import app.miteve.data.api.dto.ContentDto
import retrofit2.http.GET
import retrofit2.http.Path

interface MiteveApi {
    @GET("content/continue-watching")
    suspend fun continueWatching(): List<ContentDto>

    @GET("content/{id}")
    suspend fun contentById(@Path("id") id: String): ContentDto
}
