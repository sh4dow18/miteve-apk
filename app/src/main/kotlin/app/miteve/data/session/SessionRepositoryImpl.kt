package app.miteve.data.session

import app.miteve.data.store.TokenStore
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SessionRepositoryImpl @Inject constructor(
    private val tokenStore: TokenStore,
) : SessionRepository {
    override val session: Flow<Session> = tokenStore.tokenFlow().map { token ->
        Session(isLoggedIn = !token.isNullOrBlank(), isAdmin = false)
    }
}
