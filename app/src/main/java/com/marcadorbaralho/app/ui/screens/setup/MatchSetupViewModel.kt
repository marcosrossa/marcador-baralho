package com.marcadorbaralho.app.ui.screens.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.model.GamePreset
import com.marcadorbaralho.app.domain.model.GameTemplate
import com.marcadorbaralho.app.domain.model.PlayerProfile
import com.marcadorbaralho.app.domain.model.PresetSlot
import com.marcadorbaralho.app.domain.model.UiMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TrucoFormat(val label: String) {
    INDIVIDUAL("Individual"),
    DUOS("Duplas")
}

data class ParticipantSlot(
    val name: String,
    val profileId: Long? = null,
    val partnerName: String = "",
    val secondaryProfileId: Long? = null,
    val primaryMemberName: String = ""
)

data class MatchSetupUiState(
    val isLoading: Boolean = true,
    val template: GameTemplate? = null,
    val trucoFormat: TrucoFormat = TrucoFormat.DUOS,
    val availableProfiles: List<PlayerProfile> = emptyList(),
    val presets: List<GamePreset> = emptyList(),
    val selectedPresetId: Long? = null,
    val slots: List<ParticipantSlot> = emptyList(),
    val initialScoreText: String = "0",
    val targetScoreText: String = "",
    val eliminationScoreText: String = "",
    val presetSavedMessage: String? = null,
    val errorMessage: String? = null
)

class MatchSetupViewModel(
    private val templateId: Long,
    private val repository: CardGameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchSetupUiState())
    val uiState: StateFlow<MatchSetupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val template = repository.getGameTemplate(templateId)
            if (template == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Jogo não encontrado") }
            } else {
                val defaultIsDuos = supportsTeamFormat(template) &&
                    template.defaultNames.take(2) == listOf("NÓS", "ELES")
                val initialSlots = buildList {
                    for (i in 0 until template.defaultPlayers) {
                        add(ParticipantSlot(name = template.defaultNames.getOrNull(i) ?: "Jogador ${i + 1}"))
                    }
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        template = template,
                        trucoFormat = if (defaultIsDuos) TrucoFormat.DUOS else TrucoFormat.INDIVIDUAL,
                        slots = initialSlots,
                        initialScoreText = template.initialScore.toString(),
                        targetScoreText = template.targetScore?.toString().orEmpty(),
                        eliminationScoreText = template.eliminationScore?.toString().orEmpty()
                    )
                }
            }
        }
        viewModelScope.launch {
            repository.observePlayerProfiles().collect { profiles ->
                _uiState.update { it.copy(availableProfiles = profiles) }
            }
        }
        viewModelScope.launch {
            repository.observePresetsForGame(templateId).collect { presets ->
                _uiState.update { it.copy(presets = presets) }
            }
        }
    }

    private fun supportsTeamFormat(template: GameTemplate?): Boolean =
        template?.uiMode == UiMode.TRUCO_DUEL || template?.uiMode == UiMode.ROUND_TABLE

    fun applyPreset(preset: GamePreset) {
        val loadedSlots = preset.slots.map { s ->
            ParticipantSlot(
                name = s.name,
                profileId = s.profileId,
                primaryMemberName = s.primaryMemberName,
                partnerName = s.partnerName,
                secondaryProfileId = s.secondaryProfileId
            )
        }
        _uiState.update { state ->
            state.copy(
                selectedPresetId = preset.id,
                trucoFormat = if (preset.isDuos) TrucoFormat.DUOS else TrucoFormat.INDIVIDUAL,
                initialScoreText = preset.initialScore.toString(),
                targetScoreText = preset.targetScore?.toString().orEmpty(),
                eliminationScoreText = preset.eliminationScore?.toString().orEmpty(),
                slots = if (loadedSlots.size >= 2) loadedSlots else state.slots,
                presetSavedMessage = "Pré-definição \"${preset.name}\" carregada! Você pode editar se precisar."
            )
        }
    }

    fun saveNamedPreset(presetName: String) {
        val clean = presetName.trim()
        if (clean.isEmpty()) return

        val state = _uiState.value
        val template = state.template ?: return
        val initialScore = state.initialScoreText.toIntOrNull() ?: template.initialScore
        val targetScore = state.targetScoreText.toIntOrNull()
        val eliminationScore = state.eliminationScoreText.toIntOrNull()
        val isDuos = supportsTeamFormat(template) && state.trucoFormat == TrucoFormat.DUOS

        val presetSlots = state.slots.map { slot ->
            PresetSlot(
                name = slot.name.trim().ifEmpty { "Jogador" },
                profileId = slot.profileId,
                primaryMemberName = slot.primaryMemberName,
                partnerName = slot.partnerName,
                secondaryProfileId = slot.secondaryProfileId
            )
        }

        viewModelScope.launch {
            val newId = repository.saveGamePreset(
                templateId = template.id,
                name = clean,
                isDuos = isDuos,
                initialScore = initialScore,
                targetScore = targetScore,
                eliminationScore = eliminationScore,
                slots = presetSlots
            )
            _uiState.update {
                it.copy(
                    selectedPresetId = newId,
                    presetSavedMessage = "Pré-definição \"$clean\" salva com pontuação e participantes!"
                )
            }
        }
    }

    fun deletePreset(presetId: Long) {
        viewModelScope.launch {
            repository.deleteGamePreset(presetId)
            _uiState.update { state ->
                if (state.selectedPresetId == presetId) {
                    state.copy(selectedPresetId = null)
                } else state
            }
        }
    }

    fun setTrucoFormat(format: TrucoFormat) {
        _uiState.update { state ->
            val updatedSlots = if (format == TrucoFormat.INDIVIDUAL) {
                state.slots.mapIndexed { index, slot ->
                    val defaultName = "Jogador ${index + 1}"
                    slot.copy(
                        name = if (slot.name == "NÓS" || slot.name == "ELES" || slot.name.startsWith("Dupla ")) defaultName else slot.name,
                        partnerName = "",
                        secondaryProfileId = null,
                        primaryMemberName = ""
                    )
                }
            } else {
                val count = state.slots.size.coerceAtLeast(2)
                (0 until count).map { index ->
                    val teamDefault = when (index) {
                        0 -> "NÓS"
                        1 -> "ELES"
                        else -> "Dupla ${index + 1}"
                    }
                    val existing = state.slots.getOrNull(index)
                    ParticipantSlot(
                        name = teamDefault,
                        profileId = existing?.profileId,
                        primaryMemberName = existing?.primaryMemberName ?: existing?.name.orEmpty(),
                        partnerName = existing?.partnerName.orEmpty(),
                        secondaryProfileId = existing?.secondaryProfileId
                    )
                }
            }
            state.copy(trucoFormat = format, slots = updatedSlots)
        }
    }

    fun changePlayerCount(delta: Int) {
        val current = _uiState.value.slots
        val newCount = (current.size + delta).coerceIn(2, 16)
        if (newCount == current.size) return

        val state = _uiState.value
        val template = state.template
        val isDuos = supportsTeamFormat(template) && state.trucoFormat == TrucoFormat.DUOS
        val updated = if (newCount > current.size) {
            current + (current.size until newCount).map { idx ->
                val defaultName = if (isDuos) {
                    when (idx) {
                        0 -> "NÓS"
                        1 -> "ELES"
                        else -> "Dupla ${idx + 1}"
                    }
                } else {
                    template?.defaultNames?.getOrNull(idx) ?: "Jogador ${idx + 1}"
                }
                ParticipantSlot(name = defaultName)
            }
        } else {
            current.take(newCount)
        }
        _uiState.update { it.copy(slots = updated) }
    }

    fun removeSlotAt(index: Int) {
        val current = _uiState.value.slots
        if (current.size <= 2 || index !in current.indices) return
        _uiState.update { state ->
            val mutable = state.slots.toMutableList()
            mutable.removeAt(index)
            state.copy(slots = mutable)
        }
    }

    fun updatePlayerNameManual(index: Int, name: String) {
        _uiState.update { state ->
            val mutable = state.slots.toMutableList()
            if (index in mutable.indices) {
                val isTeamDuos = supportsTeamFormat(state.template) && state.trucoFormat == TrucoFormat.DUOS
                mutable[index] = if (isTeamDuos) {
                    mutable[index].copy(name = name)
                } else {
                    mutable[index].copy(name = name, profileId = null)
                }
            }
            state.copy(slots = mutable)
        }
    }

    fun updateMemberNameManual(index: Int, isPartner: Boolean, memberName: String) {
        _uiState.update { state ->
            val mutable = state.slots.toMutableList()
            if (index in mutable.indices) {
                val current = mutable[index]
                mutable[index] = if (isPartner) {
                    current.copy(partnerName = memberName, secondaryProfileId = null)
                } else {
                    current.copy(primaryMemberName = memberName, profileId = null)
                }
            }
            state.copy(slots = mutable)
        }
    }

    fun assignProfileToSlot(index: Int, profile: PlayerProfile, isPartner: Boolean = false) {
        _uiState.update { state ->
            val mutable = state.slots.toMutableList()
            if (index in mutable.indices) {
                val current = mutable[index]
                val isTeamDuos = supportsTeamFormat(state.template) && state.trucoFormat == TrucoFormat.DUOS
                mutable[index] = when {
                    isTeamDuos && isPartner -> current.copy(partnerName = profile.name, secondaryProfileId = profile.id)
                    isTeamDuos -> current.copy(primaryMemberName = profile.name, profileId = profile.id)
                    else -> current.copy(name = profile.name, profileId = profile.id)
                }
            }
            state.copy(slots = mutable)
        }
    }

    fun createAndAssignProfile(index: Int, name: String, isPartner: Boolean = false) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val id = repository.createPlayerProfile(clean)
            if (id != null) {
                assignProfileToSlot(
                    index = index,
                    profile = PlayerProfile(id = id, name = clean, isSelf = false, createdAtMillis = 0L),
                    isPartner = isPartner
                )
            }
        }
    }

    fun adjustInitialScore(delta: Int) {
        val current = _uiState.value.initialScoreText.toIntOrNull() ?: 0
        val template = _uiState.value.template
        val next = if (template?.allowNegative == false) (current + delta).coerceAtLeast(0) else current + delta
        _uiState.update { it.copy(initialScoreText = next.toString()) }
    }

    fun updateInitialScoreText(value: String) {
        _uiState.update { it.copy(initialScoreText = value) }
    }

    fun adjustTargetOrElimination(delta: Int) {
        val state = _uiState.value
        val template = state.template ?: return
        if (template.uiMode == UiMode.MULTIPLAYER_ELIMINATION) {
            val current = state.eliminationScoreText.toIntOrNull() ?: 0
            val next = (current + delta).coerceAtLeast(1)
            _uiState.update { it.copy(eliminationScoreText = next.toString()) }
        } else {
            val current = state.targetScoreText.toIntOrNull() ?: 0
            val next = (current + delta).coerceAtLeast(1)
            _uiState.update { it.copy(targetScoreText = next.toString()) }
        }
    }

    fun updateTargetScoreText(value: String) {
        _uiState.update { it.copy(targetScoreText = value) }
    }

    fun updateEliminationScoreText(value: String) {
        _uiState.update { it.copy(eliminationScoreText = value) }
    }

    fun startMatch(onCreated: (Long) -> Unit) {
        val state = _uiState.value
        val template = state.template ?: return
        val initialScore = state.initialScoreText.toIntOrNull() ?: template.initialScore
        val targetScore = state.targetScoreText.toIntOrNull()
        val eliminationScore = state.eliminationScoreText.toIntOrNull()

        val supportsTeams = supportsTeamFormat(template)
        val gameNameOverride = if (supportsTeams) {
            when (state.trucoFormat) {
                TrucoFormat.INDIVIDUAL -> "${template.name} (Individual)"
                TrucoFormat.DUOS -> "${template.name} (Duplas)"
            }
        } else {
            null
        }

        val resolvedPartnerSummary = state.slots.map { slot ->
            if (supportsTeams && state.trucoFormat == TrucoFormat.DUOS) {
                listOf(slot.primaryMemberName.trim(), slot.partnerName.trim())
                    .filter { it.isNotEmpty() }
                    .joinToString(" & ")
                    .ifEmpty { null }
            } else {
                null
            }
        }

        viewModelScope.launch {
            val matchId = repository.createMatch(
                templateId = template.id,
                playerNames = state.slots.map { it.name },
                playerProfileIds = state.slots.map { it.profileId },
                secondaryProfileIds = state.slots.map { it.secondaryProfileId },
                partnerNames = resolvedPartnerSummary,
                gameNameOverride = gameNameOverride,
                initialScore = initialScore,
                targetScore = targetScore,
                eliminationScore = eliminationScore
            )
            onCreated(matchId)
        }
    }

    class Factory(
        private val templateId: Long,
        private val repository: CardGameRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            MatchSetupViewModel(templateId, repository) as T
    }
}
