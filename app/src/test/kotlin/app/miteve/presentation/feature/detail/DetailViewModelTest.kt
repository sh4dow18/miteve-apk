package app.miteve.presentation.feature.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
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
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.model.Content
import app.miteve.domain.model.Episode
import app.miteve.domain.model.Profile
import app.miteve.domain.model.Season
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private class FakeSession : SessionRepository {
    override val session: Flow<Session> = flowOf(Session())
    override val userId: Flow<Long?> = flowOf(null)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

private fun buildVm(
    repo: FakeContentRepository = FakeContentRepository(),
    dl: FakeDownloadRepository = FakeDownloadRepository(),
    session: SessionRepository = FakeSession(),
) = DetailViewModel(
    GetDetailUseCase(repo),
    GetSeasonsUseCase(repo),
    GetSimilarUseCase(repo),
    GetFavoritesUseCase(repo),
    ToggleFavoriteUseCase(repo),
    GetCommentsUseCase(repo),
    PostCommentUseCase(repo),
    session,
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

    private fun loggedSession() = object : SessionRepository {
        override val session: Flow<Session> =
            flowOf(Session(isLoggedIn = true, profile = Profile(id = "7", name = "Ana")))
        override val userId: Flow<Long?> = flowOf(7)
        override val analyticsEnabled: Flow<Boolean> = flowOf(true)

        override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
        override suspend fun logout() = Unit
    }

    @Test
    fun `comentario pasa el rating elegido`() = runTest(dispatcher) {
        val repo = FakeContentRepository()
        val vm = buildVm(repo = repo, session = loggedSession())
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(DetailIntent.CommentRate(8))
        vm.onIntent(DetailIntent.CommentChange("Muy buena"))
        vm.onIntent(DetailIntent.SendComment)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(Triple(7L, "Muy buena", 8), repo.lastComment)
        assertEquals("", vm.uiState.value.commentDraft)
        assertEquals(0, vm.uiState.value.commentRating)
    }

    @Test
    fun `comentario sin rating se bloquea`() = runTest(dispatcher) {
        val repo = FakeContentRepository()
        val vm = buildVm(repo = repo, session = loggedSession())
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(DetailIntent.CommentChange("Muy buena"))
        vm.onIntent(DetailIntent.SendComment)
        dispatcher.scheduler.advanceUntilIdle()
        assertNull(repo.lastComment)
        assertEquals("Elige una valoración de 1 a 10", vm.uiState.value.message)
    }

    @Test
    fun `quitar de continuar viendo limpia el estado`() = runTest(dispatcher) {
        val repo = FakeContentRepository(
            cwEntries = listOf(
                ContinueWatchingEntry(
                    id = 42,
                    timeSeconds = 120,
                    content = Content(id = "c1", title = "Dune"),
                ),
            ),
        )
        val vm = buildVm(repo = repo, session = loggedSession())
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(42L, vm.uiState.value.continueWatchingId)
        vm.onIntent(DetailIntent.RemoveContinueWatching)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(listOf(42L), repo.removedCwIds)
        assertNull(vm.uiState.value.continueWatchingId)
        assertEquals(false, vm.uiState.value.removingCw)
    }

    @Test
    fun `resolver entrada de pelicula por contenido`() {
        val entries = listOf(
            ContinueWatchingEntry(id = 1, timeSeconds = 10, content = Content(id = "other", title = "X")),
            ContinueWatchingEntry(id = 2, timeSeconds = 20, content = Content(id = "c1", title = "Dune")),
        )
        assertEquals(2L, resolveContinueWatchingEntry(entries, "c1", emptySet()))
        assertNull(resolveContinueWatchingEntry(entries, "missing", emptySet()))
    }

    @Test
    fun `resolver entrada de serie por episodio`() {
        val entries = listOf(
            ContinueWatchingEntry(
                id = 7,
                timeSeconds = 30,
                content = Content(id = "s1", title = "Serie"),
                episodeId = "ep9",
            ),
        )
        assertEquals(
            7L,
            resolveContinueWatchingEntry(entries, "s1", setOf("ep1", "ep9")),
        )
        assertNull(resolveContinueWatchingEntry(entries, "s1", setOf("ep1")))
    }

    @Test
    fun `play retoma serie con temporada episodio y tiempo`() {
        val content = Content(id = "s1", title = "Serie", type = "tv-show")
        val entry = ContinueWatchingEntry(
            id = 7,
            timeSeconds = 125,
            content = content,
            episodeId = "s1-2-5",
            seasonNumber = 2,
            episodeNumber = 5,
        )
        assertEquals("player/s1?season=2&episode=5&time=125", playRouteForDetail(content, entry, null))
        assertEquals(
            "Continuar Viendo T2E5",
            DetailUiState(content = content, continueWatchingEntry = entry).playLabel,
        )
    }

    @Test
    fun `play retoma pelicula solo con tiempo`() {
        val content = Content(id = "m1", title = "Peli", type = "movie")
        val entry = ContinueWatchingEntry(id = 3, timeSeconds = 60, content = content)
        assertEquals("player/m1?time=60", playRouteForDetail(content, entry, null))
        assertEquals(
            "Continuar Viendo",
            DetailUiState(content = content, continueWatchingEntry = entry).playLabel,
        )
    }

    @Test
    fun `play sin entrada usa primer episodio o cero`() {
        val serie = Content(id = "s1", title = "Serie", type = "tv-show")
        val season = Season(
            id = "ss1",
            seasonNumber = 1,
            episodes = listOf(Episode(id = "e1", episodeNumber = 1, title = "E1")),
        )
        assertEquals("player/s1?season=1&episode=1", playRouteForDetail(serie, null, season))
        assertEquals("Reproducir", DetailUiState(content = serie).playLabel)
        val movie = Content(id = "m1", title = "Peli", type = "movie")
        assertEquals("player/m1", playRouteForDetail(movie, null, null))
        val soon = Content(id = "m2", title = "Soon", type = "movie", comingSoon = true)
        assertEquals("Próximamente", DetailUiState(content = soon).playLabel)
    }
}
