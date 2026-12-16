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
 * Observador de conectividad app-scoped (espejo del online/offline de la web).
 * Estado inicial desde las capabilities de la red activa; los cambios llegan
 * por [ConnectivityManager.NetworkCallback] en un [StateFlow].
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
            // Sin permiso o manager no disponible: conserva el valor inicial.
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

/** Collect del estado online para composables fuera de un ViewModel. */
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
