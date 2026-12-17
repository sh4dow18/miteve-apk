package app.miteve.data.api.tmdb

import app.miteve.data.api.dto.TmdbDetailDto
import app.miteve.data.api.dto.TmdbGenresDto
import app.miteve.data.api.dto.TmdbPagedDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("sort_by") sortBy: String = "vote_average.desc",
        @Query("vote_count.gte") voteCount: Int = 200,
        @Query("language") language: String = "es-MX",
        @Query("page") page: Int = 1,
    ): TmdbPagedDto

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("sort_by") sortBy: String = "vote_average.desc",
        @Query("vote_count.gte") voteCount: Int = 200,
        @Query("language") language: String = "es-MX",
        @Query("page") page: Int = 1,
    ): TmdbPagedDto

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("language") language: String = "es-MX",
        @Query("page") page: Int = 1,
    ): TmdbPagedDto

    @GET("search/tv")
    suspend fun searchTv(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("language") language: String = "es-MX",
        @Query("page") page: Int = 1,
    ): TmdbPagedDto

    @GET("movie/{id}")
    suspend fun movieDetail(
        @Path("id") id: Long,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "es-MX",
        @Query("append_to_response") appendToResponse: String = "videos",
    ): TmdbDetailDto

    @GET("tv/{id}")
    suspend fun tvDetail(
        @Path("id") id: Long,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "es-MX",
        @Query("append_to_response") appendToResponse: String = "videos",
    ): TmdbDetailDto

    @GET("movie/{id}/similar")
    suspend fun similarMovies(
        @Path("id") id: Long,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "es-MX",
        @Query("page") page: Int = 1,
    ): TmdbPagedDto

    @GET("tv/{id}/similar")
    suspend fun similarTv(
        @Path("id") id: Long,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "es-MX",
        @Query("page") page: Int = 1,
    ): TmdbPagedDto
}
