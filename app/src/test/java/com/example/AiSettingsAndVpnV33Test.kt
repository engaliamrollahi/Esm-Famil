package com.example

import com.example.ai.GeminiAiRepository
import com.example.model.AiModelPreset
import com.example.model.AiResponseStyle
import com.example.model.AiThinkingPreset
import com.example.model.GameSettings
import com.example.model.ReleaseHistoryCatalog
import com.google.firebase.ai.type.ThinkingLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiSettingsAndVpnV33Test {

    @Test
    fun `resolveThinkingLevel never assigns MINIMAL to unsupported Gemini 3_8 or 4 models`() {
        val modelsWithoutMinimal = listOf(
            AiModelPreset.HYDROGEN_4,
            AiModelPreset.FLASH_38,
            AiModelPreset.ARGON_4,
        )
        modelsWithoutMinimal.forEach { model ->
            AiThinkingPreset.entries.forEach { preset ->
                val resolved = GeminiAiRepository.resolveThinkingLevel(model, preset)
                assertNotEquals(
                    "Model ${model.modelName} must never receive ThinkingLevel.MINIMAL",
                    ThinkingLevel.MINIMAL,
                    resolved,
                )
            }
        }
        assertEquals(
            ThinkingLevel.MINIMAL,
            GeminiAiRepository.resolveThinkingLevel(AiModelPreset.FLASH_LITE_35, AiThinkingPreset.FAST),
        )
        assertEquals(
            ThinkingLevel.LOW,
            GeminiAiRepository.resolveThinkingLevel(AiModelPreset.FLASH_LITE_35, AiThinkingPreset.BALANCED),
        )
        assertEquals(
            ThinkingLevel.MEDIUM,
            GeminiAiRepository.resolveThinkingLevel(AiModelPreset.FLASH_LITE_35, AiThinkingPreset.DEEP),
        )
    }

    @Test
    fun `game settings AI defaults and preset lookups are safe`() {
        val defaults = GameSettings()
        assertTrue(defaults.aiEnabled)
        assertEquals(AiModelPreset.HYDROGEN_4, defaults.aiModelPreset)
        assertEquals(AiThinkingPreset.FAST, defaults.aiThinkingPreset)
        assertEquals(AiResponseStyle.BALANCED, defaults.aiResponseStyle)
        assertEquals(0.7f, defaults.aiCreativity, 0.001f)
        assertFalse(defaults.aiAutoReadAloud)

        assertEquals(AiModelPreset.HYDROGEN_4, AiModelPreset.fromId("unknown_model"))
        assertEquals(AiThinkingPreset.FAST, AiThinkingPreset.fromId("invalid_speed"))
        assertEquals(AiResponseStyle.BALANCED, AiResponseStyle.fromId(null))
        assertEquals(AiModelPreset.ARGON_4, AiModelPreset.fromId(AiModelPreset.ARGON_4.modelName))
    }

    @Test
    fun `release history spans strictly across the 3 build days`() {
        val uniqueDates = ReleaseHistoryCatalog.entries.map { it.releaseGregorianDate }.toSet()
        assertEquals(setOf("2026-12-01", "2026-12-02", "2026-12-03"), uniqueDates)
        val versions = ReleaseHistoryCatalog.entries.map { it.version }
        assertEquals((1..33).toList(), versions)
    }
}
