package app.miteve.presentation.feature.genre

import androidx.lifecycle.SavedStateHandle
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

    private fun buildVm(preselected: Long? = null) = GenreViewModel(
        GetGenresUseCase(FakeContentRepository()),
        GetContentsByGenreUseCase(FakeContentRepository()),
        SavedStateHandle(mapOf("genreId" to preselected?.toString())),
    )

    @Test
    fun `select carga contenidos`() = runTest(dispatcher) {
        val vm = buildVm()
        vm.onIntent(GenreIntent.Select(1))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.items.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `preseleccion por deep link carga el genero`() = runTest(dispatcher) {
        val vm = buildVm(preselected = 1)
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(1L, state.selectedGenreId)
            assertEquals(1, state.items.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
