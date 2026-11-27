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
}
