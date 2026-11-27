package app.miteve.data.datasource

import app.miteve.data.api.tmdb.TmdbApi
import app.miteve.data.mapper.toDomain
import app.miteve.domain.model.TmdbDetail
import app.miteve.domain.model.TmdbTitle
import app.vercel.miteve.twa.BuildConfig
import javax.inject.Inject

class TmdbRemoteDataSource @Inject constructor(
    private val api: TmdbApi,
) {
    private fun key(): String = BuildConfig.TMDB_API_KEY.also {
        require(it.isNotBlank()) { "Configura tmdb.api.key en local.properties" }
    }

    suspend fun discoverMovies(genreId: Int): List<TmdbTitle> =
        api.discoverMovies(key(), genreId).results.map { it.toDomain(movie = true) }

    suspend fun discoverTv(genreId: Int): List<TmdbTitle> =
        api.discoverTv(key(), genreId).results.map { it.toDomain(movie = false) }

    suspend fun searchMovies(query: String): List<TmdbTitle> =
        api.searchMovies(key(), query).results.map { it.toDomain(movie = true) }

    suspend fun searchTv(query: String): List<TmdbTitle> =
        api.searchTv(key(), query).results.map { it.toDomain(movie = false) }

    suspend fun movieDetail(id: Long): TmdbDetail =
        api.movieDetail(id, key()).toDomain(movie = true)

    suspend fun tvDetail(id: Long): TmdbDetail =
        api.tvDetail(id, key()).toDomain(movie = false)

    suspend fun similarMovies(id: Long): List<TmdbTitle> =
        api.similarMovies(id, key()).results.map { it.toDomain(movie = true) }

    suspend fun similarTv(id: Long): List<TmdbTitle> =
        api.similarTv(id, key()).results.map { it.toDomain(movie = false) }
}
