package com.marcadorbaralho.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.marcadorbaralho.app.data.local.converter.TemplateCodec
import com.marcadorbaralho.app.domain.model.GameTemplate
import com.marcadorbaralho.app.domain.model.UiMode
import com.marcadorbaralho.app.domain.model.WinCondition

@Entity(
    tableName = "game_templates",
    indices = [Index(value = ["slug"], unique = true)]
)
data class GameTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val slug: String,
    val name: String,
    val category: String,
    val uiMode: String,
    val winCondition: String,
    val minPlayers: Int,
    val maxPlayers: Int,
    val defaultPlayers: Int,
    val defaultNamesEncoded: String,
    val initialScore: Int,
    val targetScore: Int?,
    val eliminationScore: Int?,
    val stepAmount: Int,
    val allowNegative: Boolean,
    val trackQuedas: Boolean,
    val quickActionsEncoded: String,
    val rulesSummary: String,
    val isCustom: Boolean
) {
    fun toDomain(): GameTemplate = GameTemplate(
        id = id,
        slug = slug,
        name = name,
        category = category,
        uiMode = UiMode.entries.firstOrNull { it.name == uiMode } ?: UiMode.ROUND_TABLE,
        winCondition = WinCondition.entries.firstOrNull { it.name == winCondition } ?: WinCondition.HIGHEST_REACHES_TARGET,
        minPlayers = minPlayers,
        maxPlayers = maxPlayers,
        defaultPlayers = defaultPlayers,
        defaultNames = TemplateCodec.decodeNames(defaultNamesEncoded),
        initialScore = initialScore,
        targetScore = targetScore,
        eliminationScore = eliminationScore,
        stepAmount = stepAmount,
        allowNegative = allowNegative,
        trackQuedas = trackQuedas,
        quickActions = TemplateCodec.decodeQuickActions(quickActionsEncoded),
        rulesSummary = rulesSummary,
        isCustom = isCustom
    )

    companion object {
        fun fromDomain(template: GameTemplate): GameTemplateEntity = GameTemplateEntity(
            id = template.id,
            slug = template.slug,
            name = template.name,
            category = template.category,
            uiMode = template.uiMode.name,
            winCondition = template.winCondition.name,
            minPlayers = template.minPlayers,
            maxPlayers = template.maxPlayers,
            defaultPlayers = template.defaultPlayers,
            defaultNamesEncoded = TemplateCodec.encodeNames(template.defaultNames),
            initialScore = template.initialScore,
            targetScore = template.targetScore,
            eliminationScore = template.eliminationScore,
            stepAmount = template.stepAmount,
            allowNegative = template.allowNegative,
            trackQuedas = template.trackQuedas,
            quickActionsEncoded = TemplateCodec.encodeQuickActions(template.quickActions),
            rulesSummary = template.rulesSummary,
            isCustom = template.isCustom
        )
    }
}
