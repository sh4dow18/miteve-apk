package app.miteve.core.result

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>

    data class Error(
        val message: String,
        val cause: Throwable? = null,
    ) : ApiResult<Nothing>

    data object Loading : ApiResult<Nothing>
}
