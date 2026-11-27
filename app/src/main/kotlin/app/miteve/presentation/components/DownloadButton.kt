package app.miteve.presentation.components

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DownloadButton(
    state: String,
    progress: Int,
    onDownload: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onPause: () -> Unit = {},
    onResume: () -> Unit = {},
) {
    when (state) {
        "DONE" -> OutlinedButton(onClick = onRemove, modifier = modifier) {
            Text(text = if (compact) "✓" else "Descargado ✓")
        }
        "DOWNLOADING", "QUEUED" -> OutlinedButton(onClick = onPause, modifier = modifier) {
            Text(text = if (compact) "$progress% II" else "Descargando $progress% II")
        }
        "PAUSED" -> Button(onClick = onResume, modifier = modifier) {
            Text(text = if (compact) "▶ $progress%" else "Reanudar $progress%")
        }
        "FAILED" -> Button(onClick = onDownload, modifier = modifier) {
            Text(text = if (compact) "↻" else "Reintentar")
        }
        else -> Button(onClick = onDownload, modifier = modifier) {
            Text(text = if (compact) "↓" else "Descargar")
        }
    }
}
