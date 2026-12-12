package app.miteve.presentation.feature.profiles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.OutlinedButton
import androidx.tv.material3.OutlinedButtonDefaults
import androidx.tv.material3.Text
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
import coil.compose.AsyncImage

/**
 * Espejo web de profile/switch: título, grid de avatares navegable por filas
 * con tarjeta de Agregar y alta inline (sin modal en TV). Mismos textos e
 * intents que phone.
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
        ) {
            Text(
                text = "¿Quién está viendo?",
                style = MaterialTheme.typography.headlineMedium,
                color = OnBackgroundDark,
                modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
            )
            if (state.profiles.isEmpty()) {
                MiteveEmptyTv(message = "Sin perfiles")
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                horizontalArrangement = Arrangement.spacedBy(TvDimens.cardSpacing),
                contentPadding = PaddingValues(bottom = TvDimens.cardSpacing),
                modifier = Modifier.weight(1f, fill = false),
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
                                            color = OnBackgroundDark,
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
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnBackgroundDark,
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
                                            color = OnBackgroundDark,
                                        )
                                    }
                                    Text(
                                        text = "Agregar",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnBackgroundDark,
                                        modifier = Modifier.padding(top = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            if (state.showDialog) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 12.dp),
                ) {
                    Text(
                        text = "Nuevo perfil",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnBackgroundDark,
                    )
                    OutlinedTextField(
                        value = state.newName,
                        onValueChange = { viewModel.onIntent(ProfilesIntent.NameChange(it)) },
                        label = { PhoneText(text = "Nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SearchFieldBackground,
                            unfocusedContainerColor = SearchFieldBackground,
                            focusedBorderColor = AccentRed,
                            unfocusedBorderColor = AccentRed.copy(alpha = 0.6f),
                            focusedTextColor = OnBackgroundDark,
                            unfocusedTextColor = OnBackgroundDark,
                            cursorColor = OnBackgroundDark,
                            focusedLabelColor = Gray400,
                            unfocusedLabelColor = Gray400,
                        ),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Button(
                            onClick = { viewModel.onIntent(ProfilesIntent.Create) },
                            colors = ButtonDefaults.colors(
                                containerColor = AccentRed,
                                contentColor = OnBackgroundDark,
                                focusedContainerColor = OnBackgroundDark,
                                focusedContentColor = BackgroundDark,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier.heightIn(min = 52.dp),
                        ) {
                            Text(
                                text = "Crear",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        OutlinedButton(
                            onClick = { viewModel.onIntent(ProfilesIntent.CloseDialog) },
                            colors = OutlinedButtonDefaults.colors(
                                contentColor = OnBackgroundDark,
                                focusedContentColor = BackgroundDark,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier.heightIn(min = 52.dp),
                        ) {
                            Text(
                                text = "Cancelar",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
