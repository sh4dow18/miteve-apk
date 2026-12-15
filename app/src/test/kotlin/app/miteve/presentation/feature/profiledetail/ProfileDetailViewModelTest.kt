package app.miteve.presentation.feature.profiledetail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import app.miteve.domain.model.HistoryEntry
import app.miteve.domain.model.PrefField
import app.miteve.domain.model.Profile
import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.GetHistoryUseCase
import app.miteve.domain.usecase.GetProfilePrefsUseCase
import app.miteve.domain.usecase.SaveProfilePrefsUseCase
import app.miteve.domain.usecase.UpdateProfileNameUseCase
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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private class FakeSessionDetail : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true, profile = Profile(id = "7", name = "Ana")))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
}

private fun buildVm(
    repo: FakeContentRepository = FakeContentRepository(),
    auth: FakeAuthRepository = FakeAuthRepository(),
    profileId: String? = "7",
) = ProfileDetailViewModel(
    GetHistoryUseCase(repo),
    UpdateProfileNameUseCase(auth),
    FakeSessionDetail(),
    GetProfilePrefsUseCase(FakeSessionDetail()),
    SaveProfilePrefsUseCase(FakeSessionDetail(), auth),
    SavedStateHandle(mapOf("profileId" to profileId)),
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileDetailViewModelTest {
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
    fun `carga historial con nombre del perfil actual`() = runTest(dispatcher) {
        val repo = FakeContentRepository(
            history = listOf(HistoryEntry(id = 1, contentId = "c1", title = "Dune", viewCount = 3)),
        )
        val vm = buildVm(repo = repo)
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals("Ana", state.profileName)
            assertEquals(true, state.isCurrentProfile)
            assertEquals(1, state.history.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `perfil invalido muestra error`() = runTest(dispatcher) {
        val vm = buildVm(profileId = null)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("Perfil no válido", vm.uiState.value.message)
    }

    @Test
    fun `historial vacio no es error`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertEquals(0, state.history.size)
        assertNull(state.message)
    }

    @Test
    fun `editar nombre guarda y cierra`() = runTest(dispatcher) {
        val auth = FakeAuthRepository()
        val vm = buildVm(auth = auth)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(ProfileDetailIntent.EditName)
        assertEquals(true, vm.uiState.value.showNameDialog)
        assertEquals("Ana", vm.uiState.value.nameDraft)
        vm.onIntent(ProfileDetailIntent.NameChange("Anita"))
        vm.onIntent(ProfileDetailIntent.SaveName)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(7L to "Anita", auth.lastRename)
        assertEquals(false, vm.uiState.value.showNameDialog)
        assertEquals(false, vm.uiState.value.savingName)
    }

    @Test
    fun `nombre vacio muestra error y no llama al repo`() = runTest(dispatcher) {
        val auth = FakeAuthRepository()
        val vm = buildVm(auth = auth)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(ProfileDetailIntent.EditName)
        vm.onIntent(ProfileDetailIntent.NameChange("   "))
        vm.onIntent(ProfileDetailIntent.SaveName)
        assertEquals("El nombre no puede estar vacío", vm.uiState.value.message)
        assertNull(auth.lastRename)
    }

    @Test
    fun `mismo nombre solo cierra sin llamar`() = runTest(dispatcher) {
        val auth = FakeAuthRepository()
        val vm = buildVm(auth = auth)
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(ProfileDetailIntent.EditName)
        vm.onIntent(ProfileDetailIntent.SaveName)
        assertEquals(false, vm.uiState.value.showNameDialog)
        assertNull(auth.lastRename)
    }

    @Test
    fun `formatHistoryDate formatea y tolera`() {
        assertEquals("20 nov 2026", formatHistoryDate("2026-11-20T10:00:00Z"))
        assertEquals("", formatHistoryDate(""))
        assertEquals("2026-11-20", formatHistoryDate("2026-11-20"))
    }

    @Test
    fun `toggle pref actualiza estado`() = runTest(dispatcher) {
        val vm = buildVm()
        dispatcher.scheduler.advanceUntilIdle()
        vm.onIntent(ProfileDetailIntent.TogglePref(PrefField.AUTO_SKIP))
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, vm.uiState.value.prefs.autoSkip)
    }
}
