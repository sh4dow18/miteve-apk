package app.miteve.data.api

import app.miteve.data.store.TokenStore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code != 401) {
            return null
        }
        runBlocking {
            try {
                tokenStore.clear()
            } catch (_: Exception) {
            }
        }
        return null
    }
}
