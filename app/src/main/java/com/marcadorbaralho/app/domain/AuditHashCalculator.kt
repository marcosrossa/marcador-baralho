package com.marcadorbaralho.app.domain

import com.marcadorbaralho.app.domain.model.AuditActionType
import com.marcadorbaralho.app.domain.model.AuditIntegrityReport
import com.marcadorbaralho.app.domain.model.AuditLogEntry
import java.security.MessageDigest

object AuditHashCalculator {
    const val GENESIS_HASH = "GENESIS"
    private const val RAPID_EDIT_WINDOW_MS = 2_500L

    fun computeHash(
        previousHash: String,
        matchId: Long,
        sequenceNumber: Int,
        timestampMillis: Long,
        participantId: Long,
        previousScore: Int,
        newScore: Int,
        delta: Int,
        actionType: AuditActionType,
        participantNameSnapshot: String
    ): String {
        val payload = listOf(
            previousHash,
            matchId.toString(),
            sequenceNumber.toString(),
            timestampMillis.toString(),
            participantId.toString(),
            previousScore.toString(),
            newScore.toString(),
            delta.toString(),
            actionType.name,
            participantNameSnapshot
        ).joinToString("|")

        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyChain(logsAsc: List<AuditLogEntry>): AuditIntegrityReport {
        var expectedPrevious = GENESIS_HASH
        var suspiciousCount = 0

        for ((index, entry) in logsAsc.withIndex()) {
            if (entry.isSuspicious) suspiciousCount++

            val expectedSeq = index + 1
            if (entry.sequenceNumber != expectedSeq || entry.previousHash != expectedPrevious) {
                return AuditIntegrityReport(
                    isValid = false,
                    totalEntries = logsAsc.size,
                    suspiciousEntries = suspiciousCount,
                    brokenSequenceNumber = entry.sequenceNumber
                )
            }

            val recomputed = computeHash(
                previousHash = entry.previousHash,
                matchId = entry.matchId,
                sequenceNumber = entry.sequenceNumber,
                timestampMillis = entry.timestampMillis,
                participantId = entry.participantId,
                previousScore = entry.previousScore,
                newScore = entry.newScore,
                delta = entry.delta,
                actionType = entry.actionType,
                participantNameSnapshot = entry.participantNameSnapshot
            )

            if (recomputed != entry.entryHash) {
                return AuditIntegrityReport(
                    isValid = false,
                    totalEntries = logsAsc.size,
                    suspiciousEntries = suspiciousCount,
                    brokenSequenceNumber = entry.sequenceNumber
                )
            }

            expectedPrevious = entry.entryHash
        }

        return AuditIntegrityReport(
            isValid = true,
            totalEntries = logsAsc.size,
            suspiciousEntries = suspiciousCount,
            brokenSequenceNumber = null
        )
    }

    fun evaluateSuspicion(
        actionType: AuditActionType,
        delta: Int,
        gameUsesNegativeQuickActions: Boolean,
        nowMillis: Long,
        previousParticipantLogTimestamp: Long?
    ): Pair<Boolean, String?> {
        return when (actionType) {
            AuditActionType.MANUAL_EDIT -> true to "Pontuação editada manualmente por digitação"
            AuditActionType.UNDO -> true to "Lançamento anterior desfeito"
            AuditActionType.NAME_CHANGE -> true to "Nome do jogador/time alterado no meio da partida"
            AuditActionType.REENTRY -> true to "Reentrada / Colagem de jogador eliminado"
            AuditActionType.DECREMENT -> {
                if (!gameUsesNegativeQuickActions && delta < 0) {
                    true to "Subtração manual de pontos"
                } else {
                    checkRapidEdit(nowMillis, previousParticipantLogTimestamp)
                }
            }
            AuditActionType.INCREMENT,
            AuditActionType.QUICK_BUTTON -> checkRapidEdit(nowMillis, previousParticipantLogTimestamp)
            AuditActionType.ROUND_ENTRY,
            AuditActionType.QUEDA_WIN,
            AuditActionType.ROUND_WIN -> false to null
        }
    }

    private fun checkRapidEdit(nowMillis: Long, previousTimestamp: Long?): Pair<Boolean, String?> {
        if (previousTimestamp != null && (nowMillis - previousTimestamp) in 0 until RAPID_EDIT_WINDOW_MS) {
            return true to "Múltiplas alterações rápidas (< 2,5s) no mesmo participante"
        }
        return false to null
    }
}
