package app.miteve.presentation.feature.login

import app.cash.turbine.test
import app.miteve.domain.usecase.LoginUseCase
import app.miteve.testing.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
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
    fun `login vacio muestra mensaje`() = runTest(dispatcher) {
        val vm = LoginViewModel(LoginUseCase(FakeAuthRepository()))
        vm.onIntent(LoginIntent.Submit)
        vm.uiState.test {
            val state = awaitItem()
            assertTrue(state.message != null)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `invitado marca exito como invitado`() = runTest(dispatcher) {
        val vm = LoginViewModel(LoginUseCase(FakeAuthRepository()))
        vm.onIntent(LoginIntent.Guest)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(vm.uiState.value.success)
        assertTrue(vm.uiState.value.isGuest)
    }
}
