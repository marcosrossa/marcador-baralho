package com.marcadorbaralho.app.domain

import com.marcadorbaralho.app.domain.model.Participant
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.domain.model.WinCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringEngineTest {

    private fun participant(
        id: Long,
        name: String,
        score: Int,
        eliminated: Boolean = false
    ) = Participant(
        id = id,
        matchId = 1L,
        positionOrder = id.toInt(),
        name = name,
        currentScore = score,
        quedasWon = 0,
        roundsWon = 0,
        isEliminated = eliminated,
        reentriesCount = 0
    )

    @Test
    fun `applyDelta respects allowNegative flag`() {
        assertEquals(0, ScoringEngine.applyDelta(currentScore = 3, delta = -10, allowNegative = false))
        assertEquals(-7, ScoringEngine.applyDelta(currentScore = 3, delta = -10, allowNegative = true))
    }

    @Test
    fun `shouldEliminate triggers when score reaches or exceeds X in elimination mode`() {
        assertTrue(ScoringEngine.shouldEliminate(99, UiMode.MULTIPLAYER_ELIMINATION, 99))
        assertTrue(ScoringEngine.shouldEliminate(105, UiMode.MULTIPLAYER_ELIMINATION, 99))
        assertFalse(ScoringEngine.shouldEliminate(98, UiMode.MULTIPLAYER_ELIMINATION, 99))
        assertFalse(ScoringEngine.shouldEliminate(99, UiMode.TRUCO_DUEL, 99))
    }

    @Test
    fun `calculateReentryScore picks highest active score in 0 to X mode`() {
        val participants = listOf(
            participant(1, "Ana", 45),
            participant(2, "Beto", 72),
            participant(3, "Caio", 102, eliminated = true)
        )
        assertEquals(72, ScoringEngine.calculateReentryScore(participants, fallbackInitialScore = 0))
    }

    @Test
    fun `evaluateTrucoAlert detects mao de 11 and mao de ferro`() {
        val mao11 = listOf(
            participant(1, "NÓS", 11),
            participant(2, "ELES", 6)
        )
        assertEquals("Mão de 11 para NÓS!", ScoringEngine.evaluateTrucoAlert("truco-paulista", mao11, 12))

        val maoFerro = listOf(
            participant(1, "NÓS", 11),
            participant(2, "ELES", 11)
        )
        assertTrue(ScoringEngine.evaluateTrucoAlert("truco-paulista", maoFerro, 12)!!.startsWith("Mão de Ferro!"))
    }

    @Test
    fun `detectWinner finds target winner and last standing`() {
        val truco = listOf(
            participant(1, "NÓS", 12),
            participant(2, "ELES", 9)
        )
        assertEquals("NÓS", ScoringEngine.detectWinner(WinCondition.HIGHEST_REACHES_TARGET, truco, 12)?.name)

        val pontinho = listOf(
            participant(1, "Ana", 65),
            participant(2, "Beto", 102, eliminated = true)
        )
        assertEquals("Ana", ScoringEngine.detectWinner(WinCondition.LAST_STANDING, pontinho, 99)?.name)

        val ongoing = listOf(
            participant(1, "Ana", 15),
            participant(2, "Beto", 10)
        )
        assertNull(ScoringEngine.detectWinner(WinCondition.LAST_STANDING, ongoing, 99))
    }
}
