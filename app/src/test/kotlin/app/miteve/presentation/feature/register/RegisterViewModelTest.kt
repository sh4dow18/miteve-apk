package app.miteve.presentation.feature.register

import app.cash.turbine.test
import app.miteve.domain.usecase.RegisterUseCase
import app.miteve.testing.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {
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
    fun `submit incompleto muestra mensaje`() = runTest(dispatcher) {
        val vm = RegisterViewModel(RegisterUseCase(FakeAuthRepository()))
        vm.onIntent(RegisterIntent.Submit)
        vm.uiState.test {
            val state = awaitItem()
            assertTrue(state.message != null)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `submit valido con terminos aceptados marca exito`() = runTest(dispatcher) {
        val vm = RegisterViewModel(RegisterUseCase(FakeAuthRepository()))
        vm.onIntent(RegisterIntent.NameChange("Ana"))
        vm.onIntent(RegisterIntent.EmailChange("ana@example.com"))
        vm.onIntent(RegisterIntent.PasswordChange("Password1"))
        vm.onIntent(RegisterIntent.ToggleAgreed)
        vm.onIntent(RegisterIntent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state.success)
        assertFalse(state.isLoading)
        assertTrue(state.message == null)
    }

    @Test
    fun `submit con correo invalido muestra mensaje y no llama al registro`() = runTest(dispatcher) {
        val vm = RegisterViewModel(RegisterUseCase(FakeAuthRepository()))
        vm.onIntent(RegisterIntent.NameChange("Ana"))
        vm.onIntent(RegisterIntent.EmailChange("notanemail"))
        vm.onIntent(RegisterIntent.PasswordChange("Password1"))
        vm.onIntent(RegisterIntent.ToggleAgreed)
        vm.onIntent(RegisterIntent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state.message == "Ingresa un correo válido")
        assertFalse(state.success)
        assertFalse(state.isLoading)
    }

    @Test
    fun `submit sin aceptar terminos muestra mensaje y no marca exito`() = runTest(dispatcher) {
        val vm = RegisterViewModel(RegisterUseCase(FakeAuthRepository()))
        vm.onIntent(RegisterIntent.NameChange("Ana"))
        vm.onIntent(RegisterIntent.EmailChange("ana@example.com"))
        vm.onIntent(RegisterIntent.PasswordChange("Password1"))
        vm.onIntent(RegisterIntent.Submit)
        dispatcher.scheduler.advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state.message != null)
        assertFalse(state.success)
    }
}
