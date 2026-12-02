package com.marcadorbaralho.app.ui.screens.scoreboard.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marcadorbaralho.app.domain.ScoringEngine
import com.marcadorbaralho.app.domain.model.MatchDetails
import com.marcadorbaralho.app.domain.model.MatchStatus
import com.marcadorbaralho.app.domain.model.Participant
import com.marcadorbaralho.app.domain.model.QuickAction
import com.marcadorbaralho.app.ui.screens.scoreboard.PendingScoreChange

@Composable
fun TrucoScoreboardView(
    details: MatchDetails,
    trucoAlert: String?,
    pendingByParticipant: Map<Long, PendingScoreChange>,
    onStageQuickAction: (Participant, QuickAction) -> Unit,
    onStageUnitIncrement: (Participant) -> Unit,
    onStageUnitDecrement: (Participant) -> Unit,
    onPendingInputChange: (Participant, String) -> Unit,
    onApplyPending: (Participant) -> Unit,
    onClearPending: (Participant) -> Unit,
    onEditManualScore: (Participant) -> Unit,
    onRename: (Participant) -> Unit,
    onRegisterQuedaWin: (Participant) -> Unit
) {
    val isFinished = details.status == MatchStatus.FINISHED
    val goal = details.targetScore ?: 12

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (trucoAlert != null) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "⚠ $trucoAlert",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Center
                )
            }
        }

        details.participants.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { participant ->
                    TrucoTeamColumn(
                        participant = participant,
                        goal = goal,
                        allowNegative = details.gameTemplate.allowNegative,
                        pending = pendingByParticipant[participant.id],
                        quickActions = details.gameTemplate.quickActions,
                        enabled = !isFinished,
                        onStageQuickAction = { action -> onStageQuickAction(participant, action) },
                        onStageUnitIncrement = { onStageUnitIncrement(participant) },
                        onStageUnitDecrement = { onStageUnitDecrement(participant) },
                        onPendingInputChange = { txt -> onPendingInputChange(participant, txt) },
                        onApplyPending = { onApplyPending(participant) },
                        onClearPending = { onClearPending(participant) },
                        onEditManual = { onEditManualScore(participant) },
                        onRename = { onRename(participant) },
                        onRegisterQuedaWin = { onRegisterQuedaWin(participant) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TrucoTeamColumn(
    participant: Participant,
    goal: Int,
    allowNegative: Boolean,
    pending: PendingScoreChange?,
    quickActions: List<QuickAction>,
    enabled: Boolean,
    onStageQuickAction: (QuickAction) -> Unit,
    onStageUnitIncrement: () -> Unit,
    onStageUnitDecrement: () -> Unit,
    onPendingInputChange: (String) -> Unit,
    onApplyPending: () -> Unit,
    onClearPending: () -> Unit,
    onEditManual: () -> Unit,
    onRename: () -> Unit,
    onRegisterQuedaWin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reachedGoal = participant.currentScore >= goal
    val pendingDelta = pending?.delta ?: 0
    val inputText = pending?.inputText.orEmpty()
    val previewScore = ScoringEngine.applyDelta(participant.currentScore, pendingDelta, allowNegative)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (reachedGoal) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(enabled = enabled, onClick = onRename)
            ) {
                Text(
                    text = participant.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Renomear",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.height(16.dp)
                )
            }

            if (!participant.partnerName.isNullOrBlank()) {
                Text(
                    text = participant.partnerName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            if (participant.quedasWon > 0) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = "Quedas: ${participant.quedasWon}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Text(
                text = participant.currentScore.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(enabled = enabled, onClick = onEditManual)
            )
            Text(
                text = "Meta: $goal",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Campo digitável + botões -1 e +1 unitários
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(onClick = onStageUnitDecrement, enabled = enabled) {
                    Icon(Icons.Default.Remove, contentDescription = "Diminuir 1")
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onPendingInputChange,
                    placeholder = { Text("0") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(onClick = onStageUnitIncrement, enabled = enabled) {
                    Icon(Icons.Default.Add, contentDescription = "Aumentar 1")
                }
            }

            if (pendingDelta != 0 && enabled) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Novo placar: $previewScore",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = onApplyPending,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aplicar")
                            }
                            IconButton(onClick = onClearPending) {
                                Icon(Icons.Default.Close, contentDescription = "Limpar")
                            }
                        }
                    }
                }
            }

            // Botões clicáveis padrão (Truco 3, Seis 6, Nove 9, Doze 12...)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                quickActions.forEach { action ->
                    FilledTonalButton(
                        onClick = { onStageQuickAction(action) },
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (action.delta >= 3) "${action.label} (+${action.delta})" else action.label,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (reachedGoal && enabled) {
                Button(
                    onClick = onRegisterQuedaWin,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Fechar Queda")
                }
            }
        }
    }
}
