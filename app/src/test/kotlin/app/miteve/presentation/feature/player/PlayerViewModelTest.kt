package app.miteve.presentation.feature.player

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import app.miteve.core.error.ErrorHandler
import app.miteve.data.download.DownloadManagerHolder
import app.miteve.domain.model.Episode
import app.miteve.domain.model.EpisodeMetadata
import app.miteve.domain.model.NextEpisode
import app.miteve.domain.model.Profile
import app.miteve.domain.model.Season
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.FindLocalDownloadUseCase
import app.miteve.domain.model.Content
import app.miteve.domain.model.ContinueWatchingEntry
import app.miteve.domain.usecase.GetContentUseCase
import app.miteve.domain.usecase.CreateContinueWatchingUseCase
import app.miteve.domain.usecase.GetContinueWatchingEntriesUseCase
import app.miteve.domain.usecase.GetEpisodeMetadataUseCase
import app.miteve.domain.usecase.GetNextEpisodeUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetServerProfilePrefsUseCase
import app.miteve.domain.usecase.RemoveContinueWatchingUseCase
import app.miteve.domain.usecase.UpdateContinueWatchingTimeUseCase
import app.miteve.testing.FakeAuthRepository
import app.miteve.testing.FakeContentRepository
import app.miteve.testing.FakeDownloadRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeSessionPlayer : SessionRepository {
    override val session: Flow<Session> = flowOf(
        Session(isLoggedIn = true, profile = Profile(id = "42", name = "Test")),
    )
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)
    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

private fun episodeRepo() = FakeContentRepository(
    seasons = listOf(
        Season(
            id = "s1",
            seasonNumber = 1,
            episodes = listOf(
                Episode(id = "ep1", episodeNumber = 1, title = "E1"),
                Episode(id = "ep2", episodeNumber = 2, title = "E2"),
            ),
        ),
    ),
    next = NextEpisode(episodeId = "ep2", seasonNumber = 1, episodeNumber = 2),
    metadata = mapOf(
        "ep1" to EpisodeMetadata(
            episodeId = "ep1",
            beginIntro = 10,
            endIntro = 20,
            beginSummary = 30,
            endSummary = 40,
            beginCredits = 100,
        ),
        "ep2" to EpisodeMetadata(
            episodeId = "ep2",
            beginIntro = 10,
            endIntro = 20,
            beginSummary = 30,
            endSummary = 40,
            beginCredits = 100,
        ),
    ),
)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var context: Context

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        context = ApplicationProvider.getApplicationContext()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildVm(
        repo: FakeContentRepository = episodeRepo(),
        args: Map<String, String> = mapOf("contentId" to "c1", "season" to "1", "episode" to "1"),
    ) = PlayerViewModel(
        GetContentUseCase(repo),
        GetSeasonsUseCase(repo),
        GetEpisodeMetadataUseCase(repo),
        GetNextEpisodeUseCase(repo),
        CreateContinueWatchingUseCase(repo),
        UpdateContinueWatchingTimeUseCase(repo),
        RemoveContinueWatchingUseCase(repo),
        GetContinueWatchingEntriesUseCase(repo),
        FindLocalDownloadUseCase(FakeDownloadRepository()),
        FakeSessionPlayer(),
        GetServerProfilePrefsUseCase(FakeAuthRepository()),
        ErrorHandler(),
        DownloadManagerHolder(context),
        PlayerPipState(),
        context,
        SavedStateHandle(args),
    )

    @Test
    fun `load llega a Ready con siguiente episodio`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is PlayerUiState.Ready)
        state as PlayerUiState.Ready
        assertEquals("c1", state.content.id)
        assertEquals(2, state.nextEpisode?.episodeNumber)
    }

    @Test
    fun `fin con siguiente inicia autoplay y recarga en el mismo player`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.OnEnded)
        dispatcher.scheduler.advanceTimeBy(1)
        val mid = vm.uiState.value as PlayerUiState.Ready
        assertEquals(true, mid.ended)
        assertEquals(PlayerViewModel.AUTOPLAY_SECONDS, mid.autoplayIn)
        dispatcher.scheduler.advanceTimeBy(9_000)
        assertEquals(1, (vm.uiState.value as PlayerUiState.Ready).autoplayIn)
        dispatcher.scheduler.advanceTimeBy(1_001)
        dispatcher.scheduler.advanceUntilIdle()
        val reloaded = vm.uiState.value as PlayerUiState.Ready
        assertEquals(1, reloaded.season)
        assertEquals(2, reloaded.episode)
        assertEquals(0L, reloaded.startTimeSeconds)
    }

    @Test
    fun `saltar creditos finaliza e inicia autoplay`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.events.test {
            vm.onIntent(PlayerIntent.SkipCredits)
            dispatcher.scheduler.advanceTimeBy(1)
            val mid = vm.uiState.value as PlayerUiState.Ready
            assertEquals(true, mid.ended)
            assertEquals(PlayerViewModel.AUTOPLAY_SECONDS, mid.autoplayIn)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `PlayNext recarga el siguiente capitulo sin salir del player`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.PlayNext)
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value as PlayerUiState.Ready
        assertEquals(1, state.season)
        assertEquals(2, state.episode)
        assertEquals(0L, state.startTimeSeconds)
    }

    @Test
    fun `ver de nuevo cancela el autoplay`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.events.test {
            vm.onIntent(PlayerIntent.OnEnded)
            dispatcher.scheduler.advanceTimeBy(1)
            assertEquals(
                PlayerViewModel.AUTOPLAY_SECONDS,
                (vm.uiState.value as PlayerUiState.Ready).autoplayIn,
            )
            vm.onIntent(PlayerIntent.TogglePlay)
            dispatcher.scheduler.advanceUntilIdle()
            val state = vm.uiState.value as PlayerUiState.Ready
            assertEquals(false, state.ended)
            assertEquals(null, state.autoplayIn)
            dispatcher.scheduler.advanceTimeBy(11_000)
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `SelectQuality actualiza estado`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.SelectQuality(QualityOption.HD))
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value as PlayerUiState.Ready
        assertEquals(QualityOption.HD, state.quality)
    }

    @Test
    fun `ToggleSubtitles alterna estado`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, (vm.uiState.value as PlayerUiState.Ready).subtitlesEnabled)
        vm.onIntent(PlayerIntent.ToggleSubtitles)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(false, (vm.uiState.value as PlayerUiState.Ready).subtitlesEnabled)
    }

    @Test
    fun `PlayNext escribe el siguiente episodio en cero`() = runTest(dispatcher) {
        val repo = episodeRepo()
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.PlayNext)
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value as PlayerUiState.Ready
        assertEquals(2, state.episode)
        assertTrue(repo.createdEntries.any { it.episodeId == "ep2" && it.timeSeconds == 0L })
    }

    @Test
    fun `SkipIntro guarda el fin configurado`() = runTest(dispatcher) {
        val repo = episodeRepo()
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.SkipIntro)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.createdEntries.any { it.episodeId == "ep1" && it.timeSeconds == 20L })
    }

    @Test
    fun `SkipRecap guarda el fin configurado`() = runTest(dispatcher) {
        val repo = episodeRepo()
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.SkipRecap)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.createdEntries.any { it.episodeId == "ep1" && it.timeSeconds == 40L })
    }

    @Test
    fun `fin elimina el continue watching creado en sesion`() = runTest(dispatcher) {
        val repo = episodeRepo()
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        // Creates the in-session entry (fake returns id 447).
        vm.onIntent(PlayerIntent.SkipIntro)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.createdEntries.any { it.episodeId == "ep1" })
        vm.onIntent(PlayerIntent.OnEnded)
        dispatcher.scheduler.advanceTimeBy(1)
        assertTrue(repo.removedCwIds.contains(447L))
        // Series: the rail moves to the next episode at 0 immediately,
        // before autoplay (leaving from the ended screen keeps it).
        assertTrue(repo.createdEntries.any { it.episodeId == "ep2" && it.timeSeconds == 0L })
        // No late save recreates the finished episode afterwards, and the
        // autoplay playNext does not duplicate the next-episode entry.
        dispatcher.scheduler.advanceTimeBy(1)
        assertEquals(1, repo.createdEntries.count { it.episodeId == "ep1" })
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, repo.createdEntries.count { it.episodeId == "ep2" && it.timeSeconds == 0L })
    }

    @Test
    fun `fin elimina continue watching de sesion anterior sin id en vm`() = runTest(dispatcher) {
        val repo = episodeRepo()
        repo.cwEntries = listOf(
            ContinueWatchingEntry(
                id = 99L,
                timeSeconds = 100L,
                content = Content(id = "c1", title = "E1"),
                episodeId = "ep1",
            ),
        )
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.OnEnded)
        dispatcher.scheduler.advanceTimeBy(1)
        assertTrue(repo.removedCwIds.contains(99L))
        assertTrue(repo.createdEntries.none { it.episodeId == "ep1" })
    }

    @Test
    fun `saltar creditos elimina continue watching`() = runTest(dispatcher) {
        val repo = episodeRepo()
        repo.cwEntries = listOf(
            ContinueWatchingEntry(
                id = 77L,
                timeSeconds = 500L,
                content = Content(id = "c1", title = "E1"),
                episodeId = "ep1",
            ),
        )
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.SkipCredits)
        dispatcher.scheduler.advanceTimeBy(1)
        assertTrue(repo.removedCwIds.contains(77L))
    }

    @Test
    fun `fin del ultimo episodio elimina sin crear siguiente`() = runTest(dispatcher) {
        val repo = episodeRepo().apply { next = null }
        repo.cwEntries = listOf(
            ContinueWatchingEntry(
                id = 55L,
                timeSeconds = 100L,
                content = Content(id = "c1", title = "E1"),
                episodeId = "ep1",
            ),
        )
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.OnEnded)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.removedCwIds.contains(55L))
        assertTrue(repo.createdEntries.isEmpty())
    }

    private fun movieRepo() = FakeContentRepository(
        contents = listOf(Content(id = "c1", title = "1917", endTime = 6590)),
        seasons = emptyList(),
    )

    @Test
    fun `pelicula carga el tiempo final marcado en el contenido`() = runTest(dispatcher) {
        val repo = movieRepo()
        val vm = buildVm(repo, args = mapOf("contentId" to "c1"))
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value as PlayerUiState.Ready
        assertEquals(0, state.season)
        assertEquals(0, state.episode)
        // 1917-style marked end (1:49:50): without this, movies never
        // learned their end mark and CW was never dropped.
        assertEquals(6590L, state.skipCredits)
        assertEquals(null, state.nextEpisode)
    }

    @Test
    fun `fin de pelicula elimina su continue watching sin crear nada`() = runTest(dispatcher) {
        val repo = movieRepo()
        repo.cwEntries = listOf(
            ContinueWatchingEntry(
                id = 88L,
                timeSeconds = 6590L,
                content = Content(id = "c1", title = "1917"),
                episodeId = null,
            ),
        )
        val vm = buildVm(repo, args = mapOf("contentId" to "c1"))
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(PlayerIntent.OnEnded)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(repo.removedCwIds.contains(88L))
        assertTrue(repo.createdEntries.isEmpty())
    }
}
