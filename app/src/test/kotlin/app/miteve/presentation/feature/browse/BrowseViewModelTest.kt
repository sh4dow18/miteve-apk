package app.miteve.presentation.feature.browse

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.CheckSuggestedExistsUseCase
import app.miteve.domain.usecase.GetTmdbDetailUseCase
import app.miteve.domain.usecase.GetTmdbSimilarUseCase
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

private class FakeSessionBrowse : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)
    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class BrowseViewModelTest {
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
    fun `load expone detalle tmdb`() = runTest(dispatcher) {
        val vm = BrowseViewModel(
            GetTmdbDetailUseCase(FakeTmdbRepository()),
            GetTmdbSimilarUseCase(FakeTmdbRepository()),
            SubmitSuggestUseCase(FakeContentRepository()),
        CheckSuggestedExistsUseCase(FakeContentRepository()),
            FakeSessionBrowse(),
            SavedStateHandle(mapOf("type" to "movie", "tmdbId" to "1")),
        )
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals("TMDB Detail", state.detail?.title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `load expone similares tmdb`() = runTest(dispatcher) {
        val vm = BrowseViewModel(
            GetTmdbDetailUseCase(FakeTmdbRepository()),
            GetTmdbSimilarUseCase(FakeTmdbRepository()),
            SubmitSuggestUseCase(FakeContentRepository()),
        CheckSuggestedExistsUseCase(FakeContentRepository()),
            FakeSessionBrowse(),
            SavedStateHandle(mapOf("type" to "movie", "tmdbId" to "1")),
        )
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertEquals(1, state.similar.size)
        assertEquals("Similar", state.similar.first().title)
        assertEquals(false, state.similarLoading)
    }

    @Test
    fun `similares conservan flag de tipo para navegar`() = runTest(dispatcher) {
        val vm = BrowseViewModel(
            GetTmdbDetailUseCase(FakeTmdbRepository()),
            GetTmdbSimilarUseCase(FakeTmdbRepository()),
            SubmitSuggestUseCase(FakeContentRepository()),
        CheckSuggestedExistsUseCase(FakeContentRepository()),
            FakeSessionBrowse(),
            SavedStateHandle(mapOf("type" to "tv", "tmdbId" to "7")),
        )
        dispatcher.scheduler.advanceUntilIdle()
        val item = vm.uiState.value.similar.first()
        assertEquals(false, item.movie)
        assertEquals(8L, item.id)
    }
}
