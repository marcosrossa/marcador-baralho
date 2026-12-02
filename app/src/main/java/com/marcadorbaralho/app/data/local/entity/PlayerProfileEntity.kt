package com.marcadorbaralho.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.marcadorbaralho.app.domain.model.PlayerProfile

@Entity(
    tableName = "player_profiles",
    indices = [Index(value = ["name"], unique = true)]
)
data class PlayerProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val isSelf: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): PlayerProfile = PlayerProfile(
        id = id,
        name = name,
        isSelf = isSelf,
        createdAtMillis = createdAtMillis
    )
}
