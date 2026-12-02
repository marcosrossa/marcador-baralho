package com.marcadorbaralho.app.ui.screens.customgame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.marcadorbaralho.app.data.repository.CardGameRepository
import com.marcadorbaralho.app.domain.model.QuickAction
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.domain.model.WinCondition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomGameEditorUiState(
    val name: String = "",
    val category: String = "Personalizado",
    val uiMode: UiMode = UiMode.ROUND_TABLE,
    val winCondition: WinCondition = WinCondition.HIGHEST_REACHES_TARGET,
    val defaultPlayers: Int = 2,
    val initialScoreText: String = "0",
    val targetScoreText: String = "100",
    val eliminationScoreText: String = "0",
    val stepAmountText: String = "1",
    val allowNegative: Boolean = false,
    val rulesSummary: String = "",
    val quickActions: List<QuickAction> = listOf(
        QuickAction("+1", 1, "Ponto simples"),
        QuickAction("+5", 5, "Bônus")
    ),
    val newActionLabel: String = "",
    val newActionDeltaText: String = "",
    val error: String? = null
)

class CustomGameEditorViewModel(
    private val repository: CardGameRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomGameEditorUiState())
    val uiState: StateFlow<CustomGameEditorUiState> = _uiState.asStateFlow()

    fun updateName(value: String) = _uiState.update { it.copy(name = value, error = null) }
    fun updateCategory(value: String) = _uiState.update { it.copy(category = value) }
    fun updateUiMode(mode: UiMode) = _uiState.update {
        val suggestedWin = when (mode) {
            UiMode.MULTIPLAYER_ELIMINATION -> WinCondition.LAST_STANDING
            else -> WinCondition.HIGHEST_REACHES_TARGET
        }
        it.copy(uiMode = mode, winCondition = suggestedWin)
    }
    fun adjustDefaultPlayers(delta: Int) = _uiState.update {
        it.copy(defaultPlayers = (it.defaultPlayers + delta).coerceIn(2, 16))
    }
    fun updateInitialScoreText(value: String) = _uiState.update { it.copy(initialScoreText = value) }
    fun updateTargetScoreText(value: String) = _uiState.update { it.copy(targetScoreText = value) }
    fun updateEliminationScoreText(value: String) = _uiState.update { it.copy(eliminationScoreText = value) }
    fun updateStepAmountText(value: String) = _uiState.update { it.copy(stepAmountText = value) }
    fun toggleAllowNegative(value: Boolean) = _uiState.update { it.copy(allowNegative = value) }
    fun updateRulesSummary(value: String) = _uiState.update { it.copy(rulesSummary = value) }
    fun updateNewActionLabel(value: String) = _uiState.update { it.copy(newActionLabel = value) }
    fun updateNewActionDeltaText(value: String) = _uiState.update { it.copy(newActionDeltaText = value) }

    fun addQuickAction() {
        val state = _uiState.value
        val label = state.newActionLabel.trim()
        val delta = state.newActionDeltaText.toIntOrNull() ?: return
        if (label.isEmpty() || delta == 0) return

        _uiState.update {
            it.copy(
                quickActions = it.quickActions + QuickAction(label = label, delta = delta),
                newActionLabel = "",
                newActionDeltaText = ""
            )
        }
    }

    fun removeQuickAction(index: Int) {
        _uiState.update { state ->
            val mutable = state.quickActions.toMutableList()
            if (index in mutable.indices) mutable.removeAt(index)
            state.copy(quickActions = mutable)
        }
    }

    fun saveGame(onSaved: (Long) -> Unit) {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.update { it.copy(error = "Informe o nome do jogo.") }
            return
        }

        val initialScore = state.initialScoreText.toIntOrNull() ?: 0
        val targetScore = if (state.uiMode != UiMode.MULTIPLAYER_ELIMINATION) {
            state.targetScoreText.toIntOrNull()
        } else null
        val eliminationScore = if (state.uiMode == UiMode.MULTIPLAYER_ELIMINATION) {
            state.eliminationScoreText.toIntOrNull() ?: 0
        } else null
        val step = (state.stepAmountText.toIntOrNull() ?: 1).coerceAtLeast(1)

        viewModelScope.launch {
            val id = repository.saveCustomGameTemplate(
                name = state.name,
                category = state.category,
                uiMode = state.uiMode,
                winCondition = state.winCondition,
                defaultPlayers = state.defaultPlayers,
                initialScore = initialScore,
                targetScore = targetScore,
                eliminationScore = eliminationScore,
                stepAmount = step,
                allowNegative = state.allowNegative,
                trackQuedas = state.uiMode == UiMode.TRUCO_DUEL,
                quickActions = state.quickActions,
                rulesSummary = state.rulesSummary
            )
            onSaved(id)
        }
    }

    class Factory(private val repository: CardGameRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CustomGameEditorViewModel(repository) as T
    }
}
