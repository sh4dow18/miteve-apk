package app.miteve.presentation.feature.profiles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text as PhoneText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Button
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import coil.compose.AsyncImage

/**
 * Espejo TV de [ProfilesScreen]: mismo orden (título, perfiles + tarjeta de
 * crear, vacío) y mismos textos. La cuadrícula pasa a fila (D-pad) y el
 * diálogo de alta a sección inline (en TV no hay patrón de diálogo).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfilesTvScreen(
    onDone: () -> Unit,
    viewModel: ProfilesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val errorMessage = state.message
    val latestOnDone by rememberUpdatedState(onDone)
    LaunchedEffect(viewModel) {
        viewModel.onSelected = { latestOnDone() }
    }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    when {
        state.isLoading -> MiteveLoadingTv()
        errorMessage != null && state.profiles.isEmpty() -> MiteveErrorTv(
            message = errorMessage,
            onRetry = { viewModel.onIntent(ProfilesIntent.Retry) },
            focusRequester = focusRequester,
        )
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .focusRequester(focusRequester),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "¿Quién está viendo?",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 24.dp),
            )
            if (state.profiles.isEmpty()) {
                MiteveEmptyTv(message = "Sin perfiles")
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                ) {
                    items(state.profiles, key = { it.id }) { profile ->
                        Card(
                            onClick = { viewModel.onIntent(ProfilesIntent.Select(profile)) },
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                if (profile.avatar.isNullOrBlank()) {
                                    Box(
                                        modifier = Modifier.size(80.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = profile.name.take(2).uppercase(),
                                            style = MaterialTheme.typography.headlineMedium,
                                        )
                                    }
                                } else {
                                    AsyncImage(
                                        model = profile.avatar,
                                        contentDescription = profile.name,
                                        modifier = Modifier.size(80.dp),
                                    )
                                }
                                Text(
                                    text = profile.name,
                                    modifier = Modifier.padding(top = 8.dp),
                                )
                            }
                        }
                    }
                    if (state.profiles.size < 5) {
                        item(key = "add") {
                            Card(
                                onClick = { viewModel.onIntent(ProfilesIntent.OpenDialog) },
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier.size(80.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "+",
                                            style = MaterialTheme.typography.headlineMedium,
                                        )
                                    }
                                    Text(
                                        text = "Agregar",
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (state.showDialog) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 24.dp),
                ) {
                    Text(
                        text = "Nuevo perfil",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    OutlinedTextField(
                        value = state.newName,
                        onValueChange = { viewModel.onIntent(ProfilesIntent.NameChange(it)) },
                        label = { PhoneText(text = "Nombre") },
                        singleLine = true,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Button(onClick = { viewModel.onIntent(ProfilesIntent.Create) }) {
                            Text(text = "Crear")
                        }
                        OutlinedButton(onClick = { viewModel.onIntent(ProfilesIntent.CloseDialog) }) {
                            Text(text = "Cancelar")
                        }
                    }
                }
            }
        }
    }
}
