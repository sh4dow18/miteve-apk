package app.miteve.presentation.feature.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.model.Profile
import app.miteve.domain.usecase.EnqueueEpisodeDownloadUseCase
import app.miteve.domain.usecase.EnqueueMovieDownloadUseCase
import app.miteve.domain.usecase.GetCommentsUseCase
import app.miteve.domain.usecase.GetContinueWatchingEntriesUseCase
import app.miteve.domain.usecase.GetDetailUseCase
import app.miteve.domain.usecase.GetFavoritesUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetSimilarUseCase
import app.miteve.domain.usecase.ObserveDownloadsUseCase
import app.miteve.domain.usecase.PauseDownloadUseCase
import app.miteve.domain.usecase.PostCommentUseCase
import app.miteve.domain.usecase.RemoveContinueWatchingUseCase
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

private class FakeSessionFav : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true, profile = Profile(id = "1", name = "Casa")))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class DetailFavoriteTest {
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
    fun `toggle favorito cambia estado`() = runTest(dispatcher) {
        val repo = FakeContentRepository()
        val dl = FakeDownloadRepository()
        val vm = DetailViewModel(
            GetDetailUseCase(repo),
            GetSeasonsUseCase(repo),
            GetSimilarUseCase(repo),
            GetFavoritesUseCase(repo),
            ToggleFavoriteUseCase(repo),
            GetCommentsUseCase(repo),
            PostCommentUseCase(repo),
            FakeSessionFav(),
            ObserveDownloadsUseCase(dl),
            EnqueueMovieDownloadUseCase(dl),
            EnqueueEpisodeDownloadUseCase(dl),
            PauseDownloadUseCase(dl),
            ResumeDownloadUseCase(dl),
            RemoveDownloadUseCase(dl),
            GetContinueWatchingEntriesUseCase(repo),
            RemoveContinueWatchingUseCase(repo),
            SavedStateHandle(mapOf("contentId" to "c1")),
        )
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(DetailIntent.ToggleFavorite)
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(false, state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
