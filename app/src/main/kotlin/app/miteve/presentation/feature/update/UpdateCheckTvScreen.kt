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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.MaintenanceTextGray
import app.miteve.core.ui.tv.tvSafeArea
import app.miteve.domain.model.UpdateCheckResult
import app.miteve.presentation.feature.maintenance.GradientPillButton
import app.miteve.presentation.feature.maintenance.MaintenanceDivider
import app.miteve.presentation.feature.maintenance.MaintenanceGlow
import app.miteve.presentation.feature.maintenance.MaintenanceIconCircle
import app.miteve.presentation.feature.maintenance.MaintenanceLogo
import app.miteve.presentation.feature.maintenance.MaintenanceStatusPill
import app.miteve.presentation.feature.maintenance.TvTextAction

@Composable
fun UpdateCheckTvScreen(
    update: UpdateCheckResult.UpdateAvailable,
    updateState: UpdateUiState,
    onIntent: (UpdateIntent) -> Unit,
) {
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
                .padding(vertical = 4.dp)
                .widthIn(max = 720.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MaintenanceLogo(height = 52.dp)
            Spacer(Modifier.height(12.dp))
            MaintenanceIconCircle(
                icon = Icons.Filled.SystemUpdate,
                circleSize = 68.dp,
                iconSize = 34.dp,
                elevation = 12.dp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Actualización disponible",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.75).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            MaintenanceDivider(width = 64.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Versión ${update.version} disponible",
                color = MaintenanceTextGray,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 560.dp),
            )
            if (update.notes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = update.notes,
                    color = MaintenanceTextGray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 560.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            GradientPillButton(
                text = updateButtonText(updateState),
                icon = Icons.Filled.Download,
                onClick = { onIntent(UpdateIntent.DownloadAndInstall) },
                isTv = true,
                focusRequester = downloadFocus,
            )
            if (updateState.error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = updateState.error.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 560.dp),
                )
                TvTextAction(
                    text = "Reintentar",
                    onClick = { onIntent(UpdateIntent.Retry) },
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            if (updateState.downloading || updateState.downloaded) {
                Spacer(Modifier.height(14.dp))
                UpdateProgressBar(
                    progress = when {
                        updateState.downloading -> updateState.progress / 100f
                        updateState.downloaded -> 1f
                        else -> null
                    },
                    width = 560.dp,
                    height = 4.dp,
                )
            }
            Spacer(Modifier.height(12.dp))
            MaintenanceStatusPill(
                text = updateStatusPillText(updateState),
                dotSize = 8.dp,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                horizontalPadding = 16.dp,
                verticalPadding = 6.dp,
            )
        }
    }
}
