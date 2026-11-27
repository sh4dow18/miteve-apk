package app.miteve.presentation.feature.bugreport

import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.SubmitBugUseCase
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
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private class FakeSessionBug : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class BugViewModelTest {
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
    fun `mensaje corto muestra error`() = runTest(dispatcher) {
        val vm = BugViewModel(SubmitBugUseCase(FakeContentRepository()), FakeSessionBug())
        vm.onIntent(BugIntent.Message("corto"))
        vm.onIntent(BugIntent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("Mínimo 10 caracteres", vm.uiState.value.error)
    }

    @Test
    fun `mensaje valido se envia`() = runTest(dispatcher) {
        val vm = BugViewModel(SubmitBugUseCase(FakeContentRepository()), FakeSessionBug())
        vm.onIntent(BugIntent.Message("Este es un reporte de prueba válido"))
        vm.onIntent(BugIntent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, vm.uiState.value.sent)
    }
}
