package com.marcadorbaralho.app.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    val topLevelRoutes = setOf(Routes.CATALOG, Routes.PLAYERS, Routes.HISTORY)
    val showBottomBar = currentDestination?.route in topLevelRoutes

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                FloatingPillBottomBar(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    currentRoute = currentDestination?.route,
                    onNavigate = { route ->
                        val alreadySelected = currentDestination?.hierarchy?.any { it.route == route } == true
                        if (!alreadySelected) {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.CATALOG,
                modifier = Modifier.fillMaxSize()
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
                        onCreateCustomGame = { navController.navigate(Routes.CUSTOM_GAME) },
                        onOpenStats = { navController.navigate(Routes.STATS) },
                        onOpenDice = { navController.navigate(Routes.DICE) }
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
                    StatsScreen(
                        viewModel = vm,
                        onBack = { navController.popBackStack() }
                    )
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
}

@Composable
private fun FloatingPillBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillNavItem(
                label = "Jogos",
                icon = Icons.Default.Casino,
                selected = currentRoute == Routes.CATALOG,
                onClick = { onNavigate(Routes.CATALOG) }
            )
            PillNavItem(
                label = "Jogadores",
                icon = Icons.Default.People,
                selected = currentRoute == Routes.PLAYERS,
                onClick = { onNavigate(Routes.PLAYERS) }
            )
            PillNavItem(
                label = "Histórico",
                icon = Icons.Default.History,
                selected = currentRoute == Routes.HISTORY,
                onClick = { onNavigate(Routes.HISTORY) }
            )
        }
    }
}

@Composable
private fun PillNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
