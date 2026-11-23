package app.miteve.domain.session

import kotlinx.coroutines.flow.Flow

data class Session(
    val isLoggedIn: Boolean = false,
    val isAdmin: Boolean = false,
)

interface SessionRepository {
    val session: Flow<Session>
}
