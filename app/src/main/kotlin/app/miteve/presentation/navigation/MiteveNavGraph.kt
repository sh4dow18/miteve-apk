package app.miteve.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import app.miteve.domain.session.Session
import app.miteve.presentation.feature.admin.AdminScreen
import app.miteve.presentation.feature.downloads.DownloadsScreen
import app.miteve.presentation.feature.home.HomeScreen
import app.miteve.presentation.feature.home.HomeTvScreen
import app.miteve.presentation.feature.player.PlayerEntryPoint
import app.miteve.presentation.feature.profile.ProfileScreen
import app.miteve.presentation.feature.search.SearchScreen

const val ROUTE_HOME = "home"
const val ROUTE_SEARCH = "search"
const val ROUTE_DOWNLOADS = "downloads"
const val ROUTE_PROFILE = "profile"
const val ROUTE_PLAYER = "player/{contentId}"
const val ROUTE_ADMIN = "admin"

fun playerRoute(contentId: String): String = "player/$contentId"

private val AUTH_REQUIRED = setOf(ROUTE_DOWNLOADS, ROUTE_PROFILE, ROUTE_ADMIN)
private val ADMIN_REQUIRED = setOf(ROUTE_ADMIN)

@Composable
fun MiteveNavGraph(
    navController: NavHostController,
    isTv: Boolean,
    session: Session,
    onGuardDenied: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME,
        modifier = modifier,
    ) {
        composable(ROUTE_HOME) {
            if (isTv) {
                HomeTvScreen(
                    onNavigate = navController::navigate,
                )
            } else {
                HomeScreen(
                    onNavigate = navController::navigate,
                )
            }
        }
        composable(ROUTE_SEARCH) {
            SearchScreen(
                onNavigate = navController::navigate,
            )
        }
        guardedComposable(
            route = ROUTE_DOWNLOADS,
            navController = navController,
            session = session,
            onGuardDenied = onGuardDenied,
        ) {
            DownloadsScreen(
                onNavigate = navController::navigate,
            )
        }
        guardedComposable(
            route = ROUTE_PROFILE,
            navController = navController,
            session = session,
            onGuardDenied = onGuardDenied,
        ) {
            ProfileScreen(
                onNavigate = navController::navigate,
            )
        }
        guardedComposable(
            route = ROUTE_ADMIN,
            navController = navController,
            session = session,
            onGuardDenied = onGuardDenied,
        ) {
            AdminScreen(
                onNavigate = navController::navigate,
            )
        }
        composable(
            route = ROUTE_PLAYER,
            arguments = listOf(navArgument("contentId") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "miteve://player/{contentId}" }),
        ) { backStackEntry ->
            val contentId = checkNotNull(backStackEntry.arguments?.getString("contentId")) {
                "player route requires contentId"
            }
            PlayerEntryPoint(
                contentId = contentId,
                isTv = isTv,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

private fun NavGraphBuilder.guardedComposable(
    route: String,
    navController: NavHostController,
    session: Session,
    onGuardDenied: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    composable(route) {
        val needsAdmin = route in ADMIN_REQUIRED
        val needsAuth = route in AUTH_REQUIRED
        val allowed = (!needsAuth || session.isLoggedIn) && (!needsAdmin || session.isAdmin)
        LaunchedEffect(allowed) {
            if (!allowed) {
                onGuardDenied(if (needsAdmin) "Admin access required" else "Sign in required")
                navController.navigate(ROUTE_HOME) {
                    popUpTo(ROUTE_HOME)
                    launchSingleTop = true
                }
            }
        }
        if (allowed) {
            content()
        }
    }
}
