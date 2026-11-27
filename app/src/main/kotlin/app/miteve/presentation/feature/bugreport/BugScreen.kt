package app.miteve.presentation.feature.bugreport

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.MiteveTheme

@Composable
fun BugScreen(
    viewModel: BugViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BugContent(state = state, onIntent = viewModel::onIntent)
}

@Composable
private fun BugContent(
    state: BugUiState,
    onIntent: (BugIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(text = "Reportar un Bug", style = MaterialTheme.typography.headlineSmall)
        Text(text = "Cuéntanos qué pasó y lo revisaremos", style = MaterialTheme.typography.bodyMedium)
        if (state.sent) {
            Text(text = "Reporte enviado. ¡Gracias!", modifier = Modifier.padding(top = 24.dp))
            TextButton(onClick = { onIntent(BugIntent.Reset) }) {
                Text(text = "Enviar otro reporte")
            }
        } else {
            OutlinedTextField(
                value = state.message,
                onValueChange = { onIntent(BugIntent.Message(it.take(2000))) },
                label = { Text(text = "Descripción (mínimo 10 caracteres)") },
                minLines = 6,
                maxLines = 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )
            Text(text = "${state.message.length} / 2000", style = MaterialTheme.typography.bodySmall)
            state.error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { onIntent(BugIntent.Submit) },
                enabled = !state.sending && state.message.trim().length >= 10,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            ) {
                Text(text = if (state.sending) "Enviando…" else "Enviar reporte")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BugContentPreview() {
    MiteveTheme {
        BugContent(state = BugUiState(), onIntent = {})
    }
}
