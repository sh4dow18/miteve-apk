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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.MaintenanceTextGray
import app.miteve.core.ui.tv.tvSafeArea

@Composable
fun MaintenanceTvScreen(
    onHealthy: () -> Unit,
    onDownloads: () -> Unit,
    viewModel: MaintenanceViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val downloadsFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        downloadsFocus.requestFocus()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .clipToBounds(),
    ) {
        MaintenanceGlow(diameter = 720.dp, modifier = Modifier.align(Alignment.Center))
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .tvSafeArea()
                .padding(vertical = 4.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MaintenanceLogo(height = 52.dp)
            Spacer(Modifier.height(12.dp))
            MaintenanceIconCircle(
                icon = Icons.Filled.Settings,
                circleSize = 68.dp,
                iconSize = 34.dp,
                elevation = 12.dp,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "En mantenimiento",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.75).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            MaintenanceDivider(width = 64.dp)
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Estamos mejorando tu experiencia. Volveremos pronto con novedades.",
                color = MaintenanceTextGray,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 440.dp),
            )
            Spacer(Modifier.height(20.dp))
            GradientPillButton(
                text = "Descargas offline",
                icon = Icons.Filled.Download,
                onClick = onDownloads,
                isTv = true,
                focusRequester = downloadsFocus,
            )
            TvTextAction(
                text = "Reintentar",
                onClick = { viewModel.check(onHealthy) },
                enabled = !state.checking,
                modifier = Modifier.padding(top = 2.dp),
            )
            if (state.healthy == false) {
                Text(
                    text = "El servicio sigue sin responder",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(12.dp))
            MaintenanceProgressBar(width = 256.dp, height = 4.dp)
            Spacer(Modifier.height(14.dp))
            MaintenanceStatusPill(
                text = "Trabajando en ello",
                dotSize = 8.dp,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                horizontalPadding = 16.dp,
                verticalPadding = 6.dp,
            )
        }
    }
}
