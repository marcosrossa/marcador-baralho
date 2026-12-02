package com.marcadorbaralho.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.marcadorbaralho.app.data.local.entity.MatchEntity
import com.marcadorbaralho.app.data.local.entity.ParticipantEntity
import kotlinx.coroutines.flow.Flow

data class MatchListRow(
    val id: Long,
    val gameTemplateId: Long,
    val gameNameSnapshot: String,
    val uiModeSnapshot: String,
    val status: String,
    val currentRound: Int,
    val initialScoreOverride: Int,
    val targetScoreOverride: Int?,
    val eliminationScoreOverride: Int?,
    val startedAtMillis: Long,
    val finishedAtMillis: Long?,
    val winnerName: String?,
    val participantCount: Int,
    val suspiciousCount: Int
)

data class WinnerCountRow(
    val winnerName: String,
    val wins: Int
)

data class GameCountRow(
    val gameNameSnapshot: String,
    val matchesCount: Int
)

@Dao
interface MatchDao {
    @Insert
    suspend fun insertMatch(match: MatchEntity): Long

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Insert
    suspend fun insertParticipants(participants: List<ParticipantEntity>): List<Long>

    @Update
    suspend fun updateParticipant(participant: ParticipantEntity)

    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun observeMatch(matchId: Long): Flow<MatchEntity?>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    suspend fun getMatchById(matchId: Long): MatchEntity?

    @Query("SELECT * FROM participants WHERE matchId = :matchId ORDER BY positionOrder ASC")
    fun observeParticipants(matchId: Long): Flow<List<ParticipantEntity>>

    @Query("SELECT * FROM participants WHERE matchId = :matchId ORDER BY positionOrder ASC")
    suspend fun getParticipants(matchId: Long): List<ParticipantEntity>

    @Query("SELECT * FROM participants WHERE id = :participantId")
    suspend fun getParticipantById(participantId: Long): ParticipantEntity?

    @Query(
        """
        SELECT 
            m.id,
            m.gameTemplateId,
            m.gameNameSnapshot,
            m.uiModeSnapshot,
            m.status,
            m.currentRound,
            m.initialScoreOverride,
            m.targetScoreOverride,
            m.eliminationScoreOverride,
            m.startedAtMillis,
            m.finishedAtMillis,
            m.winnerName,
            (SELECT COUNT(*) FROM participants p WHERE p.matchId = m.id) AS participantCount,
            (SELECT COUNT(*) FROM score_audit_logs l WHERE l.matchId = m.id AND l.isSuspicious = 1) AS suspiciousCount
        FROM matches m
        ORDER BY CASE WHEN m.status = 'IN_PROGRESS' THEN 0 ELSE 1 END, m.startedAtMillis DESC
        """
    )
    fun observeMatchList(): Flow<List<MatchListRow>>

    @Query("SELECT winnerName, COUNT(*) AS wins FROM matches WHERE status = 'FINISHED' AND winnerName IS NOT NULL AND winnerName != '' GROUP BY winnerName ORDER BY wins DESC LIMIT 10")
    fun observeTopWinners(): Flow<List<WinnerCountRow>>

    @Query("SELECT gameNameSnapshot, COUNT(*) AS matchesCount FROM matches GROUP BY gameNameSnapshot ORDER BY matchesCount DESC LIMIT 10")
    fun observeTopGames(): Flow<List<GameCountRow>>

    @Query("DELETE FROM matches WHERE id = :matchId")
    suspend fun deleteMatch(matchId: Long)
}
