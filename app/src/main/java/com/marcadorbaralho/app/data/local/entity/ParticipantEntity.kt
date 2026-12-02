package com.marcadorbaralho.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.marcadorbaralho.app.domain.model.Participant

@Entity(
    tableName = "participants",
    foreignKeys = [
        ForeignKey(
            entity = MatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["matchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["matchId"])]
)
data class ParticipantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchId: Long,
    val playerProfileId: Long? = null,
    val secondaryProfileId: Long? = null,
    val partnerName: String? = null,
    val positionOrder: Int,
    val name: String,
    val currentScore: Int,
    val quedasWon: Int,
    val roundsWon: Int = 0,
    val isEliminated: Boolean,
    val reentriesCount: Int
) {
    fun toDomain(): Participant = Participant(
        id = id,
        matchId = matchId,
        playerProfileId = playerProfileId,
        secondaryProfileId = secondaryProfileId,
        partnerName = partnerName,
        positionOrder = positionOrder,
        name = name,
        currentScore = currentScore,
        quedasWon = quedasWon,
        roundsWon = roundsWon,
        isEliminated = isEliminated,
        reentriesCount = reentriesCount
    )
}
