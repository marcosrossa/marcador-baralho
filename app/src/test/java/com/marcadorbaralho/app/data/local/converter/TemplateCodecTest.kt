package com.marcadorbaralho.app.data.local.converter

import com.marcadorbaralho.app.domain.model.PresetSlot
import com.marcadorbaralho.app.domain.model.QuickAction
import org.junit.Assert.assertEquals
import org.junit.Test

class TemplateCodecTest {

    @Test
    fun `round-trip encoding and decoding preserves names and quick actions`() {
        val names = listOf("NÓS", "ELES")
        val decodedNames = TemplateCodec.decodeNames(TemplateCodec.encodeNames(names))
        assertEquals(names, decodedNames)

        val actions = listOf(
            QuickAction("Truco", 3, "Truco aceito"),
            QuickAction("Seis", 6, "Retruco")
        )
        val decodedActions = TemplateCodec.decodeQuickActions(TemplateCodec.encodeQuickActions(actions))
        assertEquals(actions, decodedActions)

        val slots = listOf(
            PresetSlot(name = "EU", profileId = 1L),
            PresetSlot(name = "Marcos", profileId = 2L),
            PresetSlot(name = "Convidado", profileId = null)
        )
        val decodedSlots = TemplateCodec.decodePresetSlots(TemplateCodec.encodePresetSlots(slots))
        assertEquals(slots, decodedSlots)
    }
}
