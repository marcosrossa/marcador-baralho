package com.marcadorbaralho.app.ui.screens.scoreboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.marcadorbaralho.app.domain.ScoringEngine
import com.marcadorbaralho.app.domain.model.QuickAction
import com.marcadorbaralho.app.ui.screens.scoreboard.RoundSheetState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerRoundSheet(
    sheetState: RoundSheetState,
    quickActions: List<QuickAction>,
    allowNegativeTotal: Boolean,
    hasExistingEntry: Boolean,
    currentRoundWinnerId: Long?,
    onStageDelta: (Int) -> Unit,
    onDraftTextChange: (String) -> Unit,
    onConfirmPoints: () -> Unit,
    onMarkBateu: () -> Unit,
    onClearEntry: () -> Unit,
    onDismiss: () -> Unit
) {
    val modalState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val participant = sheetState.participant
    val delta = sheetState.parsedDelta
    val previewTotal = ScoringEngine.applyDelta(participant.currentScore, delta, allowNegativeTotal)
    val isCurrentWinner = currentRoundWinnerId == participant.id

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cabeçalho com nome, prévia e botão Bateu (0 pts)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = participant.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (delta != 0) {
                            "Total: ${participant.currentScore} → $previewTotal (${if (delta > 0) "+$delta" else "$delta"})"
                        } else {
                            "Pontuação atual: ${participant.currentScore}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (delta < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                FilledTonalButton(
                    onClick = onMarkBateu,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCurrentWinner) "Bateu (0) ✓" else "Bateu (0 pts)",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (currentRoundWinnerId != null && !isCurrentWinner) {
                Text(
                    text = "Apenas 1 batida por rodada: marcar que ${participant.name} bateu substitui a batida anterior.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Grade rápida (1 a 10 no Pontinho, ou botões do jogo)
            if (quickActions.isNotEmpty()) {
                if (quickActions.size == 10) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickActions.chunked(5).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { action ->
                                    FilledTonalButton(
                                        onClick = { onStageDelta(action.delta) },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 10.dp),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(action.label, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickActions.forEach { action ->
                            FilledTonalButton(
                                onClick = { onStageDelta(action.delta) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(action.label, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Botão - (tirar/diminuir 1) / campo manual / + (somar 1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onStageDelta(-1) },
                    modifier = Modifier.height(52.dp).width(52.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Diminuir ou retirar 1 ponto")
                }

                OutlinedTextField(
                    value = sheetState.draftText,
                    onValueChange = onDraftTextChange,
                    label = { Text("Pontos na rodada") },
                    placeholder = { Text("0 (ou manual)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )

                FilledTonalIconButton(
                    onClick = { onStageDelta(+1) },
                    modifier = Modifier.height(52.dp).width(52.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Aumentar 1 ponto")
                }
            }

            // Ações de confirmar ou limpar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (hasExistingEntry) {
                    OutlinedButton(
                        onClick = onClearEntry,
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Limpar")
                    }
                }

                Button(
                    onClick = onConfirmPoints,
                    colors = if (delta < 0) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            delta > 0 -> "Definir +$delta na rodada"
                            delta < 0 -> "Definir $delta (retirar)"
                            else -> "Definir 0 na rodada"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
