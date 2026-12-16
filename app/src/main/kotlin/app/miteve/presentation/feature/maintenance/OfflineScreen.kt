package app.miteve.presentation.feature.maintenance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.MaintenanceTextGray
import app.miteve.core.ui.theme.MiteveTheme
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@Composable
fun OfflineScreen(
    onHealthy: () -> Unit,
    onDownloads: () -> Unit,
    onServerDown: () -> Unit,
    viewModel: MaintenanceViewModel = hiltViewModel(),
) {
    OfflineAutoExit(
        viewModel = viewModel,
        onHealthy = onHealthy,
        onServerDown = onServerDown,
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .clipToBounds(),
    ) {
        MaintenanceGlow(diameter = 600.dp, modifier = Modifier.align(Alignment.Center))
        MaintenanceLogo(
            height = 48.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp),
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .widthIn(max = 448.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MaintenanceIconCircle(
                icon = Icons.Filled.SignalWifiOff,
                circleSize = 80.dp,
                iconSize = 40.dp,
                elevation = 16.dp,
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Sin conexión",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.75).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            MaintenanceDivider(width = 48.dp)
            Spacer(Modifier.height(20.dp))
            Text(
                text = "No tienes conexión a internet. Puedes seguir disfrutando del " +
                    "contenido que descargaste para ver offline.",
                color = MaintenanceTextGray,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp),
            )
            Spacer(Modifier.height(32.dp))
            GradientPillButton(
                text = "Ir a Descargas offline",
                icon = Icons.Filled.Download,
                onClick = onDownloads,
            )
            Spacer(Modifier.height(32.dp))
            MaintenanceStatusPill(
                text = "Modo offline activo",
                dotSize = 8.dp,
                fontSize = 11.sp,
                letterSpacing = 1.65.sp,
                horizontalPadding = 16.dp,
                verticalPadding = 8.dp,
            )
        }
    }
}

/**
 * Auto-salida al recuperar red: re-proba la conectividad activamente (TCP a 8.8.8.8:53)
 * y reutiliza el health-check de mantenimiento.
 * Si el servidor responde → onHealthy (home); si sigue caído → onServerDown
 * (mantenimiento).
 */
// La sonda activa reemplaza a ConnectivityObserver: sus caps VALIDATED pueden estar
// obsoletas (valor inicial del StateFlow, wifi virtual del emulador) y sacaban de la
// pantalla offline sin conexión real.
@Composable
internal fun OfflineAutoExit(
    viewModel: MaintenanceViewModel,
    onHealthy: () -> Unit,
    onServerDown: () -> Unit,
) {
    LaunchedEffect(Unit) {
        while (true) {
            val online = withContext(Dispatchers.IO) {
                try {
                    Socket().use { it.connect(InetSocketAddress("8.8.8.8", 53), 2500) }
                    true
                } catch (e: Exception) {
                    false
                }
            }
            if (!online) {
                delay(4000)
                continue
            }
            viewModel.check(onHealthy)
            val state = viewModel.uiState.first { !it.checking && it.healthy != null }
            if (state.healthy == false) {
                onServerDown()
            }
            break
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun OfflinePreview() {
    MiteveTheme {
        OfflineScreen(onHealthy = {}, onDownloads = {}, onServerDown = {})
    }
}
