package app.miteve.presentation.feature.faq

import org.junit.Assert.assertEquals
import org.junit.Test

class FaqViewModelTest {
    @Test
    fun `filtrar por categoria`() {
        val vm = FaqViewModel()
        vm.onIntent(FaqIntent.Category("Cuenta"))
        assertEquals("Cuenta", vm.uiState.value.activeCategory)
        assertEquals(1, vm.uiState.value.items.size)
    }

    @Test
    fun `toggle abre y cierra`() {
        val vm = FaqViewModel()
        val first = vm.uiState.value.openItemId
        vm.onIntent(FaqIntent.Toggle(first))
        assertEquals("", vm.uiState.value.openItemId)
        vm.onIntent(FaqIntent.Toggle(first))
        assertEquals(first, vm.uiState.value.openItemId)
    }
}
