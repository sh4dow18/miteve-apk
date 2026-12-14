package app.miteve.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.graphics.vector.ImageVector

const val ROUTE_HOME = "home"
const val ROUTE_MOVIES = "movies"
const val ROUTE_SERIES = "tv-shows"
const val ROUTE_SEARCH = "search"
const val ROUTE_GENRE = "genre?genreId={genreId}"

fun genreRoute(genreId: Long? = null): String =
    if (genreId == null) ROUTE_GENRE.substringBefore("?") else "genre?genreId=$genreId"
const val ROUTE_DOWNLOADS = "downloads"
const val ROUTE_PROFILE = "profile"
const val ROUTE_PROFILE_DETAIL = "profile/{profileId}"

fun profileDetailRoute(profileId: String): String = "profile/$profileId"
const val ROUTE_DETAIL = "content/{contentId}"
const val ROUTE_PLAYER = "player/{contentId}?season={season}&episode={episode}&time={time}&offline={offline}"
const val ROUTE_ADMIN = "admin"
const val ROUTE_LOGIN = "login"
const val ROUTE_REGISTER = "register"
const val ROUTE_SWITCH = "profile/switch"
const val ROUTE_FAQ = "faq"
const val ROUTE_APP_INFO = "app-info"
const val ROUTE_BUG = "bug-report"
const val ROUTE_SUGGEST = "suggest-content"
const val ROUTE_BROWSE = "browse/{type}/{tmdbId}"
const val ROUTE_NOT_FOUND = "not-found"
const val ROUTE_MAINTENANCE = "maintenance"

fun browseRoute(movie: Boolean, tmdbId: Long): String =
    "browse/${if (movie) "movie" else "tv"}/$tmdbId"

fun detailRoute(contentId: String): String = "content/$contentId"

fun playerRoute(
    contentId: String,
    season: Int? = null,
    episode: Int? = null,
    timeSeconds: Long? = null,
    offline: Boolean = false,
): String {
    val query = listOfNotNull(
        season?.let { "season=$it" },
        episode?.let { "episode=$it" },
        timeSeconds?.let { "time=$it" },
        "offline=true".takeIf { offline },
    ).joinToString("&")
    return if (query.isEmpty()) "player/$contentId" else "player/$contentId?$query"
}

/**
 * Ruta de reproducción para una entrada de Continuar viendo: las series
 * necesitan temporada+episodio (la web hace lo mismo), las películas solo tiempo.
 */
fun continueWatchingRoute(
    contentId: String,
    seasonNumber: Int,
    episodeNumber: Int,
    timeSeconds: Long,
): String = if (seasonNumber > 0 && episodeNumber > 0) {
    playerRoute(contentId, seasonNumber, episodeNumber, timeSeconds)
} else {
    playerRoute(contentId, timeSeconds = timeSeconds)
}

data class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val showInBottomBar: Boolean = false,
    val requiresAuth: Boolean = false,
    val requiresAdmin: Boolean = false,
)

val BOTTOM_BAR_DESTINATIONS = listOf(
    AppDestination(
        route = ROUTE_HOME,
        label = "Inicio",
        icon = Icons.Filled.Home,
        showInBottomBar = true,
    ),
    AppDestination(
        route = ROUTE_MOVIES,
        label = "Películas",
        icon = Icons.Filled.Movie,
        showInBottomBar = true,
    ),
    AppDestination(
        route = ROUTE_SERIES,
        label = "Series",
        icon = Icons.Filled.Tv,
        showInBottomBar = true,
    ),
    AppDestination(
        route = ROUTE_SEARCH,
        label = "Buscar",
        icon = Icons.Filled.Search,
        showInBottomBar = true,
    ),
    AppDestination(
        route = ROUTE_DOWNLOADS,
        label = "Descargas",
        icon = Icons.Filled.Download,
        showInBottomBar = true,
        requiresAuth = true,
    ),
)

val PROFILE_DESTINATION = AppDestination(
    route = ROUTE_PROFILE,
    label = "Cuenta",
    icon = Icons.Filled.Person,
    requiresAuth = true,
)

val FAQ_DESTINATION = AppDestination(
    route = ROUTE_FAQ,
    label = "FAQ",
    icon = Icons.AutoMirrored.Filled.Help,
    showInBottomBar = false,
)

val INFO_DESTINATION = AppDestination(
    route = ROUTE_APP_INFO,
    label = "Info",
    icon = Icons.Filled.Info,
    showInBottomBar = false,
)

val BUG_DESTINATION = AppDestination(
    route = ROUTE_BUG,
    label = "Reportar Bug",
    icon = Icons.Filled.BugReport,
    showInBottomBar = false,
    requiresAuth = true,
)

val SUGGEST_DESTINATION = AppDestination(
    route = ROUTE_SUGGEST,
    label = "Sugerir",
    icon = Icons.Filled.Lightbulb,
    showInBottomBar = false,
    requiresAuth = true,
)

val MORE_DESTINATION = AppDestination(
    route = "more",
    label = "Más",
    icon = Icons.Filled.MoreVert,
    showInBottomBar = true,
)

/** Rutas que viven en la hoja "+Más" (el tab Más se marca activo en ellas). */
val MORE_SHEET_ROUTES = setOf(
    ROUTE_DOWNLOADS,
    ROUTE_PROFILE,
    ROUTE_PROFILE_DETAIL,
    ROUTE_SUGGEST,
    ROUTE_FAQ,
    ROUTE_APP_INFO,
    ROUTE_BUG,
)

/** Ítems de la hoja "+Más": destinos ya definidos y navegables. */
val MORE_SHEET_DESTINATIONS = listOf(
    AppDestination(
        route = ROUTE_DOWNLOADS,
        label = "Descargas",
        icon = Icons.Filled.Download,
        requiresAuth = true,
    ),
    PROFILE_DESTINATION,
    SUGGEST_DESTINATION,
    FAQ_DESTINATION,
    INFO_DESTINATION,
    BUG_DESTINATION,
)

val LOGIN_DESTINATION = AppDestination(
    route = ROUTE_LOGIN,
    label = "Login",
    icon = Icons.AutoMirrored.Filled.Login,
    showInBottomBar = false,
)

val AUTH_REQUIRED = setOf(ROUTE_DOWNLOADS, ROUTE_PROFILE, ROUTE_PROFILE_DETAIL, ROUTE_BUG, ROUTE_SUGGEST, ROUTE_BROWSE)
val ADMIN_REQUIRED = setOf(ROUTE_ADMIN)
val FULLSCREEN_ROUTES = setOf(ROUTE_PLAYER, ROUTE_DETAIL)
