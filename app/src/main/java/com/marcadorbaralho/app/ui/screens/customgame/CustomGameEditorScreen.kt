package com.marcadorbaralho.app.ui.screens.customgame

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.ui.theme.appTopBarColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomGameEditorScreen(
    viewModel: CustomGameEditorViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = appTopBarColors(),
                title = { Text("Novo Jogo na Base", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::updateName,
                label = { Text("Nome do jogo *") },
                placeholder = { Text("Ex.: Cacheta da Galera") },
                singleLine = true,
                isError = state.error != null,
                supportingText = state.error?.let { msg -> { Text(msg) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.category,
                onValueChange = viewModel::updateCategory,
                label = { Text("Categoria") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tipo de interface", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UiMode.entries.filter { it != UiMode.DICE_ROLLER }.forEach { mode ->
                    FilterChip(
                        selected = state.uiMode == mode,
                        onClick = { viewModel.updateUiMode(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Jogadores padrão: ${state.defaultPlayers}", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalIconButton(onClick = { viewModel.adjustDefaultPlayers(-1) }) {
                                Icon(Icons.Default.Remove, contentDescription = "Menos")
                            }
                            FilledTonalIconButton(onClick = { viewModel.adjustDefaultPlayers(1) }) {
                                Icon(Icons.Default.Add, contentDescription = "Mais")
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.initialScoreText,
                            onValueChange = viewModel::updateInitialScoreText,
                            label = { Text("Pts iniciais") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.uiMode == UiMode.MULTIPLAYER_ELIMINATION) {
                            OutlinedTextField(
                                value = state.eliminationScoreText,
                                onValueChange = viewModel::updateEliminationScoreText,
                                label = { Text("Elimina em") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            OutlinedTextField(
                                value = state.targetScoreText,
                                onValueChange = viewModel::updateTargetScoreText,
                                label = { Text("Meta (opcional)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = state.stepAmountText,
                            onValueChange = viewModel::updateStepAmountText,
                            label = { Text("Passo +/-") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Permitir pontuação negativa")
                        Switch(checked = state.allowNegative, onCheckedChange = viewModel::toggleAllowNegative)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Botões de pontuação rápida", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.quickActions.forEachIndexed { index, action ->
                            InputChip(
                                selected = false,
                                onClick = { viewModel.removeQuickAction(index) },
                                label = { Text("${action.label} (${if (action.delta > 0) "+${action.delta}" else action.delta})") },
                                trailingIcon = {
                                    Icon(Icons.Default.Close, contentDescription = "Remover")
                                }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = state.newActionLabel,
                            onValueChange = viewModel::updateNewActionLabel,
                            label = { Text("Rótulo (ex: Truco)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = state.newActionDeltaText,
                            onValueChange = viewModel::updateNewActionDeltaText,
                            label = { Text("Valor (ex: 3 ou -10)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    FilledTonalButton(onClick = viewModel::addQuickAction, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Adicionar botão rápido")
                    }
                }
            }

            OutlinedTextField(
                value = state.rulesSummary,
                onValueChange = viewModel::updateRulesSummary,
                label = { Text("Resumo das regras (opcional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { viewModel.saveGame(onSaved) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salvar Jogo na Base")
            }
        }
    }
}
