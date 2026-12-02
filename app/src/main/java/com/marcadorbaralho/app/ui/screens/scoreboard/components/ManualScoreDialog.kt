package com.marcadorbaralho.app.ui.screens.scoreboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.marcadorbaralho.app.domain.model.Participant

@Composable
fun ManualScoreDialog(
    participant: Participant,
    allowNegative: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (newScore: Int, note: String) -> Unit
) {
    var scoreText by remember(participant.id) { mutableStateOf(participant.currentScore.toString()) }
    var noteText by remember(participant.id) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar pontuação • ${participant.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Esta alteração será marcada no histórico de auditoria como edição manual.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { input ->
                        if (input.isEmpty() || (allowNegative && input == "-") || input.toIntOrNull() != null) {
                            scoreText = input
                        }
                    },
                    label = { Text("Nova pontuação") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Motivo (opcional)") },
                    placeholder = { Text("Ex.: Correção de contagem") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = scoreText.toIntOrNull() ?: return@Button
                    onConfirm(value, noteText)
                },
                enabled = scoreText.toIntOrNull() != null
            ) {
                Text("Salvar")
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
fun RenameParticipantDialog(
    participant: Participant,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var nameText by remember(participant.id) { mutableStateOf(participant.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Renomear participante") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Alterações de nome durante a partida também ficam registradas na auditoria.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Novo nome") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nameText) },
                enabled = nameText.isNotBlank()
            ) {
                Text("Alterar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
