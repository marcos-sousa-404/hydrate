package com.marcossousa.hydrate.ui

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.marcossousa.hydrate.R
import com.marcossousa.hydrate.ui.components.WaterAmountDialog
import com.marcossousa.hydrate.ui.screens.HistoryScreen
import com.marcossousa.hydrate.ui.screens.HomeScreen
import com.marcossousa.hydrate.viewmodel.WaterViewModel
import com.marcossousa.hydrate.viewmodel.MAX_DAILY_GOAL_ML
import java.time.Duration
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HydrateApp(viewModel: WaterViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"
    var showGoalDialog by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                viewModel.refreshCurrentDate()
                val now = ZonedDateTime.now()
                val midnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
                delay(Duration.between(now, midnight).toMillis().coerceIn(1_000, 60_000))
            }
        }
    }
    LaunchedEffect(error) {
        val message = error ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearError()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (currentRoute == "home") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_water_drop),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(stringResource(R.string.app_name))
                        }
                    } else {
                        Text("Histórico")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                actions = {
                    if (currentRoute == "home") {
                        IconButton(onClick = { showGoalDialog = true }, enabled = !isSaving && !state.isLoading) {
                            Icon(painterResource(R.drawable.ic_goal), contentDescription = "Alterar meta diária")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                listOf("home" to "Início", "history" to "Histórico").forEach { (route, label) ->
                    NavigationBarItem(
                        enabled = !state.isLoading,
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(painterResource(if (route == "home") R.drawable.ic_home else R.drawable.ic_history), contentDescription = null)
                        },
                        label = { Text(label) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (state.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    enterTransition = {
                        slideIntoContainer(
                            towards = if (targetState.destination.route == "history") SlideDirection.Left else SlideDirection.Right,
                            animationSpec = tween(280)
                        )
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = if (targetState.destination.route == "history") SlideDirection.Left else SlideDirection.Right,
                            animationSpec = tween(280)
                        )
                    }
                ) {
                    composable("home") {
                        HomeScreen(state, isSaving, viewModel::addIntake)
                    }
                    composable("history") {
                        HistoryScreen(state, isSaving, viewModel::deleteIntake, viewModel::updateIntake)
                    }
                }
            }
        }
    }

    if (showGoalDialog) {
        WaterAmountDialog(
            title = "Alterar meta diária",
            confirmLabel = "Salvar",
            maxAmountMl = MAX_DAILY_GOAL_ML,
            initialValue = state.dailyGoalMl.toString(),
            onDismiss = { showGoalDialog = false },
            onConfirm = {
                viewModel.updateDailyGoal(it)
                showGoalDialog = false
            }
        )
    }
}
