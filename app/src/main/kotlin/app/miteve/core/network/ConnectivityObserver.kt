package app.miteve.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-scoped connectivity observer (mirror of the web's online/offline).
 * Initial state from the active network's capabilities; changes arrive
 * via [ConnectivityManager.NetworkCallback] in a [StateFlow].
 */
@Singleton
class ConnectivityObserver @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isOnline = MutableStateFlow(connectivityManager.hasInternet())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isOnline.value =
                connectivityManager.getNetworkCapabilities(network)?.hasInternet() == true
        }

        override fun onLost(network: Network) {
            _isOnline.value = connectivityManager.hasInternet()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities,
        ) {
            _isOnline.value = networkCapabilities.hasInternet()
        }
    }

    init {
        try {
            connectivityManager.registerDefaultNetworkCallback(callback)
        } catch (_: RuntimeException) {
            // No permission or manager unavailable: keeps the initial value.
        }
    }
}

private fun ConnectivityManager.hasInternet(): Boolean =
    getNetworkCapabilities(activeNetwork)?.hasInternet() == true

private fun NetworkCapabilities.hasInternet(): Boolean =
    hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ConnectivityObserverEntryPoint {
    fun connectivityObserver(): ConnectivityObserver
}

/** Collects online state for composables outside a ViewModel. */
@Composable
fun rememberIsOnline(): Boolean {
    if (LocalInspectionMode.current) return false
    val context = LocalContext.current
    val observer = remember(context) {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            ConnectivityObserverEntryPoint::class.java,
        ).connectivityObserver()
    }
    return observer.isOnline.collectAsStateWithLifecycle().value
}
