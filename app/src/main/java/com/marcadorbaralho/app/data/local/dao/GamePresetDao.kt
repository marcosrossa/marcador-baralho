package com.marcadorbaralho.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.marcadorbaralho.app.data.local.entity.GamePresetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GamePresetDao {
    @Query("SELECT * FROM game_presets WHERE gameTemplateId = :templateId ORDER BY createdAtMillis DESC")
    fun observeForTemplate(templateId: Long): Flow<List<GamePresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(preset: GamePresetEntity): Long

    @Query("DELETE FROM game_presets WHERE id = :presetId")
    suspend fun deleteById(presetId: Long)
}
