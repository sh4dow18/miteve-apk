package app.miteve.presentation.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.miteve.presentation.navigation.AppDestination
import app.miteve.presentation.navigation.PROFILE_DESTINATION

@Composable
fun MiteveBottomBar(
    destinations: List<AppDestination>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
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
                onClick = {
                    onNavigate(destination.route)
                },
            )
        }
        val profileSelected = currentRoute == PROFILE_DESTINATION.route ||
            currentRoute?.startsWith("profile/") == true
        MiteveNavItem(
            destination = PROFILE_DESTINATION,
            selected = profileSelected,
            onClick = { onNavigate(PROFILE_DESTINATION.route) },
        )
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
