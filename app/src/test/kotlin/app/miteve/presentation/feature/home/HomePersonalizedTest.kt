package app.miteve.presentation.feature.home

import app.cash.turbine.test
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.model.Profile
import app.miteve.testing.FakeContentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeSessionLogged : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true, profile = Profile(id = "1", name = "Casa")))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomePersonalizedTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `con perfil carga personalizado sin romper`() = runTest(dispatcher) {
        val vm = HomeViewModel(FakeContentRepository(), FakeSessionLogged())
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertTrue(!state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
