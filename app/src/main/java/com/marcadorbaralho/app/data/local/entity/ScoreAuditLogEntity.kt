package com.marcadorbaralho.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.marcadorbaralho.app.domain.model.AuditActionType
import com.marcadorbaralho.app.domain.model.AuditLogEntry

@Entity(
    tableName = "score_audit_logs",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["matchId", "sequenceNumber"])]
)
data class ScoreAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val participantId: Long,
    val sequenceNumber: Int,
    val roundNumber: Int,
    val timestampMillis: Long,
    val participantNameSnapshot: String,
    val previousScore: Int,
    val newScore: Int,
    val delta: Int,
    val actionType: String,
    val actionLabel: String,
    val note: String,
    val isSuspicious: Boolean,
    val suspiciousReason: String?,
    val previousHash: String,
    val entryHash: String
) {
    fun toDomain(): AuditLogEntry = AuditLogEntry(
        id = id,
        matchId = matchId,
        participantId = participantId,
        sequenceNumber = sequenceNumber,
        roundNumber = roundNumber,
        timestampMillis = timestampMillis,
        participantNameSnapshot = participantNameSnapshot,
        previousScore = previousScore,
        newScore = newScore,
        delta = delta,
        actionType = AuditActionType.entries.firstOrNull { it.name == actionType } ?: AuditActionType.MANUAL_EDIT,
        actionLabel = actionLabel,
        note = note,
        isSuspicious = isSuspicious,
        suspiciousReason = suspiciousReason,
        previousHash = previousHash,
        entryHash = entryHash
    )
}
