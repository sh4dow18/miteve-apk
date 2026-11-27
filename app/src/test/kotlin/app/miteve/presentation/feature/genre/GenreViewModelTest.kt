package app.miteve.presentation.feature.genre

import app.cash.turbine.test
import app.miteve.domain.usecase.GetContentsByGenreUseCase
import app.miteve.domain.usecase.GetGenresUseCase
import app.miteve.testing.FakeContentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GenreViewModelTest {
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
    fun `select carga contenidos`() = runTest(dispatcher) {
        val repo = FakeContentRepository()
        val vm = GenreViewModel(GetGenresUseCase(repo), GetContentsByGenreUseCase(repo))
        vm.onIntent(GenreIntent.Select(1))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.items.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
