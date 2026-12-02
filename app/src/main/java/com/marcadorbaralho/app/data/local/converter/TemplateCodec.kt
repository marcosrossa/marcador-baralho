package com.marcadorbaralho.app.data.local.converter

import com.marcadorbaralho.app.domain.model.QuickAction

/**
 * Serializador leve e puro em Kotlin para listas simples em colunas Room,
 * evitando dependências externas e funcionando diretamente em testes unitários JVM.
 */
object TemplateCodec {
    private const val ITEM_SEP = "\u001E"
    private const val FIELD_SEP = "\u001F"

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
