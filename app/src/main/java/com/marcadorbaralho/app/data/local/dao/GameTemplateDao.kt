package com.marcadorbaralho.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.marcadorbaralho.app.data.local.entity.GameTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameTemplateDao {
    @Query("SELECT * FROM game_templates ORDER BY isCustom ASC, name ASC")
    fun observeAll(): Flow<List<GameTemplateEntity>>

    @Query("SELECT * FROM game_templates WHERE id = :id")
    suspend fun getById(id: Long): GameTemplateEntity?

    @Query("SELECT COUNT(*) FROM game_templates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(templates: List<GameTemplateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(template: GameTemplateEntity): Long

    @Query(
        """
        UPDATE game_templates 
        SET initialScore = :initialScore,
            targetScore = :targetScore,
            eliminationScore = :eliminationScore,
            defaultPlayers = :defaultPlayers
        WHERE id = :templateId
        """
    )
    suspend fun updateDefaults(
        templateId: Long,
        initialScore: Int,
        targetScore: Int?,
        eliminationScore: Int?,
        defaultPlayers: Int
    )
}
