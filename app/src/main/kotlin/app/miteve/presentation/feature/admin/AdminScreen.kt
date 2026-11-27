package app.miteve.presentation.feature.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
fun AdminScreen(
    onNavigate: (String) -> Unit,
    viewModel: AdminViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AdminContent(state = state, onIntent = viewModel::onIntent)
}

@Composable
private fun AdminContent(
    state: AdminUiState,
    onIntent: (AdminIntent) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        Text(
            text = "Panel de Administración",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp),
        )
        ScrollableTabRow(
            selectedTabIndex = AdminTab.entries.indexOf(state.activeTab),
            edgePadding = 16.dp,
        ) {
            AdminTab.entries.forEach { tab ->
                Tab(
                    selected = tab == state.activeTab,
                    onClick = { onIntent(AdminIntent.Tab(tab)) },
                    text = { Text(text = tab.title) },
                )
            }
        }
        state.message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        when (state.activeTab) {
            AdminTab.CONTENT -> ContentTab(state = state, onIntent = onIntent)
            AdminTab.CONTAINERS -> NamesTab(
                items = state.containers,
                empty = "Sin contenedores",
                onAdd = { onIntent(AdminIntent.EditName("container", null, "")) },
                onEdit = { onIntent(AdminIntent.EditName("container", it.id, it.name)) },
            )
            AdminTab.GENRES -> NamesTab(
                items = state.genres,
                empty = "Sin géneros",
                onAdd = { onIntent(AdminIntent.EditName("genre", null, "")) },
                onEdit = { onIntent(AdminIntent.EditName("genre", it.id, it.name)) },
            )
            AdminTab.EPISODES -> EpisodesTab(state = state, onIntent = onIntent)
            AdminTab.BUGS -> BugsTab(state = state, onIntent = onIntent)
            AdminTab.SUGGESTED -> SuggestedTab(state = state, onIntent = onIntent)
            AdminTab.USERS -> LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.users.isEmpty()) {
                    item { MiteveEmpty(message = "Sin usuarios") }
                }
                items(state.users, key = { it.id }) { user ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = user.email, style = MaterialTheme.typography.titleMedium)
                            Text(text = "ID ${user.id}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            AdminTab.ROLES -> LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.roles, key = { it.id }) { role ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(text = role.name, modifier = Modifier.padding(12.dp))
                    }
                }
                if (state.privileges.isNotEmpty()) {
                    item {
                        Text(
                            text = "Privilegios",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(state.privileges, key = { "p-${it.id}" }) { priv ->
                        Text(
                            text = "• ${priv.name}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
            }
        }
    }
    if (state.showNameDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(AdminIntent.DismissDialog) },
            title = { Text(text = if (state.editingId == null) "Agregar" else "Editar") },
            text = {
                OutlinedTextField(
                    value = state.editingName,
                    onValueChange = { onIntent(AdminIntent.NameChange(it)) },
                    label = { Text(text = "Nombre") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = { onIntent(AdminIntent.SaveName) }) {
                    Text(text = "Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(AdminIntent.DismissDialog) }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
    if (state.showStatusDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(AdminIntent.DismissDialog) },
            title = { Text(text = "Cambiar estado") },
            text = {
                Column {
                    OutlinedTextField(
                        value = state.statusInput,
                        onValueChange = { onIntent(AdminIntent.StatusInput(it)) },
                        label = { Text(text = "ID de estado (según backend)") },
                        singleLine = true,
                    )
                    if (state.statusFor == "suggested") {
                        OutlinedTextField(
                            value = state.statusReason,
                            onValueChange = { onIntent(AdminIntent.StatusReason(it)) },
                            label = { Text(text = "Motivo (opcional)") },
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onIntent(AdminIntent.ConfirmStatus) }) {
                    Text(text = "Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(AdminIntent.DismissDialog) }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
    if (state.isLoading) {
        MiteveLoading()
    }
}

@Composable
private fun ContentTab(
    state: AdminUiState,
    onIntent: (AdminIntent) -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = state.contentQuery,
            onValueChange = { onIntent(AdminIntent.ContentSearch(it)) },
            label = { Text(text = "Buscar contenido") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp),
        ) {
            if (state.contentItems.isEmpty()) {
                item { MiteveEmpty(message = "Sin contenido") }
            }
            items(state.contentItems, key = { it.id }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                        Text(text = "${item.year} • ${item.type}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (state.contentTotalPages > 1) {
                item {
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onIntent(AdminIntent.ContentPage(state.contentPage - 1)) },
                            enabled = state.contentPage > 0,
                        ) {
                            Text(text = "‹")
                        }
                        Text(
                            text = "${state.contentPage + 1} / ${state.contentTotalPages}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        )
                        Button(
                            onClick = { onIntent(AdminIntent.ContentPage(state.contentPage + 1)) },
                            enabled = state.contentPage < state.contentTotalPages - 1,
                        ) {
                            Text(text = "›")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NamesTab(
    items: List<app.miteve.domain.model.AdminNamed>,
    empty: String,
    onAdd: () -> Unit,
    onEdit: (app.miteve.domain.model.AdminNamed) -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = onAdd) {
            Text(text = "Agregar")
        }
        if (items.isEmpty()) {
            MiteveEmpty(message = empty)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp),
            ) {
                items(items, key = { it.id }) { item ->
                    Card(
                        onClick = { onEdit(item) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = item.name, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EpisodesTab(
    state: AdminUiState,
    onIntent: (AdminIntent) -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = state.epQuery,
            onValueChange = { onIntent(AdminIntent.EpisodeSearch(it)) },
            label = { Text(text = "Buscar contenido (mín. 3)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyRowEpisodes(state = state, onIntent = onIntent, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun LazyRowEpisodes(
    state: AdminUiState,
    onIntent: (AdminIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(top = 8.dp),
    ) {
        items(state.epResults, key = { it.id }) { item ->
            FilterChip(
                selected = state.epContentId == item.id,
                onClick = { onIntent(AdminIntent.EpisodeSelect(item.id)) },
                label = { Text(text = item.title) },
            )
        }
        val seasons = state.epSeasons
        if (seasons.isNotEmpty()) {
            items(seasons, key = { it.id }) { season ->
                Text(
                    text = "T${season.seasonNumber} • ${season.episodes.size} episodios",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun BugsTab(
    state: AdminUiState,
    onIntent: (AdminIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.bugs.isEmpty()) {
            item { MiteveEmpty(message = "Sin reportes") }
        }
        items(state.bugs, key = { it.id }) { bug ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = bug.message, style = MaterialTheme.typography.titleMedium)
                    Text(text = "${bug.userEmail} • ${bug.status}", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = { onIntent(AdminIntent.OpenStatus("bug", bug.id)) },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(text = "Cambiar estado")
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestedTab(
    state: AdminUiState,
    onIntent: (AdminIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.suggested.isEmpty()) {
            item { MiteveEmpty(message = "Sin sugerencias") }
        }
        items(state.suggested, key = { it.id }) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = item.message, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${item.userEmail} • ${item.status} • TMDB ${item.tmdbId}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedButton(
                        onClick = { onIntent(AdminIntent.OpenStatus("suggested", item.id)) },
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Text(text = "Cambiar estado")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminContentPreview() {
    MiteveTheme {
        AdminContent(state = AdminUiState(isLoading = false), onIntent = {})
    }
}
