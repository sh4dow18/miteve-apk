package app.miteve.presentation.feature.profiles

import app.cash.turbine.test
import app.miteve.domain.usecase.CreateProfileUseCase
import app.miteve.domain.usecase.GetProfilesUseCase
import app.miteve.domain.usecase.SelectProfileUseCase
import app.miteve.testing.FakeAuthRepository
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
class ProfilesViewModelTest {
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
    fun `load expone perfiles`() = runTest(dispatcher) {
        val repo = FakeAuthRepository()
        val vm = ProfilesViewModel(GetProfilesUseCase(repo), CreateProfileUseCase(repo), SelectProfileUseCase(repo))
        dispatcher.scheduler.advanceUntilIdle()
        vm.uiState.test {
            val state = awaitItem()
            assertEquals(1, state.profiles.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
