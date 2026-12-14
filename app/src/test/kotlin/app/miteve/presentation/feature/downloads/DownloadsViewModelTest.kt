package app.miteve.presentation.feature.downloads

import app.cash.turbine.test
import app.miteve.domain.model.Download
import app.miteve.domain.usecase.GetDownloadDiskBytesUseCase
import app.miteve.domain.usecase.GetDownloadStorageUseCase
import app.miteve.domain.usecase.ObserveDownloadsUseCase
import app.miteve.domain.usecase.PauseDownloadUseCase
import app.miteve.domain.usecase.RemoveDownloadUseCase
import app.miteve.domain.usecase.ResumeDownloadUseCase
import app.miteve.domain.usecase.SetDownloadQuotaUseCase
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

    private fun buildVm(dl: FakeDownloadRepository = FakeDownloadRepository()) = DownloadsViewModel(
        ObserveDownloadsUseCase(dl),
        RemoveDownloadUseCase(dl),
        PauseDownloadUseCase(dl),
        ResumeDownloadUseCase(dl),
        GetDownloadStorageUseCase(dl),
        SetDownloadQuotaUseCase(dl),
        GetDownloadDiskBytesUseCase(dl),
    )

    @Test
    fun `observe vacio no rompe`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(0, state.items.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `storage se expone con cuota del repo`() = runTest(dispatcher) {
        val dl = FakeDownloadRepository().apply {
            usedBytes = 512L * 1024 * 1024
            quotaBytes = 2L * 1024 * 1024 * 1024
        }
        val vm = buildVm(dl)
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertEquals(512L * 1024 * 1024, state.storage?.usedBytes)
        assertEquals(2L * 1024 * 1024 * 1024, state.storage?.quotaBytes)
    }

    @Test
    fun `seleccionar cuota la persiste y cierra el dialogo`() = runTest(dispatcher) {
        val dl = FakeDownloadRepository()
        val vm = buildVm(dl)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(DownloadsIntent.QuotaOpen)
        assertEquals(true, vm.uiState.value.showQuotaDialog)
        vm.onIntent(DownloadsIntent.QuotaSelect(5L * 1024 * 1024 * 1024))
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(5L * 1024 * 1024 * 1024, dl.quotaBytes)
        assertEquals(false, vm.uiState.value.showQuotaDialog)
        assertEquals(5L * 1024 * 1024 * 1024, vm.uiState.value.storage?.quotaBytes)
    }

    @Test
    fun `tamanos solo se muestran si son positivos`() {
        assertEquals("0 B", formatBytes(0))
        assertEquals("512 B", formatBytes(512))
        assertEquals("1.5 KB", formatBytes(1536))
        assertEquals("850.0 MB", formatBytes(850L * 1024 * 1024))
        assertEquals("2.0 GB", formatBytes(2L * 1024 * 1024 * 1024))
    }

    @Test
    fun `items conservan sizeBytes del dominio`() = runTest(dispatcher) {
        val dl = FakeDownloadRepository().apply {
            items = listOf(Download(key = "k", contentId = "c1", title = "Dune", sizeBytes = 700L * 1024 * 1024, state = "DONE", progress = 100))
        }
        val vm = buildVm(dl)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(700L * 1024 * 1024, vm.uiState.value.items.first().sizeBytes)
    }
}
