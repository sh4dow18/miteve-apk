package app.miteve.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import app.miteve.R
import app.miteve.core.ui.theme.AccentRed
import app.miteve.core.ui.theme.AccentRedDark
import app.miteve.core.ui.theme.BackgroundBlack
import app.miteve.core.ui.theme.Gray400
import app.miteve.core.ui.theme.OnBackgroundDark
import app.miteve.core.ui.theme.TvDimens
import app.miteve.domain.session.Session
import app.miteve.presentation.navigation.AppDestination
import app.miteve.presentation.navigation.BOTTOM_BAR_DESTINATIONS
import app.miteve.presentation.navigation.LOGIN_DESTINATION
import app.miteve.presentation.navigation.PROFILE_DESTINATION
import app.miteve.presentation.navigation.ROUTE_DOWNLOADS
import app.miteve.presentation.navigation.SUGGEST_DESTINATION
import app.miteve.presentation.navigation.profileDetailRoute
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/**
 * TV icon rail mirroring the web Sidebar (w-20, black background): logo, icons with
 * lowercase label, active in white + red bar, rest gray. Bottom:
 * profile avatar (if session) + Login/Cuenta. Always visible and
 * focusable by D-pad (order rail → content → rail).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MiteveRailTv(
    currentRoute: String?,
    session: Session,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // TV: Inicio, Películas, Series and Buscar always; Sugerir and Descargas
    // require session (their routes redirect to login without it).
    val tabs = remember(session.isLoggedIn) {
        BOTTOM_BAR_DESTINATIONS.filterNot { it.requiresAuth } +
            if (session.isLoggedIn) {
                listOf(
                    SUGGEST_DESTINATION,
                    BOTTOM_BAR_DESTINATIONS.first { it.route == ROUTE_DOWNLOADS },
                )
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
            .width(80.dp)
            .background(BackgroundBlack)
            .padding(vertical = TvDimens.safeAreaVertical),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(id = R.drawable.tv_banner),
            contentDescription = "Miteve",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .width(42.dp)
                .padding(vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(tabs, key = { it.route }) { destination ->
                RailItem(
                    destination = destination,
                    selected = isRailSelected(currentRoute, destination),
                    focusRequester = selectedFocus,
                    onNavigate = onNavigate,
                )
            }
        }
        val profile = session.profile
        if (session.isLoggedIn && profile != null) {
            RailAvatar(
                name = profile.name,
                avatarUrl = profile.avatar,
                selected = currentRoute?.startsWith("profile/") == true,
                onClick = { onNavigate(profileDetailRoute(profile.id)) },
            )
        }
        val auth = if (session.isLoggedIn) PROFILE_DESTINATION else LOGIN_DESTINATION
        RailItem(
            destination = auth,
            selected = isRailSelected(currentRoute, auth),
            focusRequester = selectedFocus,
            onNavigate = onNavigate,
        )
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
    val active = selected || focused
    Box(
        modifier = Modifier
            .width(80.dp)
            // Inset before the border so the focus ring and the selected red
            // bar (CenterStart) stay off the screen edge (overscan-safe).
            .padding(horizontal = 6.dp)
            .onFocusChanged { focused = it.isFocused }
            .then(if (selected) Modifier.focusRequester(focusRequester) else Modifier)
            .border(
                width = if (focused) TvDimens.focusBorderWidth else 0.dp,
                color = if (focused) OnBackgroundDark else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            )
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onNavigate(destination.route) },
            )
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(width = 4.dp, height = 32.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(AccentRed),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
                tint = if (active) OnBackgroundDark else Gray400,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (active) OnBackgroundDark else Gray400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp),
            )
        }
    }
}

@Composable
private fun RailAvatar(
    name: String,
    avatarUrl: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val active = selected || focused
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            // Same overscan inset as RailItem (focus ring off the edge).
            .padding(horizontal = 6.dp)
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = if (focused) TvDimens.focusBorderWidth else 0.dp,
                color = if (focused) OnBackgroundDark else Color.Transparent,
                shape = RoundedCornerShape(8.dp),
            )
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AccentRed, AccentRedDark))),
            contentAlignment = Alignment.Center,
        ) {
            if (avatarUrl.isNullOrBlank()) {
                Text(
                    text = name.split(" ").take(2).map { it.firstOrNull()?.uppercase() ?: "" }.joinToString(""),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnBackgroundDark,
                )
            } else {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Text(
            text = name.split(" ").firstOrNull().orEmpty(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (active) OnBackgroundDark else Gray400,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp),
        )
    }
}

/** Same selected rule as the bottom bar: the active route goes in white + red bar. */
private fun isRailSelected(currentRoute: String?, destination: AppDestination): Boolean {
    if (destination.route == PROFILE_DESTINATION.route) {
        // Profile detail is marked by the avatar chip, not Cuenta.
        return currentRoute == PROFILE_DESTINATION.route
    }
    return currentRoute == destination.route ||
        (currentRoute?.startsWith("content/") == true && destination.route == "home") ||
        (currentRoute?.startsWith("genre") == true && destination.route == "search")
}
