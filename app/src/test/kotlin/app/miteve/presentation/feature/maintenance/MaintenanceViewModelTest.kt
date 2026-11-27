package app.miteve.presentation.feature.maintenance

import app.miteve.domain.repository.HealthRepository
import app.miteve.domain.usecase.CheckHealthUseCase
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

private class FakeHealth(val ok: Boolean) : HealthRepository {
    override suspend fun isHealthy(): Boolean = ok
}

@OptIn(ExperimentalCoroutinesApi::class)
class MaintenanceViewModelTest {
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
    fun `check sano llama onHealthy`() = runTest(dispatcher) {
        val vm = MaintenanceViewModel(CheckHealthUseCase(FakeHealth(true)))
        var called = false
        vm.check { called = true }
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(true, called)
    }

    @Test
    fun `check caido no llama onHealthy`() = runTest(dispatcher) {
        val vm = MaintenanceViewModel(CheckHealthUseCase(FakeHealth(false)))
        var called = false
        vm.check { called = true }
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(false, called)
        assertEquals(false, vm.uiState.value.healthy)
    }
}
