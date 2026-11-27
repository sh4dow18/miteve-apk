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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveDimens
import app.miteve.domain.model.HistoryEntry
import app.miteve.presentation.navigation.detailRoute
import coil.compose.AsyncImage

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfileDetailTvScreen(
    onNavigate: (String) -> Unit,
    viewModel: ProfileDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    val loadError = state.message
    when {
        state.isLoading -> MiteveLoading()
        loadError != null && state.history.isEmpty() && state.profileName == null ->
            MiteveError(message = loadError, onRetry = { viewModel.onIntent(ProfileDetailIntent.Retry) })
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = MiteveDimens.OverscanHorizontalTv,
                    vertical = MiteveDimens.OverscanVerticalTv,
                ),
        ) {
            item(key = "header") {
                Column {
                    Text(text = "Perfil", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = state.profileName ?: "Perfil",
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    if (state.isCurrentProfile) {
                        Text(text = "Perfil seleccionado actualmente")
                        if (!editing) {
                            Button(
                                onClick = {
                                    viewModel.onIntent(ProfileDetailIntent.EditName)
                                    editing = true
                                },
                                modifier = Modifier.padding(top = 8.dp),
                            ) {
                                Text(text = "Editar nombre")
                            }
                        } else {
                            androidx.compose.material3.OutlinedTextField(
                                value = state.nameDraft,
                                onValueChange = { viewModel.onIntent(ProfileDetailIntent.NameChange(it)) },
                                label = { androidx.compose.material3.Text(text = "Nombre del perfil") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.onIntent(ProfileDetailIntent.SaveName)
                                        editing = false
                                    },
                                ) {
                                    Text(text = if (state.savingName) "Guardando…" else "Guardar")
                                }
                                OutlinedButton(
                                    onClick = {
                                        viewModel.onIntent(ProfileDetailIntent.DismissDialog)
                                        editing = false
                                    },
                                ) {
                                    Text(text = "Cancelar")
                                }
                            }
                        }
                    }
                    state.message?.let {
                        Text(text = it, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            item(key = "history-title") {
                Text(
                    text = "Historial de visualización (${state.history.size})",
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            if (state.history.isEmpty()) {
                item(key = "history-empty") {
                    MiteveEmpty(message = "No hay contenido en el historial.")
                }
            } else {
                items(state.history, key = { it.id }) { entry ->
                    Card(
                        onClick = { onNavigate(detailRoute(entry.contentId)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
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
                                modifier = Modifier.size(120.dp, 160.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = entry.title)
                                val caption = buildString {
                                    append(if (entry.viewCount == 1) "1 vez" else "${entry.viewCount} veces")
                                    formatHistoryDate(entry.viewedAt).takeIf { it.isNotBlank() }?.let {
                                        append(" • $it")
                                    }
                                }
                                Text(text = caption)
                            }
                        }
                    }
                }
            }
        }
    }
}
