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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.MaintenanceTextGray
import app.miteve.core.ui.tv.tvSafeArea

@Composable
fun OfflineTvScreen(
    onHealthy: () -> Unit,
    onDownloads: () -> Unit,
    onServerDown: () -> Unit,
    viewModel: MaintenanceViewModel = hiltViewModel(),
) {
    val downloadsFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        downloadsFocus.requestFocus()
    }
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
        MaintenanceGlow(diameter = 720.dp, modifier = Modifier.align(Alignment.Center))
        MaintenanceLogo(
            height = 64.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp),
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .tvSafeArea()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MaintenanceIconCircle(
                icon = Icons.Filled.SignalWifiOff,
                circleSize = 112.dp,
                iconSize = 56.dp,
                elevation = 20.dp,
            )
            Spacer(Modifier.height(32.dp))
            Text(
                text = "Sin conexión",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            MaintenanceDivider(width = 64.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = "No tienes conexión a internet. Puedes seguir disfrutando del " +
                    "contenido que descargaste para ver offline.",
                color = MaintenanceTextGray,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 440.dp),
            )
            Spacer(Modifier.height(40.dp))
            GradientPillButton(
                text = "Ir a Descargas offline",
                icon = Icons.Filled.Download,
                onClick = onDownloads,
                isTv = true,
                focusRequester = downloadsFocus,
            )
            Spacer(Modifier.height(40.dp))
            MaintenanceStatusPill(
                text = "Modo offline activo",
                dotSize = 10.dp,
                fontSize = 14.sp,
                letterSpacing = 2.1.sp,
                horizontalPadding = 20.dp,
                verticalPadding = 10.dp,
            )
        }
    }
}
