package app.miteve.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.miteve.presentation.navigation.AppDestination
import app.miteve.presentation.navigation.MORE_DESTINATION
import app.miteve.presentation.navigation.PROFILE_DESTINATION
import app.miteve.presentation.navigation.ROUTE_DOWNLOADS
import app.miteve.presentation.navigation.SUGGEST_DESTINATION
import app.miteve.presentation.navigation.profileDetailRoute

/**
 * Bottom bar móvil: 4 frecuentes + quinto tab "+Más" que abre la hoja
 * inferior con el resto. Estética Fase 1: sin zoom, colores del plan.
 */
@Composable
fun MiteveBottomBar(
    destinations: List<AppDestination>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    moreSelected: Boolean,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
    ) {
        destinations.forEach { destination ->
            val selected = currentRoute == destination.route ||
                (currentRoute?.startsWith("content/") == true && destination.route == "home") ||
                (currentRoute?.startsWith("genre") == true && destination.route == "search")
            MiteveNavItem(
                destination = destination,
                selected = selected,
                onClick = { onNavigate(destination.route) },
            )
        }
        NavigationBarItem(
            selected = moreSelected,
            onClick = onMore,
            icon = {
                Icon(
                    imageVector = MORE_DESTINATION.icon,
                    contentDescription = MORE_DESTINATION.label,
                )
            },
            label = { Text(text = MORE_DESTINATION.label) },
        )
    }
}

/**
 * Hoja inferior "+Más": Sugerir, Descargas, Perfil (historial, si hay perfil
 * activo) y Cuenta, en ese orden. Guards de sesión intactos en el nav graph.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiteveMoreSheet(
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit,
    profileId: String? = null,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val destinations = buildList {
        add(SUGGEST_DESTINATION)
        add(
            AppDestination(
                route = ROUTE_DOWNLOADS,
                label = "Descargas",
                icon = Icons.Filled.Download,
                requiresAuth = true,
            ),
        )
        if (profileId != null) {
            add(
                AppDestination(
                    route = profileDetailRoute(profileId),
                    label = "Perfil",
                    icon = Icons.Filled.History,
                ),
            )
        }
        add(PROFILE_DESTINATION)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
    ) {
        Text(
            text = "Más",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(destinations, key = { it.route }) { destination ->
                MoreSheetRow(
                    destination = destination,
                    onClick = {
                        onNavigate(destination.route)
                        onDismiss()
                    },
                )
            }
        }
    }
}

@Composable
private fun MoreSheetRow(
    destination: AppDestination,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp),
        )
        Column {
            Text(
                text = destination.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun RowScope.MiteveNavItem(
    destination: AppDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = destination.icon,
                contentDescription = destination.label,
            )
        },
        label = {
            Text(text = destination.label)
        },
    )
}
