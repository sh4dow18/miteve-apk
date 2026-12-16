package app.miteve.presentation.feature.update

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import app.miteve.core.ui.theme.MaintenanceTrack
import app.miteve.core.ui.theme.PrimaryBlue

/** Determinate when [progress] (0..1) is known, indeterminate otherwise. */
@Composable
internal fun UpdateProgressBar(
    progress: Float?,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val barModifier = modifier
        .width(width)
        .height(height)
    if (progress != null) {
        val clamped = progress.coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { clamped },
            modifier = barModifier,
            color = PrimaryBlue,
            trackColor = MaintenanceTrack,
        )
    } else {
        LinearProgressIndicator(
            modifier = barModifier,
            color = PrimaryBlue,
            trackColor = MaintenanceTrack,
        )
    }
}
