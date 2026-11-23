package app.miteve.presentation.feature.admin

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class AdminUiState(
    val title: String = "Admin",
)

sealed interface AdminIntent {
    data object Retry : AdminIntent
}

@HiltViewModel
class AdminViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun onIntent(intent: AdminIntent) {
        if (intent is AdminIntent.Retry) {
            _uiState.value = AdminUiState()
        }
    }
}
