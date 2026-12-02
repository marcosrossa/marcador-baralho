package com.marcadorbaralho.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "matches",
    foreignKeys = [
        ForeignKey(
            entity = GameTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["gameTemplateId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["gameTemplateId"]), Index(value = ["status"])]
)
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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
    val winnerProfileId: Long? = null,
    val secondaryWinnerProfileId: Long? = null
)
