package app.miteve.presentation.feature.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.EnqueueEpisodeDownloadUseCase
import app.miteve.domain.usecase.EnqueueMovieDownloadUseCase
import app.miteve.domain.usecase.GetCommentsUseCase
import app.miteve.domain.usecase.GetDetailUseCase
import app.miteve.domain.usecase.GetFavoritesUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetSimilarUseCase
import app.miteve.domain.usecase.ObserveDownloadsUseCase
import app.miteve.domain.usecase.PauseDownloadUseCase
import app.miteve.domain.usecase.PostCommentUseCase
import app.miteve.domain.usecase.RemoveDownloadUseCase
import app.miteve.domain.usecase.ResumeDownloadUseCase
import app.miteve.domain.usecase.ToggleFavoriteUseCase
import app.miteve.testing.FakeContentRepository
import app.miteve.testing.FakeDownloadRepository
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

private class FakeSession : SessionRepository {
    override val session: Flow<Session> = flowOf(Session())
    override val userId: Flow<Long?> = flowOf(null)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

private fun buildVm(repo: FakeContentRepository = FakeContentRepository(), dl: FakeDownloadRepository = FakeDownloadRepository()) = DetailViewModel(
    GetDetailUseCase(repo),
    GetSeasonsUseCase(repo),
    GetSimilarUseCase(repo),
    GetFavoritesUseCase(repo),
    ToggleFavoriteUseCase(repo),
    GetCommentsUseCase(repo),
    PostCommentUseCase(repo),
    FakeSession(),
    ObserveDownloadsUseCase(dl),
    EnqueueMovieDownloadUseCase(dl),
    EnqueueEpisodeDownloadUseCase(dl),
    PauseDownloadUseCase(dl),
    ResumeDownloadUseCase(dl),
    RemoveDownloadUseCase(dl),
    SavedStateHandle(mapOf("contentId" to "c1")),
)

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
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
    fun `load expone detalle`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals("c1", state.content?.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `cuota llena muestra mensaje en vez de encolar`() = runTest(dispatcher) {
        val dl = FakeDownloadRepository().apply {
            quotaBytes = 1024
            usedBytes = 2048
        }
        val vm = buildVm(dl = dl)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(DetailIntent.DownloadMovie)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, dl.enqueueCalls)
        assertEquals("Cuota de descargas llena.", vm.uiState.value.message)
    }

    @Test
    fun `cuota disponible encola sin mensaje`() = runTest(dispatcher) {
        val dl = FakeDownloadRepository().apply {
            quotaBytes = 2L * 1024 * 1024 * 1024
            usedBytes = 0
        }
        val vm = buildVm(dl = dl)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(DetailIntent.DownloadMovie)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, dl.enqueueCalls)
        assertEquals(null, vm.uiState.value.message)
    }
}
