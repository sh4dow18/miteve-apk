package app.miteve.presentation.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.model.Download
import app.miteve.domain.model.DownloadStorage
import app.miteve.domain.usecase.GetDownloadStorageUseCase
import app.miteve.domain.usecase.ObserveDownloadsUseCase
import app.miteve.domain.usecase.PauseDownloadUseCase
import app.miteve.domain.usecase.RemoveDownloadUseCase
import app.miteve.domain.usecase.ResumeDownloadUseCase
import app.miteve.domain.usecase.SetDownloadQuotaUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DownloadsUiState(
    val isLoading: Boolean = false,
    val items: List<Download> = emptyList(),
    val storage: DownloadStorage? = null,
    val showQuotaDialog: Boolean = false,
    val message: String? = null,
)

sealed interface DownloadsIntent {
    data class Remove(val key: String) : DownloadsIntent

    data class Pause(val key: String) : DownloadsIntent

    data class Resume(val key: String) : DownloadsIntent

    data object QuotaOpen : DownloadsIntent

    data object QuotaDismiss : DownloadsIntent

    data class QuotaSelect(val bytes: Long) : DownloadsIntent

    data object Retry : DownloadsIntent
}

@HiltViewModel
class DownloadsViewModel @Inject constructor(
    private val observe: ObserveDownloadsUseCase,
    private val remove: RemoveDownloadUseCase,
    private val pause: PauseDownloadUseCase,
    private val resume: ResumeDownloadUseCase,
    private val getStorage: GetDownloadStorageUseCase,
    private val setQuota: SetDownloadQuotaUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DownloadsUiState(isLoading = true))
    val uiState: StateFlow<DownloadsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                observe().collect { list ->
                    _uiState.update { it.copy(isLoading = false, items = list) }
                    refreshStorage()
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
        refreshStorage()
    }

    fun onIntent(intent: DownloadsIntent) {
        when (intent) {
            is DownloadsIntent.Remove -> viewModelScope.launch {
                remove(intent.key)
                refreshStorage()
            }
            is DownloadsIntent.Pause -> viewModelScope.launch { pause(intent.key) }
            is DownloadsIntent.Resume -> viewModelScope.launch { resume(intent.key) }
            is DownloadsIntent.QuotaOpen -> _uiState.update { it.copy(showQuotaDialog = true) }
            is DownloadsIntent.QuotaDismiss -> _uiState.update { it.copy(showQuotaDialog = false) }
            is DownloadsIntent.QuotaSelect -> viewModelScope.launch {
                setQuota(intent.bytes)
                _uiState.update { it.copy(showQuotaDialog = false) }
                refreshStorage()
            }
            is DownloadsIntent.Retry -> refreshStorage()
        }
    }

    private fun refreshStorage() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(storage = getStorage()) }
            } catch (_: Exception) {
            }
        }
    }
}
