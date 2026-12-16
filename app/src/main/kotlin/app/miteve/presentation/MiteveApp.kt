package app.miteve.presentation

import android.content.Intent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.miteve.core.network.rememberIsOnline
import app.miteve.presentation.components.MiteveBottomBar
import app.miteve.presentation.components.MiteveMoreSheet
import app.miteve.presentation.components.MiteveRailTv
import app.miteve.presentation.feature.maintenance.MaintenanceViewModel
import app.miteve.presentation.feature.profiles.ProfilesViewModel
import app.miteve.presentation.feature.update.UpdateScreen
import app.miteve.presentation.feature.update.UpdateTvScreen
import app.miteve.presentation.feature.update.UpdateViewModel
import app.miteve.presentation.navigation.BOTTOM_BAR_DESTINATIONS
import app.miteve.presentation.navigation.MORE_SHEET_ROUTES
import app.miteve.presentation.navigation.MiteveNavGraph
import app.miteve.presentation.navigation.ROUTE_DETAIL
import app.miteve.presentation.navigation.ROUTE_HOME
import app.miteve.presentation.navigation.ROUTE_LOGIN
import app.miteve.presentation.navigation.ROUTE_MAINTENANCE
import app.miteve.presentation.navigation.ROUTE_NOT_FOUND
import app.miteve.presentation.navigation.ROUTE_OFFLINE
import app.miteve.presentation.navigation.ROUTE_PLAYER
import app.miteve.presentation.navigation.ROUTE_REGISTER
import app.miteve.presentation.navigation.ROUTE_SWITCH
import app.miteve.presentation.session.SessionViewModel

@Composable
fun MiteveApp(
    isTv: Boolean,
    deepLinkIntent: Intent?,
    sessionViewModel: SessionViewModel = hiltViewModel(),
    maintenanceViewModel: MaintenanceViewModel = hiltViewModel(),
    profilesViewModel: ProfilesViewModel = hiltViewModel(),
    updateViewModel: UpdateViewModel = hiltViewModel(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val profilesState by profilesViewModel.uiState.collectAsStateWithLifecycle()
    val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
    val isOnline = rememberIsOnline()
    var profilePickerChecked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(sessionViewModel.deniedEvent) {
        sessionViewModel.deniedEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    val navController = rememberNavController()
    LaunchedEffect(deepLinkIntent) {
        if (deepLinkIntent != null) {
            val handled = navController.handleDeepLink(deepLinkIntent)
            if (!handled) {
                navController.navigate(ROUTE_NOT_FOUND)
            }
        }
    }
    // Update check runs in parallel with startupCheck, before profile-picker navigation.
    LaunchedEffect(Unit) {
        updateViewModel.checkForUpdate()
    }
    LaunchedEffect(Unit) {
        if (!isOnline) {
            navController.navigate(ROUTE_OFFLINE) {
                popUpTo(ROUTE_HOME) {
                    inclusive = true
                }
            }
        } else {
            maintenanceViewModel.startupCheck {
                navController.navigate(ROUTE_MAINTENANCE) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            }
        }
    }
    // Paridad app: con más de un perfil en la cuenta, cada arranque en frío
    // pasa por el selector de perfil (aunque ya hubiera uno activo). Los
    // deep links se respetan para no romper la entrada directa a contenido.
    LaunchedEffect(
        sessionState.isReady,
        sessionState.session.isLoggedIn,
        profilesState.profiles.size,
        updateState.checking,
        updateState.update,
    ) {
        if (!profilePickerChecked &&
            !updateState.checking &&
            updateState.update == null &&
            sessionState.isReady &&
            sessionState.session.isLoggedIn &&
            profilesState.profiles.size > 1 &&
            deepLinkIntent == null
        ) {
            profilePickerChecked = true
            navController.navigate(ROUTE_SWITCH) { launchSingleTop = true }
        }
    }
    // Mandatory update: blocks the whole app (no NavHost, bottom bar or rail).
    if (updateState.update != null) {
        if (isTv) {
            UpdateTvScreen()
        } else {
            UpdateScreen()
        }
        return
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var showMoreSheet by remember { mutableStateOf(false) }
    // Bottom bar: 4 frecuentes + "+Más" (Sugerir, Descargas, Perfil y Cuenta
    // viven en la hoja). TV usa el rail, intacto.
    val barDestinations = BOTTOM_BAR_DESTINATIONS.take(4)
    val moreSelected = currentRoute in MORE_SHEET_ROUTES ||
        currentRoute?.startsWith("profile/") == true
    val navigateFromBar: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }
    val isFullscreen = currentRoute == ROUTE_PLAYER ||
        currentRoute == ROUTE_DETAIL ||
        currentRoute == ROUTE_LOGIN ||
        currentRoute == ROUTE_REGISTER ||
        currentRoute == ROUTE_SWITCH ||
        currentRoute == ROUTE_MAINTENANCE ||
        currentRoute == ROUTE_OFFLINE ||
        currentRoute == ROUTE_NOT_FOUND
    // Nav global móvil: visible en todo el contenido (detalle, browse,
    // género, buscar, sugerir, descargas, perfiles, cuenta); oculta solo en
    // el player y en flujos pre-sesión/sistema (login, registro, switch,
    // maintenance, not-found: sin sesión los tabs rebotan en guards y esas
    // pantallas tienen su propio flujo). TV intacta: usa isFullscreen.
    val hideBottomBar = currentRoute == ROUTE_PLAYER ||
        currentRoute == ROUTE_LOGIN ||
        currentRoute == ROUTE_REGISTER ||
        currentRoute == ROUTE_SWITCH ||
        currentRoute == ROUTE_MAINTENANCE ||
        currentRoute == ROUTE_OFFLINE ||
        currentRoute == ROUTE_NOT_FOUND

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!isTv && !hideBottomBar) {
                MiteveBottomBar(
                    destinations = barDestinations,
                    currentRoute = currentRoute,
                    onNavigate = navigateFromBar,
                    moreSelected = moreSelected,
                    onMore = { showMoreSheet = true },
                )
            }
            if (!isTv && showMoreSheet) {
                MiteveMoreSheet(
                    onNavigate = navigateFromBar,
                    onDismiss = { showMoreSheet = false },
                    profileId = sessionState.session.profile?.id,
                )
            }
        },
    ) { padding ->
        if (isTv) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (!isFullscreen) {
                    MiteveRailTv(
                        currentRoute = currentRoute,
                        session = sessionState.session,
                        onNavigate = { route -> navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        } },
                    )
                }
                MiteveNavGraph(
                    navController = navController,
                    isTv = true,
                    session = sessionState.session,
                    sessionReady = sessionState.isReady,
                    onGuardDenied = sessionViewModel::deny,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            MiteveNavGraph(
                navController = navController,
                isTv = false,
                session = sessionState.session,
                sessionReady = sessionState.isReady,
                onGuardDenied = sessionViewModel::deny,
                modifier = Modifier.padding(padding),
            )
        }
    }
}
