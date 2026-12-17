package app.miteve.presentation

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.vercel.miteve.twa.BuildConfig
import app.miteve.core.ui.theme.BackgroundDark
import app.miteve.presentation.components.MiteveBottomBar
import app.miteve.presentation.components.MiteveMoreSheet
import app.miteve.presentation.components.MiteveRailTv
import app.miteve.presentation.feature.maintenance.MaintenanceGlow
import app.miteve.presentation.feature.maintenance.MaintenanceLogo
import app.miteve.presentation.feature.profiles.ProfilesViewModel
import app.miteve.presentation.feature.update.UpdateCheckScreen
import app.miteve.presentation.feature.update.UpdateCheckTvScreen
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
import app.miteve.presentation.startup.StartupGateState
import app.miteve.presentation.startup.StartupViewModel

@Composable
fun MiteveApp(
    isTv: Boolean,
    deepLinkIntent: Intent?,
    sessionViewModel: SessionViewModel = hiltViewModel(),
    profilesViewModel: ProfilesViewModel = hiltViewModel(),
    updateViewModel: UpdateViewModel = hiltViewModel(),
    startupViewModel: StartupViewModel = hiltViewModel(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val profilesState by profilesViewModel.uiState.collectAsStateWithLifecycle()
    val updateState by updateViewModel.uiState.collectAsStateWithLifecycle()
    val gateState by startupViewModel.state.collectAsStateWithLifecycle()
    var profilePickerChecked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        startupViewModel.start()
    }
    LaunchedEffect(sessionViewModel.deniedEvent) {
        sessionViewModel.deniedEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    val navController = rememberNavController()
    val pendingUpdate = (gateState as? StartupGateState.UpdateRequired)?.update
    LaunchedEffect(pendingUpdate) {
        if (pendingUpdate != null) {
            updateViewModel.onUpdateAvailable(pendingUpdate)
        }
    }
    // Deep links only after the startup gate passes; checks always run first.
    LaunchedEffect(deepLinkIntent, gateState) {
        if (gateState == StartupGateState.Ready && deepLinkIntent != null) {
            val handled = navController.handleDeepLink(deepLinkIntent)
            if (!handled) {
                navController.navigate(ROUTE_NOT_FOUND)
            }
        }
    }
    // Paridad app: con más de un perfil en la cuenta, cada arranque en frío
    // pasa por el selector de perfil (aunque ya hubiera uno activo). Los
    // deep links se respetan para no romper la entrada directa a contenido.
    LaunchedEffect(
        gateState,
        sessionState.isReady,
        sessionState.session.isLoggedIn,
        profilesState.profiles.size,
        deepLinkIntent,
    ) {
        if (gateState == StartupGateState.Ready &&
            !profilePickerChecked &&
            sessionState.isReady &&
            sessionState.session.isLoggedIn &&
            profilesState.profiles.size > 1 &&
            deepLinkIntent == null
        ) {
            profilePickerChecked = true
            navController.navigate(ROUTE_SWITCH) { launchSingleTop = true }
        }
    }
    // Startup gate: ordered connectivity -> update -> backend health checks.
    // The splash stays on screen during the silent checks; the update screen
    // appears only when an update is required. That screen blocks the whole
    // app (no NavHost, bottom bar or rail); the user cannot skip the update.
    Crossfade(
        targetState = gateState,
        animationSpec = tween(durationMillis = 200),
        label = "startupGate",
    ) { gate ->
        when (gate) {
            StartupGateState.Checking -> StartupLoading(isTv = isTv)
            is StartupGateState.UpdateRequired -> {
                if (isTv) {
                    UpdateCheckTvScreen(
                        update = gate.update,
                        updateState = updateState,
                        onIntent = updateViewModel::onIntent,
                    )
                } else {
                    UpdateCheckScreen(
                        update = gate.update,
                        updateState = updateState,
                        onIntent = updateViewModel::onIntent,
                    )
                }
            }
            else -> {
                val startDestination = when (gate) {
                    StartupGateState.Offline -> ROUTE_OFFLINE
                    StartupGateState.Maintenance -> ROUTE_MAINTENANCE
                    else -> ROUTE_HOME
                }
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                // Nav bloqueada solo mientras se muestra la propia pantalla del
                // gate; al recuperar (home) o ir a descargas el nav vuelve.
                val gateBlocksNav =
                    (gate is StartupGateState.Offline && currentRoute == ROUTE_OFFLINE) ||
                        (gate is StartupGateState.Maintenance &&
                            currentRoute == ROUTE_MAINTENANCE)
                var showMoreSheet by remember { mutableStateOf(false) }
                // Bottom bar: 4 frecuentes + "+Más" (Sugerir, Descargas, Perfil y Cuenta
                // viven en la hoja). TV usa el rail, intacto.
                val barDestinations = BOTTOM_BAR_DESTINATIONS.take(4)
                val moreSelected = currentRoute in MORE_SHEET_ROUTES ||
                    currentRoute?.startsWith("profile/") == true
                val navigateFromBar: (String) -> Unit = { route ->
                    navController.navigate(route) {
                        popUpTo(ROUTE_HOME) {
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
                        // Tween barato cubre transiciones player/perfil-switch.
                        AnimatedVisibility(
                            visible = !isTv && !hideBottomBar && !gateBlocksNav &&
                                currentRoute != null,
                            // Solo fade (200 ms), igual que el rail TV: el
                            // expand/shrink re-layoutaba toda la pantalla.
                            enter = fadeIn(tween(200)),
                            exit = fadeOut(tween(200)),
                        ) {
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
                                currentRoute = currentRoute,
                                profileName = sessionState.session.profile?.name,
                                profileAvatarUrl = sessionState.session.profile?.avatar,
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
                            // Solo fade (200 ms): expand/shrink relayoutaba
                            // toda la página en cada frame durante el NavHost.
                            AnimatedVisibility(
                                visible = currentRoute != null && !isFullscreen && !gateBlocksNav,
                                enter = fadeIn(tween(200)),
                                exit = fadeOut(tween(200)),
                            ) {
                                MiteveRailTv(
                                    currentRoute = currentRoute,
                                    session = sessionState.session,
                                    onNavigate = { route -> navController.navigate(route) {
                                        popUpTo(ROUTE_HOME) {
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
                                startDestination = startDestination,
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
                            startDestination = startDestination,
                            modifier = Modifier.padding(padding),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StartupLoading(isTv: Boolean) {
    // Respiración infinita: logo escala 1→1.06 y glow pulsa alpha 0.75→1.
    val transition = rememberInfiniteTransition(label = "splashBreath")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logoScale",
    )
    val glowAlpha by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowAlpha",
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentAlignment = Alignment.Center,
    ) {
        MaintenanceGlow(
            diameter = 600.dp,
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(glowAlpha),
        )
        // Logo grande y adaptable: el alto se calcula desde el ancho
        // disponible para que nunca se rompa en pantallas angostas.
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val logoHeight = if (isTv) {
                (maxWidth * 0.15f).coerceIn(72.dp, 104.dp)
            } else {
                (maxWidth * 0.24f).coerceIn(64.dp, 88.dp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MaintenanceLogo(
                    height = logoHeight,
                    modifier = Modifier.graphicsLayer {
                        val s = scale
                        scaleX = s
                        scaleY = s
                    },
                )
                Spacer(Modifier.height(24.dp))
                // Chip outline con la versión: fondo transparente, borde y letras azules.
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, Color(0xFF3B82F6), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "v" + BuildConfig.VERSION_NAME,
                        color = Color(0xFF3B82F6),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp,
                        ),
                    )
                }
            }
        }
    }
}
