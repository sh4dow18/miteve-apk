package app.miteve.presentation.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.model.Download
import app.miteve.domain.usecase.ObserveDownloadsUseCase
import app.miteve.domain.usecase.PauseDownloadUseCase
import app.miteve.domain.usecase.RemoveDownloadUseCase
import app.miteve.domain.usecase.ResumeDownloadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DownloadsUiState(
    val isLoading: Boolean = false,
    val items: List<Download> = emptyList(),
    val message: String? = null,
)

sealed interface DownloadsIntent {
    data class Remove(val key: String) : DownloadsIntent

    data class Pause(val key: String) : DownloadsIntent

    data class Resume(val key: String) : DownloadsIntent

    data object Retry : DownloadsIntent
}

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    observe: ObserveDownloadsUseCase,
    private val remove: RemoveDownloadUseCase,
    private val pause: PauseDownloadUseCase,
    private val resume: ResumeDownloadUseCase,
) : ViewModel() {
    val uiState: StateFlow<DownloadsUiState> = observe()
        .map { DownloadsUiState(isLoading = false, items = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DownloadsUiState(isLoading = true))

    fun onIntent(intent: DownloadsIntent) {
        when (intent) {
            is DownloadsIntent.Remove -> viewModelScope.launch { remove(intent.key) }
            is DownloadsIntent.Pause -> viewModelScope.launch { pause(intent.key) }
            is DownloadsIntent.Resume -> viewModelScope.launch { resume(intent.key) }
            is DownloadsIntent.Retry -> Unit
        }
    }
}
