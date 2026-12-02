package com.marcadorbaralho.app.data.local.converter

import com.marcadorbaralho.app.domain.model.PresetSlot
import com.marcadorbaralho.app.domain.model.QuickAction

/**
 * Serializador leve e puro em Kotlin para listas simples em colunas Room,
 * evitando dependências externas e funcionando diretamente em testes unitários JVM.
 */
object TemplateCodec {
    private const val ITEM_SEP = "\u001E"
    private const val FIELD_SEP = "\u001F"

    fun encodePresetSlots(slots: List<PresetSlot>): String =
        slots.joinToString(ITEM_SEP) { slot ->
            listOf(
                sanitize(slot.name),
                slot.profileId?.toString().orEmpty(),
                sanitize(slot.primaryMemberName),
                sanitize(slot.partnerName),
                slot.secondaryProfileId?.toString().orEmpty()
            ).joinToString(FIELD_SEP)
        }

    fun decodePresetSlots(raw: String): List<PresetSlot> {
        if (raw.isBlank()) return emptyList()
        return raw.split(ITEM_SEP).mapNotNull { item ->
            val parts = item.split(FIELD_SEP)
            val name = parts.getOrNull(0)?.trim().orEmpty()
            if (name.isEmpty()) return@mapNotNull null
            PresetSlot(
                name = name,
                profileId = parts.getOrNull(1)?.toLongOrNull(),
                primaryMemberName = parts.getOrNull(2)?.trim().orEmpty(),
                partnerName = parts.getOrNull(3)?.trim().orEmpty(),
                secondaryProfileId = parts.getOrNull(4)?.toLongOrNull()
            )
        }
    }

    fun encodeNames(names: List<String>): String =
        names.joinToString(ITEM_SEP) { sanitize(it) }

    fun decodeNames(raw: String): List<String> =
        if (raw.isBlank()) emptyList()
        else raw.split(ITEM_SEP).map { it.trim() }.filter { it.isNotEmpty() }

    fun encodeQuickActions(actions: List<QuickAction>): String =
        actions.joinToString(ITEM_SEP) { action ->
            listOf(
                sanitize(action.label),
                action.delta.toString(),
                sanitize(action.description)
            ).joinToString(FIELD_SEP)
        }

    fun decodeQuickActions(raw: String): List<QuickAction> {
        if (raw.isBlank()) return emptyList()
        return raw.split(ITEM_SEP).mapNotNull { item ->
            val parts = item.split(FIELD_SEP)
            val label = parts.getOrNull(0)?.trim().orEmpty()
            val delta = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            val description = parts.getOrNull(2)?.trim().orEmpty()
            if (label.isEmpty()) null else QuickAction(label = label, delta = delta, description = description)
        }
    }

    private fun sanitize(value: String): String =
        value.replace(ITEM_SEP, " ").replace(FIELD_SEP, " ").trim()
}
