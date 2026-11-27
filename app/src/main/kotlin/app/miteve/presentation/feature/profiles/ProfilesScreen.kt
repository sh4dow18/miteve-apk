package app.miteve.presentation.feature.profiles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.miteve.core.ui.components.MiteveEmpty
import app.miteve.core.ui.components.MiteveError
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.theme.MiteveTheme

@Composable
fun ProfilesScreen(
    onDone: () -> Unit,
    viewModel: ProfilesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnDone by rememberUpdatedState(onDone)
    LaunchedEffect(viewModel) {
        viewModel.onSelected = { latestOnDone() }
    }
    ProfilesContent(state = state, onIntent = viewModel::onIntent)
}

@Composable
private fun ProfilesContent(
    state: ProfilesUiState,
    onIntent: (ProfilesIntent) -> Unit,
) {
    when {
        state.isLoading -> MiteveLoading()
        state.message != null && state.profiles.isEmpty() -> MiteveError(
            message = state.message,
            onRetry = { onIntent(ProfilesIntent.Retry) },
        )
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "¿Quién está viendo?",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 24.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(state.profiles, key = { it.id }) { profile ->
                    Card(
                        onClick = { onIntent(ProfilesIntent.Select(profile)) },
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (profile.avatar.isNullOrBlank()) {
                                Text(
                                    text = profile.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    modifier = Modifier.size(64.dp),
                                )
                            } else {
                                coil.compose.AsyncImage(
                                    model = profile.avatar,
                                    contentDescription = profile.name,
                                    modifier = Modifier.size(64.dp),
                                )
                            }
                            Text(text = profile.name)
                        }
                    }
                }
                item(key = "add") {
                    if (state.profiles.size < 5) {
                        Card(
                            onClick = { onIntent(ProfilesIntent.OpenDialog) },
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(text = "+", style = MaterialTheme.typography.headlineMedium)
                                Text(text = "Agregar")
                            }
                        }
                    }
                }
            }
            if (state.profiles.isEmpty()) {
                MiteveEmpty(message = "Sin perfiles")
            }
        }
    }
    if (state.showDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(ProfilesIntent.CloseDialog) },
            title = { Text(text = "Nuevo perfil") },
            text = {
                OutlinedTextField(
                    value = state.newName,
                    onValueChange = { onIntent(ProfilesIntent.NameChange(it)) },
                    label = { Text(text = "Nombre") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = { onIntent(ProfilesIntent.Create) }) {
                    Text(text = "Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(ProfilesIntent.CloseDialog) }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfilesContentPreview() {
    MiteveTheme {
        ProfilesContent(state = ProfilesUiState(isLoading = false), onIntent = {})
    }
}
