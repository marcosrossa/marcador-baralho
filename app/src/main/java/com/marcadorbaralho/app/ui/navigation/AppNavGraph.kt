package com.marcadorbaralho.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.ui.screens.audit.AuditLogScreen
import com.marcadorbaralho.app.ui.screens.audit.AuditLogViewModel
import com.marcadorbaralho.app.ui.screens.catalog.GamesCatalogScreen
import com.marcadorbaralho.app.ui.screens.catalog.GamesCatalogViewModel
import com.marcadorbaralho.app.ui.screens.customgame.CustomGameEditorScreen
import com.marcadorbaralho.app.ui.screens.customgame.CustomGameEditorViewModel
import com.marcadorbaralho.app.ui.screens.dice.DiceRollerScreen
import com.marcadorbaralho.app.ui.screens.history.HistoryStatsViewModel
import com.marcadorbaralho.app.ui.screens.history.MatchHistoryScreen
import com.marcadorbaralho.app.ui.screens.players.PlayersScreen
import com.marcadorbaralho.app.ui.screens.players.PlayersViewModel
import com.marcadorbaralho.app.ui.screens.scoreboard.ScoreboardScreen
import com.marcadorbaralho.app.ui.screens.scoreboard.ScoreboardViewModel
import com.marcadorbaralho.app.ui.screens.setup.MatchSetupScreen
import com.marcadorbaralho.app.ui.screens.setup.MatchSetupViewModel
import com.marcadorbaralho.app.ui.screens.stats.StatsScreen
import com.marcadorbaralho.app.ui.theme.AppThemeMode

object Routes {
    const val CATALOG = "catalog"
    const val PLAYERS = "players"
    const val HISTORY = "history"
    const val STATS = "stats"
    const val SETUP = "setup/{templateId}"
    const val SCOREBOARD = "scoreboard/{matchId}"
    const val AUDIT = "audit/{matchId}"
    const val CUSTOM_GAME = "custom_game"
    const val DICE = "dice"

    fun setup(templateId: Long) = "setup/$templateId"
    fun scoreboard(matchId: Long) = "scoreboard/$matchId"
    fun audit(matchId: Long) = "audit/$matchId"
}

@Composable
fun AppNavGraph(
    repository: CardGameRepository,
    themeMode: AppThemeMode,
    onCycleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val topLevelRoutes = setOf(Routes.CATALOG, Routes.PLAYERS, Routes.HISTORY, Routes.STATS)
    val showBottomBar = currentDestination?.route in topLevelRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == Routes.CATALOG } == true,
                        onClick = {
                            navController.navigate(Routes.CATALOG) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Casino, contentDescription = null) },
                        label = { Text("Jogos") }
                    )
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == Routes.PLAYERS } == true,
                        onClick = {
                            navController.navigate(Routes.PLAYERS) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.People, contentDescription = null) },
                        label = { Text("Jogadores") }
                    )
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == Routes.HISTORY } == true,
                        onClick = {
                            navController.navigate(Routes.HISTORY) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("Histórico") }
                    )
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == Routes.STATS } == true,
                        onClick = {
                            navController.navigate(Routes.STATS) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                        label = { Text("Estatísticas") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.CATALOG,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.CATALOG) {
                val vm: GamesCatalogViewModel = viewModel(factory = GamesCatalogViewModel.Factory(repository))
                GamesCatalogScreen(
                    viewModel = vm,
                    themeMode = themeMode,
                    onCycleTheme = onCycleTheme,
                    onSelectGame = { game ->
                        if (game.uiMode == UiMode.DICE_ROLLER) {
                            navController.navigate(Routes.DICE)
                        } else {
                            navController.navigate(Routes.setup(game.id))
                        }
                    },
                    onResumeMatch = { matchId -> navController.navigate(Routes.scoreboard(matchId)) },
                    onCreateCustomGame = { navController.navigate(Routes.CUSTOM_GAME) }
                )
            }

            composable(Routes.PLAYERS) {
                val vm: PlayersViewModel = viewModel(factory = PlayersViewModel.Factory(repository))
                PlayersScreen(viewModel = vm)
            }

            composable(Routes.HISTORY) {
                val vm: HistoryStatsViewModel = viewModel(factory = HistoryStatsViewModel.Factory(repository))
                MatchHistoryScreen(
                    viewModel = vm,
                    onOpenMatch = { matchId -> navController.navigate(Routes.scoreboard(matchId)) },
                    onOpenAudit = { matchId -> navController.navigate(Routes.audit(matchId)) }
                )
            }

            composable(Routes.STATS) {
                val vm: HistoryStatsViewModel = viewModel(factory = HistoryStatsViewModel.Factory(repository))
                StatsScreen(viewModel = vm)
            }

            composable(
                route = Routes.SETUP,
                arguments = listOf(navArgument("templateId") { type = NavType.LongType })
            ) { entry ->
                val templateId = entry.arguments?.getLong("templateId") ?: return@composable
                val vm: MatchSetupViewModel = viewModel(factory = MatchSetupViewModel.Factory(templateId, repository))
                MatchSetupScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onMatchStarted = { matchId ->
                        navController.navigate(Routes.scoreboard(matchId)) {
                            popUpTo(Routes.CATALOG)
                        }
                    }
                )
            }

            composable(
                route = Routes.SCOREBOARD,
                arguments = listOf(navArgument("matchId") { type = NavType.LongType })
            ) { entry ->
                val matchId = entry.arguments?.getLong("matchId") ?: return@composable
                val vm: ScoreboardViewModel = viewModel(factory = ScoreboardViewModel.Factory(matchId, repository))
                ScoreboardScreen(
                    viewModel = vm,
                    themeMode = themeMode,
                    onCycleTheme = onCycleTheme,
                    onBack = { navController.popBackStack() },
                    onOpenAudit = { id -> navController.navigate(Routes.audit(id)) },
                    onRematchStarted = { newMatchId ->
                        navController.navigate(Routes.scoreboard(newMatchId)) {
                            popUpTo(Routes.SCOREBOARD) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Routes.AUDIT,
                arguments = listOf(navArgument("matchId") { type = NavType.LongType })
            ) { entry ->
                val matchId = entry.arguments?.getLong("matchId") ?: return@composable
                val vm: AuditLogViewModel = viewModel(factory = AuditLogViewModel.Factory(matchId, repository))
                AuditLogScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CUSTOM_GAME) {
                val vm: CustomGameEditorViewModel = viewModel(factory = CustomGameEditorViewModel.Factory(repository))
                CustomGameEditorScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onSaved = { templateId ->
                        navController.navigate(Routes.setup(templateId)) {
                            popUpTo(Routes.CATALOG)
                        }
                    }
                )
            }

            composable(Routes.DICE) {
                DiceRollerScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
