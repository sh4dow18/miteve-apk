package app.miteve.presentation.feature.series

import app.cash.turbine.test
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.GetSeriesContainersUseCase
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
class SeriesViewModelTest {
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
    fun `load expone contenedores`() = runTest(dispatcher) {
        val repo = FakeContentRepository()
        val vm = SeriesViewModel(GetSeriesContainersUseCase(repo), GetContentUseCase(repo))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.containers.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
