package app.miteve.presentation

import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import app.miteve.presentation.navigation.MiteveNavGraph
import app.miteve.presentation.session.SessionViewModel

@Composable
fun MiteveApp(
    isTv: Boolean,
    deepLinkIntent: Intent?,
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(sessionViewModel.deniedEvent) {
        sessionViewModel.deniedEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    val navController = rememberNavController()
    LaunchedEffect(deepLinkIntent) {
        if (deepLinkIntent != null) {
            navController.handleDeepLink(deepLinkIntent)
        }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        MiteveNavGraph(
            navController = navController,
            isTv = isTv,
            session = sessionState.session,
            onGuardDenied = sessionViewModel::deny,
            modifier = Modifier.padding(padding),
        )
    }
}
