package com.marcadorbaralho.app.ui.screens.scoreboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcadorbaralho.app.domain.model.MatchStatus
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.ui.screens.scoreboard.components.EliminationScoreboardView
import com.marcadorbaralho.app.ui.screens.scoreboard.components.ManualScoreDialog
import com.marcadorbaralho.app.ui.screens.scoreboard.components.PlayerRoundSheet
import com.marcadorbaralho.app.ui.screens.scoreboard.components.RenameParticipantDialog
import com.marcadorbaralho.app.ui.screens.scoreboard.components.RoundTableScoreboardView
import com.marcadorbaralho.app.ui.screens.scoreboard.components.TrucoScoreboardView
import com.marcadorbaralho.app.ui.theme.AppThemeMode
import com.marcadorbaralho.app.ui.theme.appTopBarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreboardScreen(
    viewModel: ScoreboardViewModel,
    themeMode: AppThemeMode,
    onCycleTheme: () -> Unit,
    onBack: () -> Unit,
    onOpenAudit: (Long) -> Unit,
    onRematchStarted: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showFinishDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    val details = state.matchDetails
    val isRoundBasedMode = details != null &&
        (details.gameTemplate.uiMode == UiMode.MULTIPLAYER_ELIMINATION || details.gameTemplate.uiMode == UiMode.ROUND_TABLE)

    Scaffold(
        topBar = {
            TopAppBar(
                colors = appTopBarColors(),
                title = {
                    Column {
                        Text(details?.gameTemplate?.name ?: "Placar", fontWeight = FontWeight.Bold)
                        if (details != null) {
                            Text(
                                text = when {
                                    details.status == MatchStatus.FINISHED ->
                                        "Encerrada • Vencedor: ${details.winnerName ?: "-"}"
                                    isRoundBasedMode ->
                                        "Rodada ${details.currentRound} • ${state.filledActiveCount}/${state.activeParticipantsCount} lançados"
                                    else ->
                                        "Rodada ${details.currentRound}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (details != null && details.status == MatchStatus.IN_PROGRESS) {
                        IconButton(onClick = viewModel::undoLast) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Desfazer")
                        }
                    }
                    if (details != null) {
                        IconButton(onClick = { onOpenAudit(details.matchId) }) {
                            BadgedBox(
                                badge = {
                                    if (state.suspiciousCount > 0) {
                                        Badge { Text(state.suspiciousCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Security, contentDescription = "Auditoria Antifraude")
                            }
                        }
                        Box {
                            IconButton(onClick = { showOverflowMenu = true }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Mais opções")
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false }
                            ) {
                                if (details.status == MatchStatus.IN_PROGRESS) {
                                    DropdownMenuItem(
                                        text = { Text("Encerrar partida") },
                                        leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showFinishDialog = true
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Tema: ${themeMode.label}") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = when (themeMode) {
                                                AppThemeMode.LIGHT -> Icons.Default.LightMode
                                                AppThemeMode.DARK -> Icons.Default.DarkMode
                                                AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                                            },
                                            contentDescription = null
                                        )
                                    },
                                    onClick = { onCycleTheme() }
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (details != null &&
                details.status == MatchStatus.IN_PROGRESS &&
                isRoundBasedMode &&
                state.allActiveRoundEntriesFilled
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    shadowElevation = 8.dp
                ) {
                    Button(
                        onClick = viewModel::commitCurrentRound,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .height(54.dp)
                    ) {
                        Text(
                            text = "Próxima Rodada (Confirmar R${details.currentRound})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (details == null) return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val winner = state.suggestedWinner
            if (details.status == MatchStatus.FINISHED) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Partida Finalizada!", fontWeight = FontWeight.Bold)
                                Text(
                                    "Vencedor: ${details.winnerName ?: "-"}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Button(
                            onClick = {
                                viewModel.playAgain(
                                    winnerName = details.winnerName,
                                    onNewMatchCreated = onRematchStarted
                                )
                            }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Jogar de Novo")
                        }
                    }
                }
            } else if (winner != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Meta atingida por ${winner.name}!", fontWeight = FontWeight.Bold)
                                Text(
                                    "Encerre para salvar no histórico ou já comece outra igual:",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.finishMatch(
                                        winnerName = winner.name,
                                        winnerProfileId = winner.playerProfileId,
                                        secondaryWinnerProfileId = winner.secondaryProfileId
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Encerrar")
                            }
                            Button(
                                onClick = {
                                    viewModel.playAgain(
                                        winnerName = winner.name,
                                        winnerProfileId = winner.playerProfileId,
                                        secondaryWinnerProfileId = winner.secondaryProfileId,
                                        onNewMatchCreated = onRematchStarted
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Jogar de Novo")
                            }
                        }
                    }
                }
            }

            when (details.gameTemplate.uiMode) {
                UiMode.TRUCO_DUEL -> TrucoScoreboardView(
                    details = details,
                    trucoAlert = state.trucoAlert,
                    pendingByParticipant = state.pendingByParticipant,
                    onStageQuickAction = viewModel::stageQuickAction,
                    onStageUnitIncrement = viewModel::stageUnitIncrement,
                    onStageUnitDecrement = viewModel::stageUnitDecrement,
                    onPendingInputChange = viewModel::updatePendingInputText,
                    onApplyPending = viewModel::applyPending,
                    onClearPending = viewModel::clearPending,
                    onEditManualScore = viewModel::openManualScoreEditor,
                    onRename = viewModel::openRenameDialog,
                    onRegisterQuedaWin = viewModel::registerTrucoQuedaWin
                )
                UiMode.MULTIPLAYER_ELIMINATION -> EliminationScoreboardView(
                    details = details,
                    roundEntries = state.roundEntries,
                    onClickParticipant = viewModel::openPlayerRoundSheet,
                    onRename = viewModel::openRenameDialog,
                    onReentry = viewModel::reentryParticipant
                )
                UiMode.ROUND_TABLE -> RoundTableScoreboardView(
                    details = details,
                    roundEntries = state.roundEntries,
                    onClickParticipant = viewModel::openPlayerRoundSheet,
                    onRename = viewModel::openRenameDialog
                )
                UiMode.DICE_ROLLER -> Unit
            }
        }

        state.activeRoundSheet?.let { sheet ->
            PlayerRoundSheet(
                sheetState = sheet,
                quickActions = details.gameTemplate.quickActions,
                allowNegativeTotal = details.gameTemplate.allowNegative,
                hasExistingEntry = state.roundEntries.containsKey(sheet.participant.id),
                currentRoundWinnerId = state.currentRoundWinnerId,
                onStageDelta = viewModel::stageSheetDelta,
                onDraftTextChange = viewModel::updateSheetDraftText,
                onConfirmPoints = viewModel::confirmSheetPoints,
                onMarkBateu = viewModel::markSheetPlayerBateu,
                onClearEntry = viewModel::clearSheetPlayerEntry,
                onDismiss = viewModel::closePlayerRoundSheet
            )
        }

        state.editingScoreParticipant?.let { target ->
            ManualScoreDialog(
                participant = target,
                allowNegative = details.gameTemplate.allowNegative,
                onDismiss = viewModel::closeManualScoreEditor,
                onConfirm = { newScore, note -> viewModel.saveManualScore(target, newScore, note) }
            )
        }

        state.renamingParticipant?.let { target ->
            RenameParticipantDialog(
                participant = target,
                onDismiss = viewModel::closeRenameDialog,
                onConfirm = { newName -> viewModel.saveParticipantName(target, newName) }
            )
        }

        if (showFinishDialog) {
            val leader = if (details.gameTemplate.uiMode == UiMode.MULTIPLAYER_ELIMINATION) {
                details.participants.filter { !it.isEliminated }.minByOrNull { it.currentScore }
            } else {
                details.participants.filter { !it.isEliminated }.maxByOrNull { it.currentScore }
            }
            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                title = { Text("Encerrar partida?") },
                text = {
                    Text(
                        if (leader != null) {
                            "O vencedor atual é ${leader.name} (${leader.currentScore} pts). Deseja finalizar a partida?"
                        } else {
                            "Deseja finalizar esta partida?"
                        }
                    )
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                showFinishDialog = false
                                viewModel.finishMatch(
                                    winnerName = leader?.name,
                                    winnerProfileId = leader?.playerProfileId,
                                    secondaryWinnerProfileId = leader?.secondaryProfileId
                                )
                            }
                        ) {
                            Text("Encerrar")
                        }
                        Button(
                            onClick = {
                                showFinishDialog = false
                                viewModel.playAgain(
                                    winnerName = leader?.name,
                                    winnerProfileId = leader?.playerProfileId,
                                    secondaryWinnerProfileId = leader?.secondaryProfileId,
                                    onNewMatchCreated = onRematchStarted
                                )
                            }
                        ) {
                            Text("Jogar de Novo")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFinishDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
