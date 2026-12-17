package app.miteve.presentation.feature.suggest

import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.GetExistingTitlesUseCase
import app.miteve.domain.usecase.GetTmdbRowsUseCase
import app.miteve.domain.usecase.SearchTmdbUseCase
import app.miteve.domain.usecase.SubmitSuggestUseCase
import app.miteve.testing.FakeContentRepository
import app.miteve.testing.FakeTmdbRepository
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

private class FakeSessionSuggest : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class SuggestViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildVm() = SuggestViewModel(
        SubmitSuggestUseCase(FakeContentRepository()),
        FakeSessionSuggest(),
        GetTmdbRowsUseCase(FakeTmdbRepository()),
        SearchTmdbUseCase(FakeTmdbRepository()),
        GetExistingTitlesUseCase(FakeContentRepository()),
    )

    @Test
    fun `mensaje corto muestra error`() = runTest(dispatcher) {
        val vm = buildVm()
        vm.onIntent(SuggestIntent.Message("corto"))
        vm.onIntent(SuggestIntent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("Mínimo 10 caracteres", vm.uiState.value.error)
    }

    @Test
    fun `cambio de tipo funciona`() = runTest(dispatcher) {
        val vm = buildVm()
        vm.onIntent(SuggestIntent.Type(false))
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(false, vm.uiState.value.movie)
    }
}
