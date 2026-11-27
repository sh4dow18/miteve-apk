package app.miteve.presentation.feature.movies

import app.cash.turbine.test
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.GetMoviesContainersUseCase
import app.miteve.testing.FakeContentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoviesViewModelTest {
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
    fun `load expone contenedores y hero`() = runTest(dispatcher) {
        val repo = FakeContentRepository()
        val vm = MoviesViewModel(GetMoviesContainersUseCase(repo), GetContentUseCase(repo))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertFalse(state.isLoading)
            assertEquals(1, state.containers.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `error expone mensaje`() = runTest(dispatcher) {
        val repo = FakeContentRepository(fail = true)
        val vm = MoviesViewModel(GetMoviesContainersUseCase(repo), GetContentUseCase(repo))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals("error", state.message)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
