package com.marcadorbaralho.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.marcadorbaralho.app.data.local.entity.PlayerProfileEntity
import kotlinx.coroutines.flow.Flow

data class ProfileMatchStatRow(
    val profileId: Long,
    val matchesPlayed: Int,
    val totalRoundsWon: Int
)

data class ProfileGameWinRow(
    val winnerProfileId: Long,
    val gameNameSnapshot: String,
    val wins: Int
)

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profiles ORDER BY isSelf DESC, name ASC")
    fun observeAll(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT * FROM player_profiles WHERE isSelf = 1 LIMIT 1")
    suspend fun getSelfProfile(): PlayerProfileEntity?

    @Query("SELECT * FROM player_profiles WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByNameIgnoreCase(name: String): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(profile: PlayerProfileEntity): Long

    @Query("DELETE FROM player_profiles WHERE id = :profileId AND isSelf = 0")
    suspend fun deleteNonSelf(profileId: Long)

    @Query(
        """
        SELECT 
            profileId,
            COUNT(DISTINCT matchId) AS matchesPlayed,
            COALESCE(SUM(roundsWon), 0) AS totalRoundsWon
        FROM (
            SELECT playerProfileId AS profileId, matchId, roundsWon
            FROM participants
            WHERE playerProfileId IS NOT NULL
            UNION ALL
            SELECT secondaryProfileId AS profileId, matchId, roundsWon
            FROM participants
            WHERE secondaryProfileId IS NOT NULL AND secondaryProfileId != COALESCE(playerProfileId, -1)
        )
        GROUP BY profileId
        """
    )
    fun observeProfileParticipationStats(): Flow<List<ProfileMatchStatRow>>

    @Query(
        """
        SELECT 
            winnerProfileId,
            gameNameSnapshot,
            COUNT(*) AS wins
        FROM (
            SELECT winnerProfileId, gameNameSnapshot, id AS matchId
            FROM matches
            WHERE status = 'FINISHED' AND winnerProfileId IS NOT NULL
            UNION ALL
            SELECT secondaryWinnerProfileId AS winnerProfileId, gameNameSnapshot, id AS matchId
            FROM matches
            WHERE status = 'FINISHED' AND secondaryWinnerProfileId IS NOT NULL AND secondaryWinnerProfileId != COALESCE(winnerProfileId, -1)
        )
        GROUP BY winnerProfileId, gameNameSnapshot
        ORDER BY wins DESC
        """
    )
    fun observeProfileWinsByGame(): Flow<List<ProfileGameWinRow>>
}
