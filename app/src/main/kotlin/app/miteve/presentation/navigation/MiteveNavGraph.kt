package app.miteve.presentation.navigation

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import app.miteve.core.ui.components.MiteveLoading
import app.miteve.core.ui.components.MiteveLoadingTv
import app.miteve.domain.session.Session
import app.miteve.presentation.feature.appinfo.AppInfoTvScreen
import app.miteve.presentation.feature.bugreport.BugTvScreen
import app.miteve.presentation.feature.browse.BrowseScreen
import app.miteve.presentation.feature.browse.BrowseTvScreen
import app.miteve.presentation.feature.detail.DetailScreen
import app.miteve.presentation.feature.detail.DetailTvScreen
import app.miteve.presentation.feature.downloads.DownloadsScreen
import app.miteve.presentation.feature.downloads.DownloadsTvScreen
import app.miteve.presentation.feature.faq.FaqTvScreen
import app.miteve.presentation.feature.genre.GenreScreen
import app.miteve.presentation.feature.genre.GenreTvScreen
import app.miteve.presentation.feature.home.HomeScreen
import app.miteve.presentation.feature.home.HomeTvScreen
import app.miteve.presentation.feature.login.LoginScreen
import app.miteve.presentation.feature.login.LoginTvScreen
import app.miteve.presentation.feature.movies.MoviesScreen
import app.miteve.presentation.feature.movies.MoviesTvScreen
import app.miteve.presentation.feature.player.PlayerEntryPoint
import app.miteve.presentation.feature.profile.ProfileScreen
import app.miteve.presentation.feature.profile.ProfileTvScreen
import app.miteve.presentation.feature.profiledetail.ProfileDetailScreen
import app.miteve.presentation.feature.profiledetail.ProfileDetailTvScreen
import app.miteve.presentation.feature.maintenance.MaintenanceScreen
import app.miteve.presentation.feature.maintenance.MaintenanceTvScreen
import app.miteve.presentation.feature.maintenance.OfflineScreen
import app.miteve.presentation.feature.maintenance.OfflineTvScreen
import app.miteve.presentation.feature.notfound.NotFoundScreen
import app.miteve.presentation.feature.notfound.NotFoundTvScreen
import app.miteve.presentation.feature.profiles.ProfilesScreen
import app.miteve.presentation.feature.profiles.ProfilesTvScreen
import app.miteve.presentation.feature.register.RegisterScreen
import app.miteve.presentation.feature.register.RegisterTvScreen
import app.miteve.presentation.feature.search.SearchScreen
import app.miteve.presentation.feature.search.SearchTvScreen
import app.miteve.presentation.feature.series.SeriesScreen
import app.miteve.presentation.feature.series.SeriesTvScreen
import app.miteve.presentation.feature.suggest.SuggestScreen
import app.miteve.presentation.feature.suggest.SuggestTvScreen

private val navFadeSpec = tween<Float>(
    durationMillis = 150,
    easing = LinearOutSlowInEasing,
)

@Composable
fun MiteveNavGraph(
    navController: NavHostController,
    isTv: Boolean,
    session: Session,
    sessionReady: Boolean,
    onGuardDenied: (String) -> Unit,
    startDestination: String = ROUTE_HOME,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn(animationSpec = navFadeSpec) },
        exitTransition = { fadeOut(animationSpec = navFadeSpec) },
        popEnterTransition = { fadeIn(animationSpec = navFadeSpec) },
        popExitTransition = { fadeOut(animationSpec = navFadeSpec) },
    ) {
        composable(ROUTE_HOME) {
            if (isTv) {
                HomeTvScreen(onNavigate = navController::navigate)
            } else {
                HomeScreen(onNavigate = navController::navigate)
            }
        }
        composable(ROUTE_MOVIES) {
            if (isTv) {
                MoviesTvScreen(onNavigate = navController::navigate)
            } else {
                MoviesScreen(onNavigate = navController::navigate)
            }
        }
        composable(ROUTE_SERIES) {
            if (isTv) {
                SeriesTvScreen(onNavigate = navController::navigate)
            } else {
                SeriesScreen(onNavigate = navController::navigate)
            }
        }
        composable(ROUTE_SEARCH) {
            if (isTv) {
                SearchTvScreen(onNavigate = navController::navigate)
            } else {
                SearchScreen(onNavigate = navController::navigate)
            }
        }
        composable(
            route = ROUTE_GENRE,
            arguments = listOf(navArgument("genreId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }),
        ) {
            if (isTv) {
                GenreTvScreen(onNavigate = navController::navigate)
            } else {
                GenreScreen(onNavigate = navController::navigate)
            }
        }
        composable(ROUTE_NOT_FOUND) {
            if (isTv) {
                NotFoundTvScreen(
                    onHome = { navController.navigate(ROUTE_HOME) { popUpTo(ROUTE_HOME) } },
                    onSearch = { navController.navigate(ROUTE_SEARCH) },
                    onBack = { navController.popBackStack() },
                )
            } else {
                NotFoundScreen(
                    onHome = { navController.navigate(ROUTE_HOME) { popUpTo(ROUTE_HOME) } },
                    onSearch = { navController.navigate(ROUTE_SEARCH) },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable(ROUTE_FAQ) {
            if (isTv) {
                FaqTvScreen()
            }
        }
        composable(ROUTE_APP_INFO) {
            if (isTv) {
                AppInfoTvScreen()
            }
        }
        guardedComposable(
            route = ROUTE_BUG,
            isTv = isTv,
            navController = navController,
            session = session,
            sessionReady = sessionReady,
            onGuardDenied = onGuardDenied,
        ) {
            if (isTv) {
                BugTvScreen()
            }
        }
        guardedComposable(
            route = ROUTE_SUGGEST,
            isTv = isTv,
            navController = navController,
            session = session,
            sessionReady = sessionReady,
            onGuardDenied = onGuardDenied,
        ) {
            if (isTv) {
                SuggestTvScreen(onNavigate = navController::navigate)
            } else {
                SuggestScreen(onNavigate = navController::navigate)
            }
        }
        guardedComposable(
            route = ROUTE_BROWSE,
            isTv = isTv,
            navController = navController,
            session = session,
            sessionReady = sessionReady,
            onGuardDenied = onGuardDenied,
        ) {
            if (isTv) {
                BrowseTvScreen(
                    onBack = { navController.popBackStack() },
                    onOpenBrowse = { navController.navigate(browseRoute(it.movie, it.id)) },
                )
            } else {
                BrowseScreen(
                    onBack = { navController.popBackStack() },
                    onOpenBrowse = { navController.navigate(browseRoute(it.movie, it.id)) },
                )
            }
        }
        composable(ROUTE_LOGIN) {
            if (isTv) {
                LoginTvScreen(
                    onSuccess = {
                        navController.navigate(ROUTE_SWITCH) {
                            popUpTo(ROUTE_HOME)
                        }
                    },
                    onRegister = { navController.navigate(ROUTE_REGISTER) },
                    onGuest = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_HOME) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                )
            } else {
                LoginScreen(
                    onSuccess = {
                        navController.navigate(ROUTE_SWITCH) {
                            popUpTo(ROUTE_HOME)
                        }
                    },
                    onRegister = { navController.navigate(ROUTE_REGISTER) },
                    onGuest = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_HOME) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }
        composable(ROUTE_REGISTER) {
            if (isTv) {
                RegisterTvScreen(
                    onSuccess = { navController.popBackStack() },
                    onLogin = { navController.navigate(ROUTE_LOGIN) },
                    onGuest = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_HOME) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                )
            } else {
                RegisterScreen(
                    onSuccess = { navController.navigate(ROUTE_LOGIN) },
                    onLogin = { navController.popBackStack() },
                    onGuest = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_HOME) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                )
            }
        }
        composable(ROUTE_SWITCH) {
            if (isTv) {
                ProfilesTvScreen(onDone = {
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_HOME)
                    }
                })
            } else {
                ProfilesScreen(onDone = {
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_HOME)
                    }
                })
            }
        }
        composable(
            route = ROUTE_DETAIL,
            arguments = listOf(navArgument("contentId") { type = NavType.StringType }),
            deepLinks = listOf(navDeepLink { uriPattern = "miteve://content/{contentId}" }),
        ) {
            if (isTv) {
                DetailTvScreen(
                    onNavigate = navController::navigate,
                    onBack = { navController.popBackStack() },
                )
            } else {
                DetailScreen(
                    onNavigate = navController::navigate,
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable(ROUTE_MAINTENANCE) {
            val onDownloads = { navController.navigate(ROUTE_DOWNLOADS) }
            if (isTv) {
                MaintenanceTvScreen(
                    onHealthy = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_MAINTENANCE) { inclusive = true }
                        }
                    },
                    onDownloads = onDownloads,
                )
            } else {
                MaintenanceScreen(
                    onHealthy = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_MAINTENANCE) { inclusive = true }
                        }
                    },
                    onDownloads = onDownloads,
                )
            }
        }
        composable(ROUTE_OFFLINE) {
            val onHealthy = {
                navController.navigate(ROUTE_HOME) {
                    popUpTo(ROUTE_OFFLINE) { inclusive = true }
                }
            }
            val onDownloads = { navController.navigate(ROUTE_DOWNLOADS) }
            val onServerDown = {
                navController.navigate(ROUTE_MAINTENANCE) {
                    popUpTo(ROUTE_OFFLINE) { inclusive = true }
                }
            }
            if (isTv) {
                OfflineTvScreen(
                    onHealthy = onHealthy,
                    onDownloads = onDownloads,
                    onServerDown = onServerDown,
                )
            } else {
                OfflineScreen(
                    onHealthy = onHealthy,
                    onDownloads = onDownloads,
                    onServerDown = onServerDown,
                )
            }
        }
        guardedComposable(
            route = ROUTE_DOWNLOADS,
            isTv = isTv,
            navController = navController,
            session = session,
            sessionReady = sessionReady,
            onGuardDenied = onGuardDenied,
            deepLinks = listOf(navDeepLink { uriPattern = "miteve://downloads" }),
        ) {
            if (isTv) {
                DownloadsTvScreen(onNavigate = navController::navigate)
            } else {
                DownloadsScreen(onNavigate = navController::navigate)
            }
        }
        guardedComposable(
            route = ROUTE_PROFILE,
            isTv = isTv,
            navController = navController,
            session = session,
            sessionReady = sessionReady,
            onGuardDenied = onGuardDenied,
        ) {
            if (isTv) {
                ProfileTvScreen(onNavigate = navController::navigate)
            } else {
                ProfileScreen(onNavigate = navController::navigate)
            }
        }
        guardedComposable(
            route = ROUTE_PROFILE_DETAIL,
            isTv = isTv,
            navController = navController,
            session = session,
            sessionReady = sessionReady,
            onGuardDenied = onGuardDenied,
        ) {
            if (isTv) {
                ProfileDetailTvScreen(onNavigate = navController::navigate)
            } else {
                ProfileDetailScreen(onNavigate = navController::navigate)
            }
        }
        composable(
            route = ROUTE_PLAYER,
            arguments = listOf(
                navArgument("contentId") { type = NavType.StringType },
                navArgument("season") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("episode") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("time") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("offline") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
            deepLinks = listOf(navDeepLink { uriPattern = "miteve://player/{contentId}" }),
        ) { backStackEntry ->
            val contentId = checkNotNull(backStackEntry.arguments?.getString("contentId")) {
                "player route requires contentId"
            }
            PlayerEntryPoint(
                contentId = contentId,
                isTv = isTv,
                onBack = { navController.popBackStack() },
                onNextEpisode = { season, episode ->
                    navController.popBackStack()
                    navController.navigate(playerRoute(contentId, season, episode))
                },
            )
        }
    }
}

private fun NavGraphBuilder.guardedComposable(
    route: String,
    isTv: Boolean,
    navController: NavHostController,
    session: Session,
    sessionReady: Boolean,
    onGuardDenied: (String) -> Unit,
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable () -> Unit,
) {
    composable(route, deepLinks = deepLinks) {
        if (!sessionReady) {
            if (isTv) {
                MiteveLoadingTv()
            } else {
                MiteveLoading()
            }
            return@composable
        }
        val needsAdmin = route in ADMIN_REQUIRED
        val needsAuth = route in AUTH_REQUIRED
        val allowed = (!needsAuth || session.isLoggedIn) && (!needsAdmin || session.isAdmin)
        LaunchedEffect(allowed) {
            if (!allowed) {
                if (needsAuth && !session.isLoggedIn) {
                    navController.navigate(ROUTE_LOGIN) {
                        popUpTo(ROUTE_HOME)
                    }
                } else {
                    onGuardDenied("Admin access required")
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_HOME)
                        launchSingleTop = true
                    }
                }
            }
        }
        if (allowed) {
            content()
        }
    }
}
