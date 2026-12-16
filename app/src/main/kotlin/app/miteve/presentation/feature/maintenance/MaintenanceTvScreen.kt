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
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MaintenanceLogo(height = 88.dp)
            Spacer(Modifier.height(40.dp))
            MaintenanceIconCircle(
                icon = Icons.Filled.Settings,
                circleSize = 112.dp,
                iconSize = 56.dp,
                elevation = 20.dp,
            )
            Spacer(Modifier.height(40.dp))
            Text(
                text = "En mantenimiento",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            MaintenanceDivider(width = 64.dp)
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Estamos mejorando tu experiencia. Volveremos pronto con novedades.",
                color = MaintenanceTextGray,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 440.dp),
            )
            Spacer(Modifier.height(40.dp))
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
                modifier = Modifier.padding(top = 8.dp),
            )
            if (state.healthy == false) {
                Text(
                    text = "El servicio sigue sin responder",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(28.dp))
            MaintenanceProgressBar(width = 256.dp, height = 6.dp)
            Spacer(Modifier.height(36.dp))
            MaintenanceStatusPill(
                text = "Trabajando en ello",
                dotSize = 10.dp,
                fontSize = 14.sp,
                letterSpacing = 1.4.sp,
                horizontalPadding = 20.dp,
                verticalPadding = 10.dp,
            )
        }
    }
}
