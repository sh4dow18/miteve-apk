package app.miteve.presentation.feature.appinfo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.theme.MiteveTheme

@Composable
fun AppInfoScreen(
    viewModel: AppInfoViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AppInfoContent(state = state)
}

@Composable
private fun AppInfoContent(state: AppInfoUiState) {
    val context = androidx.compose.ui.platform.LocalContext.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        item {
            Text(text = state.name, style = MaterialTheme.typography.headlineLarge)
            Text(text = "Versión ${state.version} • ${state.lastUpdate}", style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(state.githubUrl)))
                    } catch (_: Exception) {
                    }
                },
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text(text = "Ver cambios en GitHub")
            }
        }
        item {
            Card(modifier = Modifier.padding(top = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Descripción General", style = MaterialTheme.typography.titleLarge)
                    Text(text = state.description, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        item {
            Card(modifier = Modifier.padding(top = 12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Público Dirigido", style = MaterialTheme.typography.titleLarge)
                    Text(text = state.audience, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        item {
            Card(modifier = Modifier.padding(top = 12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Problema que Resuelve", style = MaterialTheme.typography.titleLarge)
                    Text(text = state.problem, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        item {
            Card(modifier = Modifier.padding(top = 12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Beneficio Principal", style = MaterialTheme.typography.titleLarge)
                    Text(text = state.benefit, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        item {
            Card(modifier = Modifier.padding(top = 12.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Tecnologías", style = MaterialTheme.typography.titleLarge)
                    Text(text = "Frontend: ${state.frontend.joinToString(", ")}", modifier = Modifier.padding(top = 8.dp))
                    Text(text = "Backend: ${state.backend.joinToString(", ")}")
                    Text(text = "Despliegue: ${state.deployment.joinToString(", ")}")
                }
            }
        }
        item {
            Text(
                text = "Licencia: ${state.license} • Código abierto",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppInfoContentPreview() {
    MiteveTheme {
        AppInfoContent(state = AppInfoUiState())
    }
}
