package com.marcadorbaralho.app.domain

import com.marcadorbaralho.app.domain.model.AuditActionType
import com.marcadorbaralho.app.domain.model.AuditLogEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuditHashCalculatorTest {

    @Test
    fun `verifyChain succeeds for valid sequence and fails on tampering`() {
        val hash1 = AuditHashCalculator.computeHash(
            previousHash = AuditHashCalculator.GENESIS_HASH,
            matchId = 1L,
            sequenceNumber = 1,
            timestampMillis = 1000L,
            participantId = 10L,
            previousScore = 0,
            newScore = 3,
            delta = 3,
            actionType = AuditActionType.QUICK_BUTTON,
            participantNameSnapshot = "NÓS"
        )
        val entry1 = AuditLogEntry(
            id = 1L,
            matchId = 1L,
            participantId = 10L,
            sequenceNumber = 1,
            roundNumber = 1,
            timestampMillis = 1000L,
            participantNameSnapshot = "NÓS",
            previousScore = 0,
            newScore = 3,
            delta = 3,
            actionType = AuditActionType.QUICK_BUTTON,
            actionLabel = "Truco",
            note = "",
            isSuspicious = false,
            suspiciousReason = null,
            previousHash = AuditHashCalculator.GENESIS_HASH,
            entryHash = hash1
        )

        val hash2 = AuditHashCalculator.computeHash(
            previousHash = hash1,
            matchId = 1L,
            sequenceNumber = 2,
            timestampMillis = 5000L,
            participantId = 10L,
            previousScore = 3,
            newScore = 9,
            delta = 6,
            actionType = AuditActionType.MANUAL_EDIT,
            participantNameSnapshot = "NÓS"
        )
        val entry2 = entry1.copy(
            id = 2L,
            sequenceNumber = 2,
            timestampMillis = 5000L,
            previousScore = 3,
            newScore = 9,
            delta = 6,
            actionType = AuditActionType.MANUAL_EDIT,
            actionLabel = "Edição manual",
            isSuspicious = true,
            suspiciousReason = "Pontuação editada manualmente",
            previousHash = hash1,
            entryHash = hash2
        )

        val validReport = AuditHashCalculator.verifyChain(listOf(entry1, entry2))
        assertTrue(validReport.isValid)
        assertEquals(2, validReport.totalEntries)
        assertEquals(1, validReport.suspiciousEntries)

        val tampered = entry2.copy(newScore = 12)
        val tamperedReport = AuditHashCalculator.verifyChain(listOf(entry1, tampered))
        assertFalse(tamperedReport.isValid)
        assertEquals(2, tamperedReport.brokenSequenceNumber)
    }

    @Test
    fun `evaluateSuspicion flags manual edits, undo and rapid clicks`() {
        val (manualFlag, _) = AuditHashCalculator.evaluateSuspicion(
            actionType = AuditActionType.MANUAL_EDIT,
            delta = 5,
            gameUsesNegativeQuickActions = false,
            nowMillis = 10_000L,
            previousParticipantLogTimestamp = null
        )
        assertTrue(manualFlag)

        val (rapidFlag, _) = AuditHashCalculator.evaluateSuspicion(
            actionType = AuditActionType.QUICK_BUTTON,
            delta = 3,
            gameUsesNegativeQuickActions = false,
            nowMillis = 10_000L,
            previousParticipantLogTimestamp = 9_000L
        )
        assertTrue(rapidFlag)

        val (normalFlag, _) = AuditHashCalculator.evaluateSuspicion(
            actionType = AuditActionType.QUICK_BUTTON,
            delta = 3,
            gameUsesNegativeQuickActions = false,
            nowMillis = 20_000L,
            previousParticipantLogTimestamp = 10_000L
        )
        assertFalse(normalFlag)
    }
}
