package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.BackgroundBlack
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.presentation.navigation.ADMIN_DESTINATION
import app.miteve.presentation.navigation.AppDestination
import app.miteve.presentation.navigation.BOTTOM_BAR_DESTINATIONS
import app.miteve.presentation.navigation.PROFILE_DESTINATION
import kotlinx.coroutines.delay

/**
 * Rail lateral TV, réplica del Sidebar web (Fase B): fondo negro, pestañas
 * en el mismo orden y reglas que la bottom bar de phone + Admin si hay
 * autoridad, activo en [AccentRed]. Siempre visible y enfocable por D-pad
 * (orden: rail → contenido → rail); el foco inicial al entrar cae en la
 * pestaña activa una vez asentado el contenido.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MiteveRailTv(
    currentRoute: String?,
    isAdmin: Boolean,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = remember(isAdmin) {
        BOTTOM_BAR_DESTINATIONS + PROFILE_DESTINATION + if (isAdmin) {
            listOf(ADMIN_DESTINATION)
        } else {
            emptyList()
        }
    }
    val selectedFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(150)
        runCatching { selectedFocus.requestFocus() }
    }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(168.dp)
            .background(BackgroundBlack)
            .padding(
                start = TvDimens.safeAreaHorizontal,
                end = 12.dp,
                top = TvDimens.safeAreaVertical,
                bottom = TvDimens.safeAreaVertical,
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEach { destination ->
            RailItem(
                destination = destination,
                selected = isRailSelected(currentRoute, destination),
                focusRequester = selectedFocus,
                onNavigate = onNavigate,
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun RailItem(
    destination: AppDestination,
    selected: Boolean,
    focusRequester: FocusRequester,
    onNavigate: (String) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .then(if (selected) Modifier.focusRequester(focusRequester) else Modifier)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (focused) {
                    Modifier.shadow(
                        elevation = TvDimens.focusGlowElevation,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = OnBackgroundDark,
                        spotColor = OnBackgroundDark,
                    )
                } else {
                    Modifier
                },
            )
            .border(
                width = if (focused) TvDimens.focusBorderWidth else 0.dp,
                color = if (focused) OnBackgroundDark else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = { onNavigate(destination.route) },
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(width = 3.dp, height = 24.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(AccentRed),
            )
        }
        Icon(
            imageVector = destination.icon,
            contentDescription = null,
            tint = if (selected) OnBackgroundDark else Gray400,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) OnBackgroundDark else Gray400,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Misma regla de seleccionado que la bottom bar phone. */
private fun isRailSelected(currentRoute: String?, destination: AppDestination): Boolean {
    if (destination.route == PROFILE_DESTINATION.route) {
        return currentRoute == PROFILE_DESTINATION.route ||
            currentRoute?.startsWith("profile/") == true
    }
    return currentRoute == destination.route ||
        (currentRoute?.startsWith("content/") == true && destination.route == "home") ||
        (currentRoute?.startsWith("genre") == true && destination.route == "search")
}
