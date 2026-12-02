package com.marcadorbaralho.app.ui.screens.scoreboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.marcadorbaralho.app.domain.model.Participant

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchRoundDialog(
    roundNumber: Int,
    participants: List<Participant>,
    onDismiss: () -> Unit,
    onConfirm: (deltas: Map<Long, Int>, winnerId: Long?, note: String) -> Unit
) {
    val activeParticipants = participants.filter { !it.isEliminated }
    val inputs = remember(participants) {
        mutableStateMapOf<Long, String>().apply {
            activeParticipants.forEach { put(it.id, "") }
        }
    }
    var selectedWinnerId by remember { mutableStateOf<Long?>(null) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lançar Rodada #$roundNumber") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Quem bateu / venceu esta rodada? (opcional)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    activeParticipants.forEach { p ->
                        FilterChip(
                            selected = selectedWinnerId == p.id,
                            onClick = {
                                selectedWinnerId = if (selectedWinnerId == p.id) null else p.id
                            },
                            label = { Text(p.name) }
                        )
                    }
                }

                HorizontalDivider()

                Text(
                    "Informe quantos pontos cada jogador somou nesta rodada (ex.: 12):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                activeParticipants.forEach { p ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                "Atual: ${p.currentScore} • ${p.roundsWon} batida(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = inputs[p.id].orEmpty(),
                            onValueChange = { raw ->
                                if (raw.isEmpty() || raw.toIntOrNull() != null) {
                                    inputs[p.id] = raw
                                }
                            },
                            placeholder = { Text("+0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(104.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Observação da rodada (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val deltas = inputs.mapValues { (_, text) -> text.toIntOrNull() ?: 0 }
                    onConfirm(deltas, selectedWinnerId, note)
                }
            ) {
                Text("Registrar Rodada")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun RoundWinnerDialog(
    roundNumber: Int,
    participants: List<Participant>,
    onDismiss: () -> Unit,
    onSelectWinner: (Participant) -> Unit
) {
    val activeParticipants = participants.filter { !it.isEliminated }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Quem bateu a Rodada #$roundNumber?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Selecione o vencedor da rodada para somar +1 batida no placar dele e avançar para a próxima rodada:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                activeParticipants.forEach { participant ->
                    Button(
                        onClick = { onSelectWinner(participant) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${participant.name} (${participant.roundsWon} batida(s))")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
