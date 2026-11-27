package app.miteve.presentation.feature.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.usecase.CheckHealthUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MaintenanceUiState(
    val checking: Boolean = false,
    val healthy: Boolean? = null,
)

@HiltViewModel
class MaintenanceViewModel @Inject constructor(
    private val checkHealth: CheckHealthUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MaintenanceUiState())
    val uiState: StateFlow<MaintenanceUiState> = _uiState.asStateFlow()

    fun check(onHealthy: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(checking = true, healthy = null) }
            val ok = checkHealth()
            _uiState.update { it.copy(checking = false, healthy = ok) }
            if (ok) {
                onHealthy()
            }
        }
    }

    fun startupCheck(onUnhealthy: () -> Unit) {
        viewModelScope.launch {
            val ok = try {
                checkHealth()
            } catch (_: Exception) {
                false
            }
            _uiState.update { it.copy(healthy = ok) }
            if (!ok) {
                onUnhealthy()
            }
        }
    }
}
