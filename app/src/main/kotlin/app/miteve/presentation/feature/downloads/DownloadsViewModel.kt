package app.miteve.presentation.feature.downloads

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class DownloadsUiState(
    val title: String = "Downloads",
)

sealed interface DownloadsIntent {
    data object Retry : DownloadsIntent
}

@HiltViewModel
class DownloadsViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(DownloadsUiState())
    val uiState: StateFlow<DownloadsUiState> = _uiState.asStateFlow()

    fun onIntent(intent: DownloadsIntent) {
        if (intent is DownloadsIntent.Retry) {
            _uiState.value = DownloadsUiState()
        }
    }
}
