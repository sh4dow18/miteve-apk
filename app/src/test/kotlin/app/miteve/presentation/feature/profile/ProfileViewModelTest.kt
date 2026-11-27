package app.miteve.presentation.feature.profile

import app.miteve.domain.session.Session
import app.miteve.domain.session.SessionRepository
import app.miteve.domain.usecase.LogoutUseCase
import app.miteve.testing.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before

private class FakeSessionRepo : SessionRepository {
    override val session: Flow<Session> = flowOf(Session(isLoggedIn = true))
    override val userId: Flow<Long?> = flowOf(7)
    override val analyticsEnabled: Flow<Boolean> = flowOf(true)

    override suspend fun setAnalyticsEnabled(enabled: Boolean) = Unit
    override suspend fun logout() = Unit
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
        val vm = ProfileViewModel(FakeSessionRepo(), LogoutUseCase(FakeSessionRepo(), FakeAuthRepository()))
        vm.onIntent(ProfileIntent.Switch)
    }
}
