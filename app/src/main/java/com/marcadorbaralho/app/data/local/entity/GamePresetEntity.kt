package com.marcadorbaralho.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.marcadorbaralho.app.data.local.converter.TemplateCodec
import com.marcadorbaralho.app.domain.model.GamePreset

@Entity(
    tableName = "game_presets",
    foreignKeys = [
        ForeignKey(
            entity = GameTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameTemplateId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["gameTemplateId"])]
)
data class GamePresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val gameTemplateId: Long,
    val name: String,
    val isDuos: Boolean,
    val initialScore: Int,
    val targetScore: Int?,
    val eliminationScore: Int?,
    val slotsEncoded: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): GamePreset = GamePreset(
        id = id,
        gameTemplateId = gameTemplateId,
        name = name,
        isDuos = isDuos,
        initialScore = initialScore,
        targetScore = targetScore,
        eliminationScore = eliminationScore,
        slots = TemplateCodec.decodePresetSlots(slotsEncoded),
        createdAtMillis = createdAtMillis
    )
}
