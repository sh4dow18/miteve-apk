package app.miteve.presentation.feature.faq

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class FaqViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(FaqUiState())
    val uiState: StateFlow<FaqUiState> = _uiState.asStateFlow()

    fun onIntent(intent: FaqIntent) {
        when (intent) {
            is FaqIntent.Category -> _uiState.update {
                val items = if (intent.name == "Todas") {
                    FAQ_ITEMS
                } else {
                    FAQ_ITEMS.filter { it.category == intent.name }
                }
                it.copy(
                    activeCategory = intent.name,
                    items = items,
                    openItemId = items.firstOrNull()?.id.orEmpty(),
                )
            }
            is FaqIntent.Toggle -> _uiState.update {
                it.copy(openItemId = if (it.openItemId == intent.id) "" else intent.id)
            }
        }
    }
}
