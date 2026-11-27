package app.miteve.presentation.feature.downloads

import app.cash.turbine.test
import app.miteve.domain.usecase.ObserveDownloadsUseCase
import app.miteve.domain.usecase.PauseDownloadUseCase
import app.miteve.domain.usecase.RemoveDownloadUseCase
import app.miteve.domain.usecase.ResumeDownloadUseCase
import app.miteve.testing.FakeDownloadRepository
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
class DownloadsViewModelTest {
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
    fun `observe vacio no rompe`() = runTest(dispatcher) {
        val dl = FakeDownloadRepository()
        val vm = DownloadsViewModel(
            ObserveDownloadsUseCase(dl),
            RemoveDownloadUseCase(dl),
            PauseDownloadUseCase(dl),
            ResumeDownloadUseCase(dl),
        )
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(0, state.items.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
