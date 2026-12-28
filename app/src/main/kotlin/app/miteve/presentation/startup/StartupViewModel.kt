package app.miteve.presentation.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.miteve.domain.model.UpdateCheckResult
import app.miteve.domain.usecase.CheckHealthUseCase
import app.miteve.domain.usecase.CheckUpdateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.InetSocketAddress
import java.net.Socket
import javax.inject.Inject

sealed interface StartupGateState {
    data object Checking : StartupGateState
    data object Offline : StartupGateState
    data class UpdateRequired(val update: UpdateCheckResult.UpdateAvailable) : StartupGateState
    data object Maintenance : StartupGateState
    data object Ready : StartupGateState
}

/**
 * Ordered app-startup gate:
 * 1. active TCP internet probe (max 3s) -> offline screen
 * 2. GitHub update check (max 3s, silent inside Checking) -> mandatory update
 *    screen only when available, otherwise straight through on up-to-date or
 *    timeout/error
 * 3. backend health check (max 12s incl. repository retries) -> maintenance
 *    screen only after every attempt fails
 * Only when all three pass the app moves on to profiles/home.
 */
@HiltViewModel
class StartupViewModel @Inject constructor(
    private val checkUpdate: CheckUpdateUseCase,
    private val checkHealth: CheckHealthUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<StartupGateState>(StartupGateState.Checking)
    val state: StateFlow<StartupGateState> = _state.asStateFlow()

    private var started = false

    fun start() {
        if (started) return
        started = true
        viewModelScope.launch {
            runChecks()
        }
    }

    private suspend fun runChecks() {
        val online = withTimeoutOrNull(CHECK_TIMEOUT_MS) {
            hasInternetConnection()
        } ?: false
        if (!online) {
            _state.value = StartupGateState.Offline
            return
        }

        // Network probe first and alone: Offline keeps precedence. Then,
        // update and health are launched in parallel (each with its timeout)
        // and the same precedence as always is applied: mandatory update
        // beats maintenance; if both pass, the app continues.
        coroutineScope {
            val updateDeferred = async {
                withTimeoutOrNull(CHECK_TIMEOUT_MS) {
                    try {
                        checkUpdate()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        UpdateCheckResult.Unknown
                    }
                }
            }
            val healthyDeferred = async {
                withTimeoutOrNull(HEALTH_TIMEOUT_MS) {
                    try {
                        checkHealth()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        false
                    }
                } ?: false
            }
            val update = updateDeferred.await()
            val healthy = healthyDeferred.await()
            _state.value = when {
                update is UpdateCheckResult.UpdateAvailable -> StartupGateState.UpdateRequired(update)
                !healthy -> StartupGateState.Maintenance
                else -> StartupGateState.Ready
            }
        }
    }

    private suspend fun hasInternetConnection(): Boolean = withContext(Dispatchers.IO) {
        try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(PROBE_HOST, PROBE_PORT), PROBE_TIMEOUT_MS)
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    private companion object {
        const val CHECK_TIMEOUT_MS = 3_000L

        /** Covers the health repository's own retries on a slow backend. */
        const val HEALTH_TIMEOUT_MS = 12_000L
        const val PROBE_TIMEOUT_MS = 2_500
        const val PROBE_HOST = "8.8.8.8"
        const val PROBE_PORT = 53
    }
}
