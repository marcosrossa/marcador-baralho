package com.marcadorbaralho.app.ui.screens.scoreboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.ScoringEngine
import com.marcadorbaralho.app.domain.model.AuditActionType
import com.marcadorbaralho.app.domain.model.MatchDetails
import com.marcadorbaralho.app.domain.model.MatchStatus
import com.marcadorbaralho.app.domain.model.Participant
import com.marcadorbaralho.app.domain.model.QuickAction
import com.marcadorbaralho.app.domain.model.UiMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PendingScoreChange(
    val delta: Int = 0,
    val inputText: String = "",
    val steps: List<String> = emptyList(),
    val isTypedManually: Boolean = false
)

sealed interface RoundEntry {
    data object Bateu : RoundEntry
    data class Points(val delta: Int) : RoundEntry
}

data class RoundSheetState(
    val participant: Participant,
    val draftText: String = ""
) {
    val parsedDelta: Int get() = draftText.toIntOrNull() ?: 0
}

data class ScoreboardUiState(
    val isLoading: Boolean = true,
    val matchDetails: MatchDetails? = null,
    val trucoAlert: String? = null,
    val suggestedWinner: Participant? = null,
    val suspiciousCount: Int = 0,
    val pendingByParticipant: Map<Long, PendingScoreChange> = emptyMap(),
    val roundEntries: Map<Long, RoundEntry> = emptyMap(),
    val activeRoundSheet: RoundSheetState? = null,
    val editingScoreParticipant: Participant? = null,
    val renamingParticipant: Participant? = null
) {
    val activeParticipantsCount: Int
        get() = matchDetails?.participants?.count { !it.isEliminated } ?: 0

    val filledActiveCount: Int
        get() {
            val activeIds = matchDetails?.participants?.filter { !it.isEliminated }?.map { it.id }?.toSet() ?: emptySet()
            return roundEntries.keys.count { it in activeIds }
        }

    val allActiveRoundEntriesFilled: Boolean
        get() = activeParticipantsCount > 0 && filledActiveCount == activeParticipantsCount

    val currentRoundWinnerId: Long?
        get() = roundEntries.entries.firstOrNull { it.value is RoundEntry.Bateu }?.key
}

class ScoreboardViewModel(
    private val matchId: Long,
    private val repository: CardGameRepository
) : ViewModel() {

    private val pendingChanges = MutableStateFlow<Map<Long, PendingScoreChange>>(emptyMap())
    private val roundEntries = MutableStateFlow<Map<Long, RoundEntry>>(emptyMap())
    private val activeRoundSheet = MutableStateFlow<RoundSheetState?>(null)
    private val editingScoreParticipant = MutableStateFlow<Participant?>(null)
    private val renamingParticipant = MutableStateFlow<Participant?>(null)

    val uiState: StateFlow<ScoreboardUiState> = combine(
        repository.observeMatchDetails(matchId),
        pendingChanges,
        roundEntries,
        activeRoundSheet,
        editingScoreParticipant,
        renamingParticipant
    ) { values ->
        val details = values[0] as MatchDetails?
        @Suppress("UNCHECKED_CAST")
        val pending = values[1] as Map<Long, PendingScoreChange>
        @Suppress("UNCHECKED_CAST")
        val entries = values[2] as Map<Long, RoundEntry>
        val sheet = values[3] as RoundSheetState?
        val editScoreTarget = values[4] as Participant?
        val renameTarget = values[5] as Participant?

        if (details == null) {
            ScoreboardUiState(isLoading = false, matchDetails = null)
        } else {
            val trucoAlert = if (details.gameTemplate.uiMode == UiMode.TRUCO_DUEL) {
                ScoringEngine.evaluateTrucoAlert(
                    templateSlug = details.gameTemplate.slug,
                    participants = details.participants,
                    targetScore = details.targetScore
                )
            } else null

            val suggestedWinner = if (details.status == MatchStatus.IN_PROGRESS) {
                ScoringEngine.detectWinner(
                    winCondition = details.gameTemplate.winCondition,
                    participants = details.participants,
                    targetScore = details.targetScore
                )
            } else null

            ScoreboardUiState(
                isLoading = false,
                matchDetails = details,
                trucoAlert = trucoAlert,
                suggestedWinner = suggestedWinner,
                suspiciousCount = details.auditLogs.count { it.isSuspicious },
                pendingByParticipant = pending,
                roundEntries = entries,
                activeRoundSheet = sheet,
                editingScoreParticipant = editScoreTarget,
                renamingParticipant = renameTarget
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScoreboardUiState()
    )

    // --- Fluxo de Rodada na Tela Única (Pontinho / Pife / Buraco / etc.) ---

    fun openPlayerRoundSheet(participant: Participant) {
        if (participant.isEliminated) return
        val existing = roundEntries.value[participant.id]
        val initialText = when (existing) {
            is RoundEntry.Points -> if (existing.delta > 0) "+${existing.delta}" else "${existing.delta}"
            else -> ""
        }
        activeRoundSheet.value = RoundSheetState(participant = participant, draftText = initialText)
    }

    fun closePlayerRoundSheet() {
        activeRoundSheet.value = null
    }

    fun stageSheetDelta(delta: Int) {
        activeRoundSheet.update { sheet ->
            if (sheet == null) return@update null
            val next = sheet.parsedDelta + delta
            val nextText = when {
                next > 0 -> "+$next"
                next < 0 -> "$next"
                else -> ""
            }
            sheet.copy(draftText = nextText)
        }
    }

    fun updateSheetDraftText(raw: String) {
        if (raw.isNotEmpty() && raw != "-" && raw != "+" && raw.toIntOrNull() == null) return
        activeRoundSheet.update { it?.copy(draftText = raw) }
    }

    fun confirmSheetPoints() {
        val sheet = activeRoundSheet.value ?: return
        val delta = sheet.parsedDelta
        roundEntries.update { current ->
            current + (sheet.participant.id to RoundEntry.Points(delta))
        }
        activeRoundSheet.value = null
    }

    fun markSheetPlayerBateu() {
        val sheet = activeRoundSheet.value ?: return
        roundEntries.update { current ->
            // Apenas 1 batida permitida por rodada: remove batida anterior se existir
            val withoutPreviousBateu = current.filterValues { it !is RoundEntry.Bateu }
            withoutPreviousBateu + (sheet.participant.id to RoundEntry.Bateu)
        }
        activeRoundSheet.value = null
    }

    fun clearSheetPlayerEntry() {
        val sheet = activeRoundSheet.value ?: return
        roundEntries.update { it - sheet.participant.id }
        activeRoundSheet.value = null
    }

    fun commitCurrentRound() {
        val entries = roundEntries.value
        if (entries.isEmpty()) return

        val winnerId = entries.entries.firstOrNull { it.value is RoundEntry.Bateu }?.key
        val deltas = entries.mapValues { (_, entry) ->
            when (entry) {
                is RoundEntry.Bateu -> 0
                is RoundEntry.Points -> entry.delta
            }
        }

        roundEntries.value = emptyMap()
        activeRoundSheet.value = null

        viewModelScope.launch {
            repository.recordBatchRound(
                matchId = matchId,
                deltasByParticipant = deltas,
                winnerParticipantId = winnerId
            )
        }
    }

    // --- Fluxo Truco (preservado) ---

    fun stageQuickAction(participant: Participant, action: QuickAction) {
        stageDelta(participant.id, action.delta, action.label)
    }

    fun stageUnitIncrement(participant: Participant) {
        stageDelta(participant.id, +1, "+1")
    }

    fun stageUnitDecrement(participant: Participant) {
        stageDelta(participant.id, -1, "-1")
    }

    fun updatePendingInputText(participant: Participant, rawInput: String) {
        if (rawInput.isNotEmpty() && rawInput != "-" && rawInput != "+" && rawInput.toIntOrNull() == null) {
            return
        }
        pendingChanges.update { current ->
            if (rawInput.isEmpty()) {
                current - participant.id
            } else {
                val parsed = rawInput.toIntOrNull() ?: 0
                current + (participant.id to PendingScoreChange(
                    delta = parsed,
                    inputText = rawInput,
                    steps = listOf("Digitado: $rawInput"),
                    isTypedManually = true
                ))
            }
        }
    }

    private fun stageDelta(participantId: Long, delta: Int, label: String) {
        pendingChanges.update { current ->
            val prev = current[participantId] ?: PendingScoreChange()
            val nextDelta = prev.delta + delta
            if (nextDelta == 0) {
                current - participantId
            } else {
                current + (participantId to PendingScoreChange(
                    delta = nextDelta,
                    inputText = if (nextDelta > 0) "+$nextDelta" else "$nextDelta",
                    steps = prev.steps + label,
                    isTypedManually = prev.isTypedManually
                ))
            }
        }
    }

    fun clearPending(participant: Participant) {
        pendingChanges.update { it - participant.id }
    }

    fun applyPending(participant: Participant) {
        val pending = pendingChanges.value[participant.id] ?: return
        if (pending.delta == 0) return

        pendingChanges.update { it - participant.id }

        val formattedDelta = if (pending.delta > 0) "+${pending.delta}" else "${pending.delta}"
        val summarySteps = pending.steps.takeLast(6).joinToString(" ")
        val actionType = when {
            pending.isTypedManually -> AuditActionType.MANUAL_EDIT
            pending.steps.all { it == "+1" } -> AuditActionType.INCREMENT
            pending.steps.all { it == "-1" } -> AuditActionType.DECREMENT
            else -> AuditActionType.QUICK_BUTTON
        }

        viewModelScope.launch {
            repository.applyScoreDelta(
                matchId = matchId,
                participantId = participant.id,
                delta = pending.delta,
                actionType = actionType,
                actionLabel = "Aplicado $formattedDelta",
                note = if (summarySteps.isNotBlank()) "Seleção: $summarySteps" else ""
            )
        }
    }

    // --- Ações gerais ---

    fun openManualScoreEditor(participant: Participant) {
        editingScoreParticipant.value = participant
    }

    fun closeManualScoreEditor() {
        editingScoreParticipant.value = null
    }

    fun saveManualScore(participant: Participant, newScore: Int, note: String) {
        editingScoreParticipant.value = null
        pendingChanges.update { it - participant.id }
        viewModelScope.launch {
            repository.setManualScore(
                matchId = matchId,
                participantId = participant.id,
                targetNewScore = newScore,
                note = note
            )
        }
    }

    fun openRenameDialog(participant: Participant) {
        renamingParticipant.value = participant
    }

    fun closeRenameDialog() {
        renamingParticipant.value = null
    }

    fun saveParticipantName(participant: Participant, newName: String) {
        renamingParticipant.value = null
        viewModelScope.launch {
            repository.renameParticipant(matchId, participant.id, newName)
        }
    }

    fun undoLast() {
        viewModelScope.launch {
            repository.undoLastAction(matchId)
        }
    }

    fun registerTrucoQuedaWin(winner: Participant) {
        pendingChanges.value = emptyMap()
        viewModelScope.launch {
            repository.recordTrucoQuedaWinAndReset(matchId, winner.id)
        }
    }

    fun reentryParticipant(participant: Participant) {
        roundEntries.update { it - participant.id }
        viewModelScope.launch {
            repository.reentryEliminatedParticipant(matchId, participant.id)
        }
    }

    fun finishMatch(
        winnerName: String?,
        winnerProfileId: Long? = null,
        secondaryWinnerProfileId: Long? = null
    ) {
        pendingChanges.value = emptyMap()
        roundEntries.value = emptyMap()
        activeRoundSheet.value = null
        viewModelScope.launch {
            repository.finishMatch(matchId, winnerName, winnerProfileId, secondaryWinnerProfileId)
        }
    }

    fun playAgain(
        winnerName: String?,
        winnerProfileId: Long? = null,
        secondaryWinnerProfileId: Long? = null,
        onNewMatchCreated: (Long) -> Unit
    ) {
        pendingChanges.value = emptyMap()
        roundEntries.value = emptyMap()
        activeRoundSheet.value = null
        viewModelScope.launch {
            val newMatchId = repository.finishAndRematch(
                matchId = matchId,
                winnerName = winnerName,
                winnerProfileId = winnerProfileId,
                secondaryWinnerProfileId = secondaryWinnerProfileId
            )
            if (newMatchId != null) {
                onNewMatchCreated(newMatchId)
            }
        }
    }

    class Factory(
        private val matchId: Long,
        private val repository: CardGameRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ScoreboardViewModel(matchId, repository) as T
    }
}
