package app.miteve.presentation.feature.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.model.UpdateCheckResult
import app.miteve.domain.model.UpdateDownloadStatus
import app.miteve.domain.repository.UpdateInstaller
import app.miteve.domain.usecase.CheckUpdateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UpdateUiState(
    val checking: Boolean = true,
    val update: UpdateCheckResult.UpdateAvailable? = null,
    val downloading: Boolean = false,
    val downloaded: Boolean = false,
    val progress: Int = 0,
    val error: String? = null,
)

sealed interface UpdateIntent {
    data object DownloadAndInstall : UpdateIntent
    data object Retry : UpdateIntent
}

internal fun updateButtonText(state: UpdateUiState): String = when {
    state.downloading -> "Descargando ${state.progress}%"
    state.downloaded -> "Instalar actualización"
    else -> "Descargar e instalar"
}

@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val checkUpdate: CheckUpdateUseCase,
    private val installer: UpdateInstaller,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UpdateUiState())
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    private var checked = false
    private var downloadJob: Job? = null

    fun checkForUpdate() {
        if (checked) return
        checked = true
        viewModelScope.launch {
            val result = try {
                checkUpdate()
            } catch (_: Exception) {
                UpdateCheckResult.Unknown
            }
            _uiState.update { state ->
                when (result) {
                    is UpdateCheckResult.UpdateAvailable ->
                        state.copy(checking = false, update = result)
                    UpdateCheckResult.UpToDate,
                    UpdateCheckResult.Unknown,
                    -> state.copy(checking = false)
                }
            }
        }
    }

    fun onIntent(intent: UpdateIntent) {
        val state = _uiState.value
        if (state.update == null || state.downloading) return
        when (intent) {
            UpdateIntent.DownloadAndInstall, UpdateIntent.Retry -> {
                if (state.downloaded) launchInstaller() else download()
            }
        }
    }

    private fun download() {
        val update = _uiState.value.update ?: return
        downloadJob?.cancel()
        _uiState.update {
            it.copy(downloading = true, downloaded = false, progress = 0, error = null)
        }
        downloadJob = viewModelScope.launch {
            val downloadId = installer.enqueue(update.apkUrl)
            if (downloadId == null) {
                _uiState.update { it.copy(downloading = false, error = DOWNLOAD_ERROR) }
                return@launch
            }
            while (isActive) {
                when (val status = installer.status(downloadId)) {
                    is UpdateDownloadStatus.Running -> {
                        _uiState.update { it.copy(progress = status.percent) }
                        delay(250)
                    }
                    UpdateDownloadStatus.Success -> {
                        _uiState.update {
                            it.copy(downloading = false, downloaded = true, progress = 100)
                        }
                        launchInstaller()
                        return@launch
                    }
                    UpdateDownloadStatus.Failed -> {
                        _uiState.update { it.copy(downloading = false, error = DOWNLOAD_ERROR) }
                        return@launch
                    }
                }
            }
        }
    }

    private fun launchInstaller() {
        val launched = installer.install()
        _uiState.update {
            it.copy(error = if (launched) null else INSTALL_ERROR)
        }
    }

    private companion object {
        const val DOWNLOAD_ERROR = "No se pudo descargar la actualización. Inténtalo de nuevo."
        const val INSTALL_ERROR = "No se pudo iniciar la instalación. Inténtalo de nuevo."
    }
}
