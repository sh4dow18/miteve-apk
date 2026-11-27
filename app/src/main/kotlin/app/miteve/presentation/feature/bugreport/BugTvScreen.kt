package app.miteve.presentation.feature.bugreport

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.MiteveDimens

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun BugTvScreen(
    viewModel: BugViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = MiteveDimens.OverscanHorizontalTv,
                vertical = MiteveDimens.OverscanVerticalTv,
            ),
    ) {
        Text(text = "Reportar un Bug")
        if (state.sent) {
            Text(text = "Reporte enviado. ¡Gracias!")
            OutlinedButton(onClick = { viewModel.onIntent(BugIntent.Reset) }) {
                Text(text = "Enviar otro")
            }
        } else {
            androidx.compose.material3.OutlinedTextField(
                value = state.message,
                onValueChange = { viewModel.onIntent(BugIntent.Message(it.take(2000))) },
                label = { androidx.compose.material3.Text(text = "Descripción") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )
            state.error?.let { Text(text = it) }
            Button(
                onClick = { viewModel.onIntent(BugIntent.Submit) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) {
                Text(text = "Enviar reporte")
            }
        }
    }
}
