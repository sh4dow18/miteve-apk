package app.miteve.presentation.feature.update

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
import androidx.compose.material.icons.filled.SystemUpdate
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.MaintenanceTextGray
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.presentation.feature.maintenance.GradientPillButton
import app.miteve.presentation.feature.maintenance.MaintenanceDivider
import app.miteve.presentation.feature.maintenance.MaintenanceGlow
import app.miteve.presentation.feature.maintenance.MaintenanceIconCircle
import app.miteve.presentation.feature.maintenance.MaintenanceLogo
import app.miteve.presentation.feature.maintenance.TvTextAction

@Composable
fun UpdateTvScreen(
    viewModel: UpdateViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val update = state.update ?: return
    val downloadFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        downloadFocus.requestFocus()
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
                icon = Icons.Filled.SystemUpdate,
                circleSize = 112.dp,
                iconSize = 56.dp,
                elevation = 20.dp,
            )
            Spacer(Modifier.height(40.dp))
            Text(
                text = "Actualización disponible",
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
                text = "Versión ${update.version} disponible",
                color = MaintenanceTextGray,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 440.dp),
            )
            if (update.notes.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = update.notes,
                    color = MaintenanceTextGray,
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 480.dp),
                )
            }
            Spacer(Modifier.height(40.dp))
            GradientPillButton(
                text = updateButtonText(state),
                icon = Icons.Filled.Download,
                onClick = { viewModel.onIntent(UpdateIntent.DownloadAndInstall) },
                isTv = true,
                focusRequester = downloadFocus,
            )
            if (state.error != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = state.error.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 440.dp),
                )
                TvTextAction(
                    text = "Reintentar",
                    onClick = { viewModel.onIntent(UpdateIntent.Retry) },
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Spacer(Modifier.height(28.dp))
            UpdateProgressBar(
                progress = when {
                    state.downloading -> state.progress / 100f
                    state.downloaded -> 1f
                    else -> null
                },
                width = 256.dp,
                height = 6.dp,
            )
        }
    }
}
