package app.miteve.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.FilterChip
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.TvDimens
import app.miteve.presentation.navigation.AppDestination
import app.miteve.presentation.navigation.BOTTOM_BAR_DESTINATIONS
import app.miteve.presentation.navigation.PROFILE_DESTINATION

/**
 * Navegación global TV (Fase 4): equivalente a la bottom bar de phone con las
 * mismas pestañas y el mismo orden (Inicio, Películas, Series, Buscar,
 * Descargas, Cuenta). Chips enfocables por D-pad con estado seleccionado
 * claro; el foco inicial queda en el contenido (cada pantalla lo pide).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MiteveNavBarTv(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = BOTTOM_BAR_DESTINATIONS + PROFILE_DESTINATION
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = TvDimens.safeAreaHorizontal,
                vertical = 12.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { destination ->
            FilterChip(
                selected = isTabSelected(currentRoute, destination),
                onClick = { onNavigate(destination.route) },
            ) {
                Icon(
                    imageVector = destination.icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = destination.label,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

/** Misma regla de seleccionado que [MiteveBottomBar]: el detalle marca Inicio,
 * género marca Buscar y las rutas profile/ marcan Cuenta. */
private fun isTabSelected(currentRoute: String?, destination: AppDestination): Boolean {
    if (destination.route == PROFILE_DESTINATION.route) {
        return currentRoute == PROFILE_DESTINATION.route ||
            currentRoute?.startsWith("profile/") == true
    }
    return currentRoute == destination.route ||
        (currentRoute?.startsWith("content/") == true && destination.route == "home") ||
        (currentRoute?.startsWith("genre") == true && destination.route == "search")
}
