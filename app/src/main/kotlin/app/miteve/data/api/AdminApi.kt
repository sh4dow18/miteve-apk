package app.miteve.data.api

import app.miteve.data.api.dto.BugReportDto
import app.miteve.data.api.dto.ContainerDto
import app.miteve.data.api.dto.ContainerRequestDto
import app.miteve.data.api.dto.ContentDto
import app.miteve.data.api.dto.GenreDto
import app.miteve.data.api.dto.FullEpisodeDto
import app.miteve.data.api.dto.GenreRequestDto
import app.miteve.data.api.dto.PageResponseDto
import app.miteve.data.api.dto.PrivilegeDto
import app.miteve.data.api.dto.RoleDto
import app.miteve.data.api.dto.StatusUpdateDto
import app.miteve.data.api.dto.SuggestReportDto
import app.miteve.data.api.dto.UserResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminApi {
    @GET("contents")
    suspend fun contents(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageResponseDto<ContentDto>

    @GET("containers")
    suspend fun containers(): List<ContainerDto>

    @POST("containers")
    suspend fun insertContainer(@Body body: ContainerRequestDto): ContainerDto

    @PUT("containers/{id}")
    suspend fun updateContainer(
        @Path("id") id: Long,
        @Body body: ContainerRequestDto,
    ): ContainerDto

    @GET("genres")
    suspend fun genres(): List<GenreDto>

    @POST("genres")
    suspend fun insertGenre(@Body body: GenreRequestDto): GenreDto

    @PUT("genres/{id}")
    suspend fun updateGenre(
        @Path("id") id: Long,
        @Body body: GenreRequestDto,
    ): GenreDto

    @GET("bug-reports")
    suspend fun bugReports(): List<BugReportDto>

    @PATCH("bug-reports/{id}/status")
    suspend fun bugStatus(
        @Path("id") id: Long,
        @Body body: StatusUpdateDto,
    ): Response<Unit>

    @GET("suggested-content-reports")
    suspend fun suggested(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
    ): PageResponseDto<SuggestReportDto>

    @PATCH("suggested-content-reports/{id}/status")
    suspend fun suggestedStatus(
        @Path("id") id: Long,
        @Body body: StatusUpdateDto,
    ): Response<Unit>

    @GET("users")
    suspend fun users(): List<UserResponseDto>

    @PUT("episodes/{id}")
    suspend fun updateEpisode(
        @Path("id") id: String,
        @Body body: FullEpisodeDto,
    ): Response<Unit>

    @GET("roles")
    suspend fun roles(): List<RoleDto>

    @GET("privileges")
    suspend fun privileges(): List<PrivilegeDto>
}
