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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.MaintenanceTextGray
import app.miteve.core.ui.theme.MiteveTheme

@Composable
fun MaintenanceScreen(
    onHealthy: () -> Unit,
    onDownloads: () -> Unit,
    viewModel: MaintenanceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .clipToBounds(),
    ) {
        MaintenanceGlow(diameter = 600.dp, modifier = Modifier.align(Alignment.Center))
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .widthIn(max = 448.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MaintenanceLogo(height = 64.dp)
            Spacer(Modifier.height(32.dp))
            MaintenanceIconCircle(
                icon = Icons.Filled.Settings,
                circleSize = 80.dp,
                iconSize = 40.dp,
                elevation = 16.dp,
            )
            Spacer(Modifier.height(32.dp))
            Text(
                text = "En mantenimiento",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.75).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            MaintenanceDivider(width = 48.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Estamos mejorando tu experiencia. Volveremos pronto con novedades.",
                color = MaintenanceTextGray,
                fontSize = 16.sp,
                lineHeight = 26.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 384.dp),
            )
            Spacer(Modifier.height(32.dp))
            GradientPillButton(
                text = "Descargas offline",
                icon = Icons.Filled.Download,
                onClick = onDownloads,
            )
            TextButton(
                onClick = { viewModel.check(onHealthy) },
                enabled = !state.checking,
            ) {
                Text(
                    text = "Reintentar",
                    color = MaintenanceTextGray.copy(alpha = if (state.checking) 0.5f else 1f),
                    fontSize = 13.sp,
                )
            }
            if (state.healthy == false) {
                Text(
                    text = "El servicio sigue sin responder",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(24.dp))
            MaintenanceProgressBar(width = 192.dp, height = 4.dp)
            Spacer(Modifier.height(32.dp))
            MaintenanceStatusPill(
                text = "Trabajando en ello",
                dotSize = 8.dp,
                fontSize = 11.sp,
                letterSpacing = 1.1.sp,
                horizontalPadding = 16.dp,
                verticalPadding = 8.dp,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF141414)
@Composable
private fun MaintenancePreview() {
    MiteveTheme {
        MaintenanceScreen(onHealthy = {}, onDownloads = {})
    }
}
