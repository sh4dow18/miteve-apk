package app.miteve.data.api

import retrofit2.Response
import retrofit2.http.HEAD

interface HealthApi {
    @HEAD("utils/health")
    suspend fun health(): Response<Unit>
}
