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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import app.miteve.core.ui.components.MiteveEmptyTv
import app.miteve.core.ui.components.MiteveErrorTv
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SearchFieldBackground
import app.miteve.core.ui.theme.TvDimens
import app.miteve.core.ui.tv.tvSafeArea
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
    val focusRequester = remember { FocusRequester() }
    val loadError = state.message
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    when {
        state.isLoading -> MiteveLoadingTv()
        loadError != null && state.history.isEmpty() && state.profileName == null ->
            MiteveErrorTv(
                message = loadError,
                onRetry = { viewModel.onIntent(ProfileDetailIntent.Retry) },
                focusRequester = focusRequester,
            )
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .tvSafeArea()
                .focusRequester(focusRequester),
        ) {
            item(key = "header") {
                Column {
                    Text(
                        text = "Perfil",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnBackgroundDark,
                    )
                    Text(
                        text = state.profileName ?: "Perfil",
                        style = MaterialTheme.typography.titleLarge,
                        color = OnBackgroundDark,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    if (state.isCurrentProfile) {
                        Text(
                            text = "Perfil seleccionado actualmente",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBackgroundDark,
                        )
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
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnBackgroundDark,
                    modifier = Modifier.padding(vertical = TvDimens.sectionTitleVertical),
                )
            }
            if (state.history.isEmpty()) {
                item(key = "history-empty") {
                    MiteveEmptyTv(message = "No hay contenido en el historial.")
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
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnBackgroundDark,
                                )
                                val caption = buildString {
                                    append(if (entry.viewCount == 1) "1 vez" else "${entry.viewCount} veces")
                                    formatHistoryDate(entry.viewedAt).takeIf { it.isNotBlank() }?.let {
                                        append(" • $it")
                                    }
                                }
                                Text(
                                    text = caption,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnBackgroundDark,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
