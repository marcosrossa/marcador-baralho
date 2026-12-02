package com.marcadorbaralho.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.marcadorbaralho.app.data.local.entity.ScoreAuditLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO somente-inclusão (append-only) para logs antifraude:
 * não expõe UPDATE ou DELETE de registros individuais.
 */
@Dao
interface AuditLogDao {
    @Insert
    suspend fun insertLog(log: ScoreAuditLogEntity): Long

    @Query("SELECT * FROM score_audit_logs WHERE matchId = :matchId ORDER BY sequenceNumber DESC")
    fun observeLogsForMatch(matchId: Long): Flow<List<ScoreAuditLogEntity>>

    @Query("SELECT * FROM score_audit_logs WHERE matchId = :matchId ORDER BY sequenceNumber ASC")
    suspend fun getLogsOrderedAsc(matchId: Long): List<ScoreAuditLogEntity>

    @Query("SELECT * FROM score_audit_logs WHERE matchId = :matchId ORDER BY sequenceNumber DESC LIMIT 1")
    suspend fun getLatestLog(matchId: Long): ScoreAuditLogEntity?

    @Query("SELECT COUNT(*) FROM score_audit_logs")
    fun observeTotalAuditCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM score_audit_logs WHERE isSuspicious = 1")
    fun observeSuspiciousAuditCount(): Flow<Int>
}
