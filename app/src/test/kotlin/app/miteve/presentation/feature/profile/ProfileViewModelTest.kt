package app.miteve.presentation.feature.profile

import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.model.PrefField
import app.miteve.domain.usecase.GetProfilePrefsUseCase
import app.miteve.domain.usecase.LogoutUseCase
import app.miteve.domain.usecase.SaveProfilePrefsUseCase
import app.miteve.testing.FakeAuthRepository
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

private class FakeSessionRepo(
    profile: app.miteve.domain.model.Profile? = null,
) : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true, profile = profile))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    var lastAnalytics: Boolean? = null
    var logoutCalls = 0
    var lastPrefs: app.miteve.domain.model.ProfilePrefs? = null

    override suspend fun setAnalyticsEnabled(enabled: Boolean) {
        lastAnalytics = enabled
    }

    override suspend fun saveProfilePrefs(
        profileId: String,
        prefs: app.miteve.domain.model.ProfilePrefs,
    ) {
        lastPrefs = prefs
    }

    override suspend fun logout() {
        logoutCalls++
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @org.junit.Test
    fun `logout no rompe`() {
        val repo = FakeSessionRepo()
        val vm = ProfileViewModel(
            repo,
            LogoutUseCase(repo, FakeAuthRepository()),
            GetProfilePrefsUseCase(repo),
            SaveProfilePrefsUseCase(repo, FakeAuthRepository()),
        )
        vm.onIntent(ProfileIntent.Switch)
    }

    @org.junit.Test
    fun `logout invoca callback`() = runTest(dispatcher) {
        val repo = FakeSessionRepo()
        val vm = ProfileViewModel(
            repo,
            LogoutUseCase(repo, FakeAuthRepository()),
            GetProfilePrefsUseCase(repo),
            SaveProfilePrefsUseCase(repo, FakeAuthRepository()),
        )
        var navigated = false
        vm.onLogout = { navigated = true }
        vm.onIntent(ProfileIntent.Logout)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, navigated)
        assertEquals(1, repo.logoutCalls)
    }

    @org.junit.Test
    fun `analytics persiste el opt-in`() = runTest(dispatcher) {
        val repo = FakeSessionRepo()
        val vm = ProfileViewModel(
            repo,
            LogoutUseCase(repo, FakeAuthRepository()),
            GetProfilePrefsUseCase(repo),
            SaveProfilePrefsUseCase(repo, FakeAuthRepository()),
        )
        vm.onIntent(ProfileIntent.Analytics(false))
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(false, repo.lastAnalytics)
    }

    @org.junit.Test
    fun `toggle pref persiste por perfil`() = runTest(dispatcher) {
        val repo = FakeSessionRepo(app.miteve.domain.model.Profile(id = "9", name = "Ana"))
        val vm = ProfileViewModel(
            repo,
            LogoutUseCase(repo, FakeAuthRepository()),
            GetProfilePrefsUseCase(repo),
            SaveProfilePrefsUseCase(repo, FakeAuthRepository()),
        )
        vm.onIntent(ProfileIntent.TogglePref(PrefField.AUTO_SKIP))
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, repo.lastPrefs?.autoSkip)
    }
}
