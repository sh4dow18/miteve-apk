package app.miteve.presentation.feature.profiledetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveTheme
import app.miteve.domain.model.HistoryEntry
import app.miteve.presentation.navigation.detailRoute
import coil.compose.AsyncImage

@Composable
fun ProfileDetailScreen(
    onNavigate: (String) -> Unit,
    viewModel: ProfileDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileDetailContent(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenDetail = { onNavigate(detailRoute(it)) },
    )
}

@Composable
private fun ProfileDetailContent(
    state: ProfileDetailUiState,
    onIntent: (ProfileDetailIntent) -> Unit,
    onOpenDetail: (String) -> Unit,
) {
    when {
        state.isLoading -> MiteveLoading()
        state.message != null && state.history.isEmpty() && state.profileName == null ->
            MiteveError(message = state.message, onRetry = { onIntent(ProfileDetailIntent.Retry) })
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "header") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Perfil", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = state.profileName ?: "Perfil",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    if (state.isCurrentProfile) {
                        Text(
                            text = "Perfil seleccionado actualmente",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedButton(
                            onClick = { onIntent(ProfileDetailIntent.EditName) },
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            Text(text = "Editar nombre")
                        }
                    }
                    state.message?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
            item(key = "history-title") {
                Text(
                    text = "Historial de visualización (${state.history.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            if (state.history.isEmpty()) {
                item(key = "history-empty") {
                    MiteveEmpty(message = "No hay contenido en el historial.")
                }
            } else {
                items(state.history, key = { it.id }) { entry ->
                    HistoryCard(
                        entry = entry,
                        onClick = { onOpenDetail(entry.contentId) },
                    )
                }
            }
        }
    }
    if (state.showNameDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(ProfileDetailIntent.DismissDialog) },
            title = { Text(text = "Editar nombre") },
            text = {
                OutlinedTextField(
                    value = state.nameDraft,
                    onValueChange = { onIntent(ProfileDetailIntent.NameChange(it)) },
                    label = { Text(text = "Nombre del perfil") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = { onIntent(ProfileDetailIntent.SaveName) },
                    enabled = !state.savingName,
                ) {
                    Text(text = if (state.savingName) "Guardando…" else "Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(ProfileDetailIntent.DismissDialog) }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
}

@Composable
private fun HistoryCard(
    entry: HistoryEntry,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = entry.cover,
                contentDescription = entry.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(72.dp, 108.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = entry.title, style = MaterialTheme.typography.titleMedium)
                val caption = buildString {
                    append(if (entry.viewCount == 1) "1 vez" else "${entry.viewCount} veces")
                    formatHistoryDate(entry.viewedAt).takeIf { it.isNotBlank() }?.let {
                        append(" • $it")
                    }
                }
                Text(text = caption, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileDetailPreview() {
    MiteveTheme {
        ProfileDetailContent(
            state = ProfileDetailUiState(
                isLoading = false,
                profileName = "Ana",
                isCurrentProfile = true,
                history = listOf(
                    HistoryEntry(id = 1, contentId = "c1", title = "Dune", viewCount = 3, viewedAt = "2026-11-20T10:00:00Z"),
                ),
            ),
            onIntent = {},
            onOpenDetail = {},
        )
    }
}
