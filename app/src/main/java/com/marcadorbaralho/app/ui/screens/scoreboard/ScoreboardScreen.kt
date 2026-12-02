package com.marcadorbaralho.app.ui.screens.scoreboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.marcadorbaralho.app.ui.screens.scoreboard.components.BatchRoundDialog
import com.marcadorbaralho.app.ui.screens.scoreboard.components.EliminationScoreboardView
import com.marcadorbaralho.app.ui.screens.scoreboard.components.ManualScoreDialog
import com.marcadorbaralho.app.ui.screens.scoreboard.components.RenameParticipantDialog
import com.marcadorbaralho.app.ui.screens.scoreboard.components.RoundTableScoreboardView
import com.marcadorbaralho.app.ui.screens.scoreboard.components.RoundWinnerDialog
import com.marcadorbaralho.app.ui.screens.scoreboard.components.TrucoScoreboardView
import com.marcadorbaralho.app.ui.theme.AppThemeMode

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

    Scaffold(
        topBar = {
            val details = state.matchDetails
            TopAppBar(
                title = {
                    Column {
                        Text(details?.gameTemplate?.name ?: "Placar", fontWeight = FontWeight.Bold)
                        if (details != null) {
                            Text(
                                text = if (details.status == MatchStatus.FINISHED) {
                                    "Encerrada • Vencedor: ${details.winnerName ?: "-"}"
                                } else {
                                    "Rodada ${details.currentRound} • ${details.auditLogs.size} registros"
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
                    IconButton(onClick = onCycleTheme) {
                        Icon(
                            imageVector = when (themeMode) {
                                AppThemeMode.LIGHT -> Icons.Default.LightMode
                                AppThemeMode.DARK -> Icons.Default.DarkMode
                                AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                            },
                            contentDescription = "Tema (${themeMode.label})"
                        )
                    }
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
                        if (details.status == MatchStatus.IN_PROGRESS) {
                            IconButton(onClick = { showFinishDialog = true }) {
                                Icon(Icons.Default.Flag, contentDescription = "Encerrar Partida")
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val details = state.matchDetails ?: return@Scaffold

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
                    pendingByParticipant = state.pendingByParticipant,
                    expandedParticipantIds = state.expandedParticipantIds,
                    onToggleInput = viewModel::toggleParticipantInput,
                    onStageQuickAction = viewModel::stageQuickAction,
                    onStageUnitIncrement = viewModel::stageUnitIncrement,
                    onStageUnitDecrement = viewModel::stageUnitDecrement,
                    onPendingInputChange = viewModel::updatePendingInputText,
                    onApplyPending = viewModel::applyPending,
                    onClearPending = viewModel::clearPending,
                    onEditManualScore = viewModel::openManualScoreEditor,
                    onRename = viewModel::openRenameDialog,
                    onReentry = viewModel::reentryParticipant,
                    onOpenBatchRound = viewModel::openBatchRoundDialog,
                    onOpenRoundWinner = viewModel::openRoundWinnerDialog,
                    onNextRound = viewModel::advanceToNextRound
                )
                UiMode.ROUND_TABLE -> RoundTableScoreboardView(
                    details = details,
                    pendingByParticipant = state.pendingByParticipant,
                    expandedParticipantIds = state.expandedParticipantIds,
                    onToggleInput = viewModel::toggleParticipantInput,
                    onStageQuickAction = viewModel::stageQuickAction,
                    onStageUnitIncrement = viewModel::stageUnitIncrement,
                    onStageUnitDecrement = viewModel::stageUnitDecrement,
                    onPendingInputChange = viewModel::updatePendingInputText,
                    onApplyPending = viewModel::applyPending,
                    onClearPending = viewModel::clearPending,
                    onEditManualScore = viewModel::openManualScoreEditor,
                    onRename = viewModel::openRenameDialog,
                    onOpenBatchRound = viewModel::openBatchRoundDialog,
                    onOpenRoundWinner = viewModel::openRoundWinnerDialog,
                    onNextRound = viewModel::advanceToNextRound
                )
                UiMode.DICE_ROLLER -> Unit
            }

            // Resumo rápido antifraude no rodapé do placar
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Auditoria Antifraude Ativa",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "${details.auditLogs.size} movimentações • ${state.suspiciousCount} alertas manuais",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedButton(onClick = { onOpenAudit(details.matchId) }) {
                        Text("Ver Histórico")
                    }
                }
            }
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

        if (state.showBatchRoundDialog) {
            BatchRoundDialog(
                roundNumber = details.currentRound,
                participants = details.participants,
                onDismiss = viewModel::closeBatchRoundDialog,
                onConfirm = viewModel::submitBatchRound
            )
        }

        if (state.showRoundWinnerDialog) {
            RoundWinnerDialog(
                roundNumber = details.currentRound,
                participants = details.participants,
                onDismiss = viewModel::closeRoundWinnerDialog,
                onSelectWinner = viewModel::selectRoundWinner
            )
        }

        if (showFinishDialog) {
            val leader = details.participants.filter { !it.isEliminated }.maxByOrNull { it.currentScore }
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
