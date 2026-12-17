package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.PrimaryBlue
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.SurfaceDark
import app.miteve.presentation.navigation.AppDestination
import app.miteve.presentation.navigation.MORE_DESTINATION
import app.miteve.presentation.navigation.PROFILE_DESTINATION
import app.miteve.presentation.navigation.ROUTE_DOWNLOADS
import app.miteve.presentation.navigation.ROUTE_PROFILE_DETAIL
import app.miteve.presentation.navigation.SUGGEST_DESTINATION
import app.miteve.presentation.navigation.profileDetailRoute
import coil.compose.AsyncImage

/**
 * Mobile bottom bar: 4 frequent + fifth tab "+Más" that opens the bottom
 * sheet with the rest. Phase 1 aesthetic: no zoom, plan colors.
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
    // No background or pill: the active tab is marked only with icon and
    // bold red letters (the rest stays gray).
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceDark)
            .navigationBarsPadding()
            .height(84.dp),
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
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
            MiteveNavItem(
                destination = MORE_DESTINATION,
                selected = moreSelected,
                onClick = onMore,
            )
        }
    }
}

/**
 * Bottom sheet "+Más": Sugerir, Descargas, Perfil (history, if a profile is
 * active) and Cuenta, in that order. Session guards untouched in the nav graph.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiteveMoreSheet(
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit,
    profileId: String? = null,
    currentRoute: String? = null,
    profileName: String? = null,
    profileAvatarUrl: String? = null,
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
                val isProfileRow = profileId != null &&
                    destination.route == profileDetailRoute(profileId)
                // currentRoute is the NavGraph pattern ("profile/{profileId}");
                // the Perfil row uses the concrete route, so it is also compared
                // against the pattern to mark itself active on its page.
                val isCurrent = currentRoute == destination.route ||
                    (isProfileRow && currentRoute == ROUTE_PROFILE_DETAIL)
                MoreSheetRow(
                    destination = destination,
                    selected = isCurrent,
                    avatarName = if (isProfileRow) profileName else null,
                    avatarUrl = if (isProfileRow) profileAvatarUrl else null,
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
    selected: Boolean,
    avatarName: String? = null,
    avatarUrl: String? = null,
    onClick: () -> Unit,
) {
    val itemColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            // Active row: miteve blue background + white icon/text.
            .background(if (selected) PrimaryBlue else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        if (avatarName != null) {
            MoreSheetAvatar(
                name = avatarName,
                avatarUrl = avatarUrl,
            )
        } else {
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
                tint = itemColor,
                modifier = Modifier.size(24.dp),
            )
        }
        Column {
            Text(
                text = destination.label,
                style = MaterialTheme.typography.titleMedium,
                color = itemColor,
            )
        }
    }
}

@Composable
private fun MoreSheetAvatar(
    name: String,
    avatarUrl: String?,
) {
    // Current profile avatar: circle with brand red background (image or initials).
    if (!avatarUrl.isNullOrBlank()) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(AccentRed),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(AccentRed),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name.split(" ").take(2)
                    .map { it.firstOrNull()?.uppercase() ?: "" }
                    .joinToString(""),
                style = MaterialTheme.typography.labelSmall,
                color = OnBackgroundDark,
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
    // Active: miteve blue icon and letters, bold label. No background.
    val tint = if (selected) PrimaryBlue else Gray400
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(horizontal = 4.dp)
            .semantics { this.selected = selected }
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(52.dp),
        ) {
            Icon(
                imageVector = destination.icon,
                contentDescription = destination.label,
                tint = tint,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = destination.label,
            color = tint,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            ),
        )
    }
}
