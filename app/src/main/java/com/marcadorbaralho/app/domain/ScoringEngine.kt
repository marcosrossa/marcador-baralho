package com.marcadorbaralho.app.domain

import com.marcadorbaralho.app.domain.model.Participant
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.domain.model.WinCondition

object ScoringEngine {

    fun applyDelta(currentScore: Int, delta: Int, allowNegative: Boolean): Int {
        val raw = currentScore + delta
        return if (allowNegative) raw else raw.coerceAtLeast(0)
    }

    fun clampScore(targetScore: Int, allowNegative: Boolean): Int {
        return if (allowNegative) targetScore else targetScore.coerceAtLeast(0)
    }

    /**
     * No modelo padronizado de 0 até X, o jogador é eliminado quando atinge ou ultrapassa o limite X.
     */
    fun shouldEliminate(
        newScore: Int,
        uiMode: UiMode,
        eliminationScore: Int?
    ): Boolean {
        if (uiMode != UiMode.MULTIPLAYER_ELIMINATION || eliminationScore == null || eliminationScore <= 0) {
            return false
        }
        return newScore >= eliminationScore
    }

    /**
     * Ao reentrar ("colar") no modelo crescente 0 -> X, o jogador entra com a maior pontuação
     * dentre os jogadores ainda ativos (mais próxima do limite), ou fallbackInitialScore.
     */
    fun calculateReentryScore(participants: List<Participant>, fallbackInitialScore: Int): Int {
        val activeScores = participants.filter { !it.isEliminated }.map { it.currentScore }
        return activeScores.maxOrNull() ?: fallbackInitialScore
    }

    fun evaluateTrucoAlert(
        templateSlug: String,
        participants: List<Participant>,
        targetScore: Int?
    ): String? {
        val goal = targetScore ?: 12
        if (goal <= 2) return null

        val isMineiro = templateSlug.contains("mineiro", ignoreCase = true)
        val specialThreshold = if (isMineiro) (goal - 2).coerceAtLeast(1) else (goal - 1).coerceAtLeast(1)

        val atThreshold = participants.filter { it.currentScore == specialThreshold }
        if (atThreshold.isEmpty()) return null

        return when {
            atThreshold.size >= 2 -> "Mão de Ferro! (${atThreshold.joinToString(" x ") { it.name }} com $specialThreshold pts)"
            isMineiro -> "Mão de 10 para ${atThreshold.first().name}!"
            else -> "Mão de 11 para ${atThreshold.first().name}!"
        }
    }

    fun detectWinner(
        winCondition: WinCondition,
        participants: List<Participant>,
        targetScore: Int?
    ): Participant? {
        if (participants.isEmpty()) return null
        return when (winCondition) {
            WinCondition.HIGHEST_REACHES_TARGET -> {
                val goal = targetScore ?: return null
                participants
                    .filter { it.currentScore >= goal }
                    .maxByOrNull { it.currentScore }
            }
            WinCondition.LAST_STANDING -> {
                val active = participants.filter { !it.isEliminated }
                if (participants.size >= 2 && active.size == 1) active.first() else null
            }
            WinCondition.LOWEST_SCORE -> {
                val goal = targetScore ?: return null
                if (participants.any { it.currentScore >= goal }) {
                    participants.minByOrNull { it.currentScore }
                } else {
                    null
                }
            }
        }
    }
}
