package app.miteve.data.api

import app.miteve.data.api.dto.GitHubReleaseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Headers

interface GitHubApi {
    @Headers("Accept: application/vnd.github+json")
    @GET("releases/latest")
    suspend fun latestRelease(): Response<GitHubReleaseDto>
}
