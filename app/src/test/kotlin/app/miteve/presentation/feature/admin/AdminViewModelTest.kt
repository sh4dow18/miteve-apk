package app.miteve.presentation.feature.admin

import app.cash.turbine.test
import app.miteve.domain.usecase.GetAdminContainersUseCase
import app.miteve.domain.usecase.GetAdminContentsUseCase
import app.miteve.domain.usecase.GetAdminGenresUseCase
import app.miteve.domain.usecase.GetAdminUsersUseCase
import app.miteve.domain.usecase.GetBugReportsUseCase
import app.miteve.domain.usecase.GetEpisodeMetadataUseCase
import app.miteve.domain.usecase.GetPrivilegesUseCase
import app.miteve.domain.usecase.GetRolesUseCase
import app.miteve.domain.usecase.GetSeasonsUseCase
import app.miteve.domain.usecase.GetSuggestedReportsUseCase
import app.miteve.domain.usecase.SaveContainerUseCase
import app.miteve.domain.usecase.SaveGenreUseCase
import app.miteve.domain.usecase.SearchContentsUseCase
import app.miteve.domain.usecase.UpdateBugStatusUseCase
import app.miteve.domain.usecase.UpdateEpisodeUseCase
import app.miteve.domain.usecase.UpdateSuggestedStatusUseCase
import app.miteve.testing.FakeAdminRepository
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
class AdminViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildVm(repo: FakeAdminRepository = FakeAdminRepository()) = AdminViewModel(
        GetAdminContentsUseCase(repo),
        GetAdminContainersUseCase(repo),
        SaveContainerUseCase(repo),
        GetAdminGenresUseCase(repo),
        SaveGenreUseCase(repo),
        GetBugReportsUseCase(repo),
        UpdateBugStatusUseCase(repo),
        GetSuggestedReportsUseCase(repo),
        UpdateSuggestedStatusUseCase(repo),
        GetAdminUsersUseCase(repo),
        GetRolesUseCase(repo),
        GetPrivilegesUseCase(repo),
        SearchContentsUseCase(FakeContentRepository()),
        GetSeasonsUseCase(FakeContentRepository()),
        UpdateEpisodeUseCase(repo),
        GetEpisodeMetadataUseCase(FakeContentRepository()),
    )

    @Test
    fun `init carga contenido y listas`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.contentItems.size)
            assertEquals(1, state.containers.size)
            assertEquals(1, state.genres.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `cambiar tab no recarga`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(AdminIntent.Tab(AdminTab.BUGS))
        assertEquals(AdminTab.BUGS, vm.uiState.value.activeTab)
        assertEquals(1, vm.uiState.value.bugs.size)
    }

    @Test
    fun `guardar nombre vacio muestra error`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(AdminIntent.EditName("genre", null, ""))
        vm.onIntent(AdminIntent.SaveName)
        assertEquals("Mínimo 2 caracteres", vm.uiState.value.message)
    }

    @Test
    fun `editar episodio abre dialogo con datos`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        val episode = app.miteve.domain.model.Episode(
            id = "ep1",
            episodeNumber = 3,
            title = "Piloto",
            description = "Inicio",
        )
        vm.onIntent(AdminIntent.EpisodeEdit(episode))
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertEquals(true, state.showEpisodeDialog)
        assertEquals("ep1", state.editingEpisodeId)
        assertEquals("3", state.epNumber)
        assertEquals("Piloto", state.epTitle)
    }

    @Test
    fun `guardar episodio llama al repositorio y cierra`() = runTest(dispatcher) {
        val repo = FakeAdminRepository()
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        val episode = app.miteve.domain.model.Episode(
            id = "ep1",
            episodeNumber = 3,
            title = "Piloto",
        )
        vm.onIntent(AdminIntent.EpisodeEdit(episode))
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(AdminIntent.EpisodeInput("beginIntro", "12"))
        vm.onIntent(AdminIntent.SaveEpisode)
        dispatcher.scheduler.advanceUntilIdle()
        val saved = repo.lastEpisodeUpdate
        assertEquals("ep1", saved?.first)
        assertEquals(3, saved?.second?.episodeNumber)
        assertEquals(12L, saved?.second?.beginIntro)
        assertEquals(false, vm.uiState.value.showEpisodeDialog)
    }

    @Test
    fun `guardar episodio con numero invalido muestra error`() = runTest(dispatcher) {
        val repo = FakeAdminRepository()
        val vm = buildVm(repo)
        dispatcher.scheduler.advanceUntilIdle()
        val episode = app.miteve.domain.model.Episode(id = "ep1", episodeNumber = 1, title = "T")
        vm.onIntent(AdminIntent.EpisodeEdit(episode))
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(AdminIntent.EpisodeInput("number", ""))
        vm.onIntent(AdminIntent.SaveEpisode)
        assertEquals("Número de episodio inválido", vm.uiState.value.message)
        assertEquals(null, repo.lastEpisodeUpdate)
    }
}
