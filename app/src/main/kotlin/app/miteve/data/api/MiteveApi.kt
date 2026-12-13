package app.miteve.data.api

import app.miteve.data.api.dto.CommentDto
import app.miteve.data.api.dto.CommentRequestDto
import app.miteve.data.api.dto.ContainerDto
import app.miteve.data.api.dto.ContentDto
import app.miteve.data.api.dto.ContinueWatchingDto
import app.miteve.data.api.dto.ContinueWatchingRequestDto
import app.miteve.data.api.dto.EpisodeDto
import app.miteve.data.api.dto.EpisodeMetadataDto
import app.miteve.data.api.dto.GenreDto
import app.miteve.data.api.dto.HistoryDto
import app.miteve.data.api.dto.NextEpisodeDto
import app.miteve.data.api.dto.PageResponseDto
import app.miteve.data.api.dto.SeasonDto
import app.miteve.data.api.dto.BugReportRequestDto
import app.miteve.data.api.dto.SuggestRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MiteveApi {
    @GET("contents/recent")
    suspend fun recentContents(): List<ContentDto>

    @GET("contents/soon")
    suspend fun comingSoon(): List<ContentDto>

    @GET("contents/top-watched")
    suspend fun topWatched(): List<ContentDto>

    @GET("contents/{id}")
    suspend fun contentById(@Path("id") id: String): ContentDto

    @GET("contents/like/{title}")
    suspend fun likeByTitle(@Path("title") title: String): List<ContentDto>

    @GET("contents/search")
    suspend fun searchByTitle(
        @Query("title") title: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponseDto<ContentDto>

    @GET("contents")
    suspend fun allContents(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 9999,
    ): PageResponseDto<ContentDto>

    @GET("contents/genre/{genreId}")
    suspend fun byGenre(
        @Path("genreId") genreId: Long,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponseDto<ContentDto>

    @GET("contents/{id}/similar")
    suspend fun similar(
        @Path("id") id: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 15,
    ): PageResponseDto<ContentDto>

    @GET("containers/type/{typeId}")
    suspend fun containersByType(@Path("typeId") typeId: Long): List<ContainerDto>

    @GET("genres")
    suspend fun genres(): List<GenreDto>

    @GET("contents/{id}/seasons")
    suspend fun seasonsByContentId(@Path("id") id: String): List<SeasonDto>

    @GET("seasons/{id}/episodes")
    suspend fun episodesBySeason(@Path("id") id: String): List<EpisodeDto>

    @GET("contents/recommendations/{profileId}")
    suspend fun recommendations(@Path("profileId") profileId: Long): List<ContentDto>

    @GET("contents/watch-again/{profileId}")
    suspend fun watchAgain(@Path("profileId") profileId: Long): List<ContentDto>

    @GET("profiles/{profileId}/continue-watching")
    suspend fun continueWatchingByProfile(@Path("profileId") profileId: Long): List<ContinueWatchingDto>

    @GET("profiles/{profileId}/favorites")
    suspend fun favorites(@Path("profileId") profileId: Long): List<ContentDto>

    @POST("profiles/{profileId}/favorites/{contentId}")
    suspend fun addFavorite(
        @Path("profileId") profileId: Long,
        @Path("contentId") contentId: String,
    )

    @DELETE("profiles/{profileId}/favorites/{contentId}")
    suspend fun removeFavorite(
        @Path("profileId") profileId: Long,
        @Path("contentId") contentId: String,
    )

    @POST("continue-watching")
    suspend fun addContinueWatching(@Body body: ContinueWatchingRequestDto): okhttp3.ResponseBody

    @DELETE("continue-watching/{id}")
    suspend fun removeContinueWatching(@Path("id") id: Long)

    @PUT("continue-watching/{id}/time")
    suspend fun updateContinueWatchingTime(
        @Path("id") id: Long,
        @Body body: Map<String, Long>,
    )

    @GET("comments/content/{contentId}")
    suspend fun commentsByContent(@Path("contentId") contentId: String): List<CommentDto>

    @POST("comments")
    suspend fun postComment(@Body body: CommentRequestDto)

    @GET("episodes/metadata/{id}")
    suspend fun episodeMetadata(@Path("id") id: String): EpisodeMetadataDto

    @GET("episodes/next/{id}")
    suspend fun nextEpisode(@Path("id") id: String): NextEpisodeDto?

    @POST("bug-reports")
    suspend fun postBugReport(@Body body: BugReportRequestDto)

    @POST("suggested-content-reports")
    suspend fun postSuggest(@Body body: SuggestRequestDto)

    @GET("suggested-content-reports/exists/{tmdbId}/{contentType}")
    suspend fun suggestedExists(
        @Path("tmdbId") tmdbId: Long,
        @Path("contentType") contentType: Int,
    ): Boolean

    @GET("history/profile/{profileId}")
    suspend fun historyByProfile(@Path("profileId") profileId: Long): List<HistoryDto>
}
