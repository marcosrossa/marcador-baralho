package com.marcadorbaralho.app.ui.screens.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.ui.theme.appTopBarColors

private data class ProfilePickTarget(
    val slotIndex: Int,
    val isPartner: Boolean
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MatchSetupScreen(
    viewModel: MatchSetupViewModel,
    onBack: () -> Unit,
    onMatchStarted: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pickTarget by remember { mutableStateOf<ProfilePickTarget?>(null) }
    var showSavePresetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = appTopBarColors(),
                title = { Text(state.template?.name ?: "Configurar Partida") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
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

        val template = state.template ?: return@Scaffold
        val supportsTeams = template.uiMode == UiMode.TRUCO_DUEL || template.uiMode == UiMode.ROUND_TABLE
        val isTeamDuos = supportsTeams && state.trucoFormat == TrucoFormat.DUOS

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pré-definições salvas (ex: Casa da vó)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Pré-definições (pontuação + participantes)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.presets.isEmpty()) {
                        Text(
                            "Nenhuma pré-definição salva ainda. Configure abaixo e salve (ex.: \"Casa da vó\").",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.presets.forEach { preset ->
                                InputChip(
                                    selected = state.selectedPresetId == preset.id,
                                    onClick = { viewModel.applyPreset(preset) },
                                    label = {
                                        val limitText = preset.eliminationScore ?: preset.targetScore
                                        val info = if (limitText != null) " ($limitText)" else ""
                                        Text("${preset.name}$info")
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { viewModel.deletePreset(preset.id) },
                                            modifier = Modifier.height(20.dp).width(20.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Excluir pré-definição")
                                        }
                                    }
                                )
                            }
                        }
                    }

                    state.presetSavedMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (supportsTeams) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Modalidade da Partida",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TrucoFormat.entries.forEach { format ->
                                FilterChip(
                                    selected = state.trucoFormat == format,
                                    onClick = { viewModel.setTrucoFormat(format) },
                                    label = { Text(format.label) }
                                )
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Pontuação da Partida (ajustável)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    AdjustableNumberRow(
                        label = "Pontuação inicial",
                        valueText = state.initialScoreText,
                        onValueChange = viewModel::updateInitialScoreText,
                        onDecrease = { viewModel.adjustInitialScore(-template.stepAmount.coerceAtLeast(1)) },
                        onIncrease = { viewModel.adjustInitialScore(template.stepAmount.coerceAtLeast(1)) }
                    )

                    if (template.uiMode == UiMode.MULTIPLAYER_ELIMINATION) {
                        val step = if ((state.eliminationScoreText.toIntOrNull() ?: 0) >= 50) 5 else 1
                        AdjustableNumberRow(
                            label = "Limite de pontos (elimina ao atingir)",
                            valueText = state.eliminationScoreText,
                            onValueChange = viewModel::updateEliminationScoreText,
                            onDecrease = { viewModel.adjustTargetOrElimination(-step) },
                            onIncrease = { viewModel.adjustTargetOrElimination(step) }
                        )
                    } else {
                        val step = if ((state.targetScoreText.toIntOrNull() ?: 0) >= 100) 50 else 1
                        AdjustableNumberRow(
                            label = "Meta de pontos para vencer",
                            valueText = state.targetScoreText,
                            onValueChange = viewModel::updateTargetScoreText,
                            onDecrease = { viewModel.adjustTargetOrElimination(-step) },
                            onIncrease = { viewModel.adjustTargetOrElimination(step) }
                        )
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isTeamDuos) "Duplas / Times" else "Jogadores / Times",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isTeamDuos) {
                                    "Defina os 2 integrantes de cada dupla para salvar no histórico"
                                } else {
                                    "Escolha um perfil (com histórico) ou digite um nome avulso"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalIconButton(
                                onClick = { viewModel.changePlayerCount(-1) },
                                enabled = state.slots.size > 2
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Diminuir")
                            }
                            Text(
                                text = state.slots.size.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            FilledTonalIconButton(
                                onClick = { viewModel.changePlayerCount(1) },
                                enabled = state.slots.size < 16
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Aumentar")
                            }
                        }
                    }

                    state.slots.forEachIndexed { index, slot ->
                        if (isTeamDuos) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = slot.name,
                                    onValueChange = { viewModel.updatePlayerNameManual(index, it) },
                                    label = { Text("Nome do Time ${index + 1} no placar") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = slot.primaryMemberName,
                                        onValueChange = { viewModel.updateMemberNameManual(index, isPartner = false, memberName = it) },
                                        label = { Text("Integrante 1") },
                                        supportingText = {
                                            Text(if (slot.profileId != null) "Perfil com histórico" else "Nome livre / opcional")
                                        },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalIconButton(onClick = { pickTarget = ProfilePickTarget(index, isPartner = false) }) {
                                        Icon(Icons.Default.Person, contentDescription = "Escolher perfil")
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = slot.partnerName,
                                        onValueChange = { viewModel.updateMemberNameManual(index, isPartner = true, memberName = it) },
                                        label = { Text("Integrante 2 (Parceiro)") },
                                        supportingText = {
                                            Text(if (slot.secondaryProfileId != null) "Perfil com histórico" else "Nome livre / opcional")
                                        },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalIconButton(onClick = { pickTarget = ProfilePickTarget(index, isPartner = true) }) {
                                        Icon(Icons.Default.Person, contentDescription = "Escolher perfil")
                                    }
                                }
                                if (index < state.slots.lastIndex) {
                                    HorizontalDivider()
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = slot.name,
                                    onValueChange = { viewModel.updatePlayerNameManual(index, it) },
                                    label = { Text("Participante ${index + 1}") },
                                    supportingText = {
                                        Text(
                                            if (slot.profileId != null) {
                                                "Perfil vinculado (salva no histórico)"
                                            } else {
                                                "Nome livre (sem histórico de perfil)"
                                            }
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalIconButton(onClick = { pickTarget = ProfilePickTarget(index, isPartner = false) }) {
                                    Icon(Icons.Default.Person, contentDescription = "Escolher perfil salvo")
                                }
                                if (state.slots.size > 2) {
                                    IconButton(onClick = { viewModel.removeSlotAt(index) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Remover participante")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = { showSavePresetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.BookmarkAdded, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Salvar como pré-definição (ex: Casa da vó)")
            }

            Button(
                onClick = { viewModel.startMatch(onMatchStarted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Iniciar Partida", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showSavePresetDialog) {
        var presetName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Salvar pré-definição") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Salva a pontuação atual e todos os participantes configurados para reutilizar depois:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = presetName,
                        onValueChange = { presetName = it },
                        label = { Text("Nome da pré-definição") },
                        placeholder = { Text("Ex.: Casa da vó") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveNamedPreset(presetName)
                        showSavePresetDialog = false
                    },
                    enabled = presetName.isNotBlank()
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    pickTarget?.let { target ->
        var newProfileName by remember { mutableStateOf("") }
        val slot = state.slots.getOrNull(target.slotIndex)
        val currentProfileId = if (target.isPartner) slot?.secondaryProfileId else slot?.profileId

        AlertDialog(
            onDismissRequest = { pickTarget = null },
            title = { Text("Escolher jogador cadastrado") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Selecione um jogador para acumular vitórias no histórico dele:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.availableProfiles.forEach { profile ->
                            FilterChip(
                                selected = currentProfileId == profile.id,
                                onClick = {
                                    viewModel.assignProfileToSlot(target.slotIndex, profile, isPartner = target.isPartner)
                                    pickTarget = null
                                },
                                label = {
                                    Text(if (profile.isSelf) "${profile.name} (Você)" else profile.name)
                                }
                            )
                        }
                    }

                    HorizontalDivider()

                    Text(
                        "Ou cadastre um novo jogador agora:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newProfileName,
                            onValueChange = { newProfileName = it },
                            placeholder = { Text("Ex.: Marcos") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                viewModel.createAndAssignProfile(target.slotIndex, newProfileName, isPartner = target.isPartner)
                                pickTarget = null
                            },
                            enabled = newProfileName.isNotBlank()
                        ) {
                            Text("Criar")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { pickTarget = null }) {
                    Text("Fechar")
                }
            }
        )
    }
}

@Composable
private fun AdjustableNumberRow(
    label: String,
    valueText: String,
    onValueChange: (String) -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilledTonalIconButton(onClick = onDecrease) {
                Icon(Icons.Default.Remove, contentDescription = "Diminuir")
            }
            OutlinedTextField(
                value = valueText,
                onValueChange = { input ->
                    if (input.isEmpty() || input == "-" || input.toIntOrNull() != null) {
                        onValueChange(input)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.width(88.dp)
            )
            FilledTonalIconButton(onClick = onIncrease) {
                Icon(Icons.Default.Add, contentDescription = "Aumentar")
            }
        }
    }
}
