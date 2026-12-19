package com.personal.samsungirremote.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.personal.samsungirremote.data.AppContainer
import com.personal.samsungirremote.data.AppSettings
import com.personal.samsungirremote.vm.AppViewModelFactory
import com.personal.samsungirremote.vm.DiagnosticsViewModel
import com.personal.samsungirremote.vm.TvRemoteViewModel
import kotlinx.coroutines.launch

private const val ROUTE_REMOTE = "remote"
private const val ROUTE_LEARN = "learn"
private const val ROUTE_SCANNER = "scanner"
private const val ROUTE_MACROS = "macros"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_DIAGNOSTICS = "diagnostics"
private const val ROUTE_LAYOUT = "layout"

private data class Destination(val route: String, val label: String)

private val destinations = listOf(
    Destination(ROUTE_REMOTE, "Remote"),
    Destination(ROUTE_LEARN, "Learn / Test"),
    Destination(ROUTE_SCANNER, "Code scanner"),
    Destination(ROUTE_MACROS, "Macros"),
    Destination(ROUTE_SETTINGS, "Settings"),
    Destination(ROUTE_DIAGNOSTICS, "Diagnostics")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(container: AppContainer, settings: AppSettings) {

    val catalogError = container.catalogError
    if (catalogError != null) {
        MessageScreen(
            title = "The button list could not be read",
            body = "assets/ir_codes.json is not valid: $catalogError"
        )
        return
    }

    val factory = remember { AppViewModelFactory(container) }
    val viewModel: TvRemoteViewModel = viewModel(factory = factory)
    val diagnosticsViewModel: DiagnosticsViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route ?: ROUTE_REMOTE

    val snackbarHostState = remember { SnackbarHostState() }
    val message by viewModel.message.collectAsStateWithLifecycle()
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val scope = rememberCoroutineScope()
    val view = LocalView.current
    DisposableEffect(settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    var continueWithoutEmitter by rememberSaveable { mutableStateOf(false) }

    if (!container.repository.isReady && !continueWithoutEmitter) {
        NoEmitterScreen(
            viewModel = diagnosticsViewModel,
            settings = settings,
            onSaveModel = { code -> viewModel.setTvModelCode(code) },
            onContinue = { continueWithoutEmitter = true }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(destinations.firstOrNull { it.route == route }?.label ?: "TV Remote") },
                navigationIcon = {
                    if (route != ROUTE_REMOTE) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    ScreenMenu(navController = navController, currentRoute = route)
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            NavHost(navController = navController, startDestination = ROUTE_REMOTE) {
                composable(ROUTE_REMOTE) {
                    RemoteScreen(viewModel = viewModel, settings = settings)
                }
                composable(ROUTE_LEARN) {
                    LearnTestScreen(viewModel = viewModel)
                }
                composable(ROUTE_SCANNER) {
                    ScannerScreen(viewModel = viewModel)
                }
                composable(ROUTE_MACROS) {
                    MacrosScreen(viewModel = viewModel)
                }
                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onEditLayout = { navController.navigate(ROUTE_LAYOUT) { launchSingleTop = true } }
                    )
                }
                composable(ROUTE_LAYOUT) {
                    LayoutEditorScreen(
                        viewModel = viewModel,
                        settings = settings,
                        onDone = { navController.popBackStack() }
                    )
                }
                composable(ROUTE_DIAGNOSTICS) {
                    DiagnosticsScreen(
                        viewModel = diagnosticsViewModel,
                        settings = settings,
                        onSaveModel = { code -> viewModel.setTvModelCode(code) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScreenMenu(navController: NavHostController, currentRoute: String) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(Icons.Filled.MoreVert, contentDescription = "Screens")
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        destinations.forEach { destination ->
            DropdownMenuItem(
                text = { Text(destination.label) },
                enabled = destination.route != currentRoute,
                onClick = {
                    open = false
                    navController.navigate(destination.route) {
                        launchSingleTop = true
                        popUpTo(ROUTE_REMOTE) { inclusive = false }
                    }
                }
            )
        }
    }
}

@Composable
private fun MessageScreen(title: String, body: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
