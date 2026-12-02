package com.marcadorbaralho.app.ui.screens.scoreboard.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.marcadorbaralho.app.domain.ScoringEngine
import com.marcadorbaralho.app.domain.model.MatchDetails
import com.marcadorbaralho.app.domain.model.MatchStatus
import com.marcadorbaralho.app.domain.model.Participant
import com.marcadorbaralho.app.domain.model.QuickAction
import com.marcadorbaralho.app.ui.screens.scoreboard.PendingScoreChange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EliminationScoreboardView(
    details: MatchDetails,
    pendingByParticipant: Map<Long, PendingScoreChange>,
    expandedParticipantIds: Set<Long>,
    onToggleInput: (Participant) -> Unit,
    onStageQuickAction: (Participant, QuickAction) -> Unit,
    onStageUnitIncrement: (Participant) -> Unit,
    onStageUnitDecrement: (Participant) -> Unit,
    onPendingInputChange: (Participant, String) -> Unit,
    onApplyPending: (Participant) -> Unit,
    onClearPending: (Participant) -> Unit,
    onEditManualScore: (Participant) -> Unit,
    onRename: (Participant) -> Unit,
    onReentry: (Participant) -> Unit,
    onOpenBatchRound: () -> Unit,
    onOpenRoundWinner: () -> Unit,
    onNextRound: () -> Unit
) {
    val isFinished = details.status == MatchStatus.FINISHED
    val limitScore = (details.eliminationScore ?: details.targetScore ?: 99).coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!isFinished) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenBatchRound,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Lançar Rodada #${details.currentRound}")
                }
                OutlinedButton(onClick = onNextRound) {
                    Icon(Icons.Default.SkipNext, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Próx. Rodada")
                }
            }
            FilledTonalButton(
                onClick = onOpenRoundWinner,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🏆 Escolher quem bateu a Rodada #${details.currentRound}")
            }
        }

        details.participants.forEach { participant ->
            val pending = pendingByParticipant[participant.id]
            val pendingDelta = pending?.delta ?: 0
            val inputText = pending?.inputText.orEmpty()
            val isExpanded = participant.id in expandedParticipantIds || pendingDelta != 0
            val previewScore = ScoringEngine.applyDelta(
                currentScore = participant.currentScore,
                delta = pendingDelta,
                allowNegative = details.gameTemplate.allowNegative
            )

            val cardContainer = if (participant.isEliminated) {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Cabeçalho limpo: Nome + Pontuação atual em destaque gigante
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(enabled = !isFinished) { onRename(participant) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = participant.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Renomear",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Limite: $limitScore pts • 🏆 ${participant.roundsWon} batida(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (participant.isEliminated) {
                                Surface(
                                    color = MaterialTheme.colorScheme.error,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "ELIMINADO",
                                        color = MaterialTheme.colorScheme.onError,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else if (participant.reentriesCount > 0) {
                                Text(
                                    text = "Reentradas: ${participant.reentriesCount}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = participant.currentScore.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                color = if (participant.isEliminated) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable(enabled = !isFinished) { onEditManualScore(participant) }
                            )
                            Text(
                                text = "pontos atuais",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val progress = (participant.currentScore.toFloat() / limitScore.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (participant.isEliminated && !isFinished) {
                        FilledTonalButton(
                            onClick = { onReentry(participant) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reentrada (Colar na maior pontuação)")
                        }
                    } else if (!isFinished) {
                        FilledTonalButton(
                            onClick = { onToggleInput(participant) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isExpanded) "Ocultar pontuação da rodada" else "Inserir pontuação da rodada",
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null
                            )
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                HorizontalDivider()

                                if (details.gameTemplate.quickActions.isNotEmpty()) {
                                    Text(
                                        "Valores rápidos:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        details.gameTemplate.quickActions.forEach { action ->
                                            AssistChip(
                                                onClick = { onStageQuickAction(participant, action) },
                                                label = { Text(action.label, fontWeight = FontWeight.SemiBold) }
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilledTonalIconButton(onClick = { onStageUnitDecrement(participant) }) {
                                        Icon(Icons.Default.Remove, contentDescription = "Diminuir 1")
                                    }
                                    OutlinedTextField(
                                        value = inputText,
                                        onValueChange = { onPendingInputChange(participant, it) },
                                        label = { Text("Valor da rodada") },
                                        placeholder = { Text("Ex: 14") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalIconButton(onClick = { onStageUnitIncrement(participant) }) {
                                        Icon(Icons.Default.Add, contentDescription = "Aumentar 1")
                                    }
                                }

                                if (pendingDelta != 0) {
                                    val deltaLabel = if (pendingDelta > 0) "+$pendingDelta" else "$pendingDelta"
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Novo total: ${participant.currentScore} → $previewScore ($deltaLabel)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { onClearPending(participant) }) {
                                                Icon(Icons.Default.Close, contentDescription = "Limpar")
                                            }
                                            Button(onClick = { onApplyPending(participant) }) {
                                                Icon(Icons.Default.Check, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Aplicar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
