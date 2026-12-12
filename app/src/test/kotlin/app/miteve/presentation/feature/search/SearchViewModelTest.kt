package app.miteve.presentation.feature.search

import app.cash.turbine.test
import app.miteve.domain.repository.ContentRepository
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.GetContentsByGenreUseCase
import app.miteve.domain.usecase.GetGenresUseCase
import app.miteve.domain.usecase.GetRecommendationsUseCase
import app.miteve.domain.usecase.GetTopWatchedUseCase
import app.miteve.domain.usecase.SearchContentsUseCase
import app.miteve.testing.FakeAuthRepository
import app.miteve.testing.FakeContentRepository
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

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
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
    fun `query mayor a 3 dispara busqueda`() = runTest(dispatcher) {
        val repo: ContentRepository = FakeContentRepository()
        val vm = SearchViewModel(
            SearchContentsUseCase(repo),
            GetGenresUseCase(repo),
            GetRecommendationsUseCase(repo),
            FakeSession(),
            GetTopWatchedUseCase(repo),
            GetContentsByGenreUseCase(repo),
        )
        vm.onIntent(SearchIntent.QueryChange("Dune"))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.results.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `selectGenre filtra en el mismo sitio y limpiar restaura`() = runTest(dispatcher) {
        val vm = SearchViewModel(
            SearchContentsUseCase(FakeContentRepository()),
            GetGenresUseCase(FakeContentRepository()),
            GetRecommendationsUseCase(FakeContentRepository()),
            FakeSession(),
            GetTopWatchedUseCase(FakeContentRepository()),
            GetContentsByGenreUseCase(FakeContentRepository()),
        )
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(SearchIntent.SelectGenre(1))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val selected = awaitItem()
            assertEquals(1L, selected.selectedGenre?.id)
            assertEquals("Drama", selected.selectedGenre?.name)
            assertEquals(1, selected.genreItems.size)
            cancelAndIgnoreRemainingEvents()
        }
        vm.onIntent(SearchIntent.SelectGenre(1))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val cleared = awaitItem()
            assertEquals(null, cleared.selectedGenre)
            assertEquals(0, cleared.genreItems.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
