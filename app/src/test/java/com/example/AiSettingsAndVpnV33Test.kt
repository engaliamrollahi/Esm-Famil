package com.example

import com.example.ai.AiPromptBuilder
import com.example.ai.AiTtsController
import com.example.ai.GeminiAiRepository
import com.example.model.AiModelPreset
import com.example.model.AiResponseStyle
import com.example.model.AiSpeechTone
import com.example.model.AiThinkingPreset
import com.example.model.AiTtsGender
import com.example.model.AiTtsLanguage
import com.example.model.AppLanguage
import com.example.model.Category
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
        assertEquals(AiSpeechTone.FORMAL, defaults.aiSpeechTone)
        assertEquals(0.7f, defaults.aiCreativity, 0.001f)
        assertFalse(defaults.aiAutoReadAloud)

        assertEquals(AiModelPreset.HYDROGEN_4, AiModelPreset.fromId("unknown_model"))
        assertEquals(AiThinkingPreset.FAST, AiThinkingPreset.fromId("invalid_speed"))
        assertEquals(AiResponseStyle.BALANCED, AiResponseStyle.fromId(null))
        assertEquals(AiSpeechTone.FORMAL, AiSpeechTone.fromId("invalid_tone"))
        assertEquals(AiSpeechTone.LITTLE_GIRL, AiSpeechTone.fromId("little_girl"))
        assertEquals(AiSpeechTone.LATI, AiSpeechTone.fromId("lati"))
        assertEquals(AiSpeechTone.GEN_Z_80S, AiSpeechTone.fromId("gen_z_80s"))
        assertEquals(AiModelPreset.ARGON_4, AiModelPreset.fromId(AiModelPreset.ARGON_4.modelName))
    }

    @Test
    fun `ai speech tones cover all 7 personas and inject authentic vocabulary into prompts`() {
        assertEquals(7, AiSpeechTone.entries.size)
        assertTrue(AiSpeechTone.LITTLE_GIRL.promptInstruction.contains("اوجولات"))
        assertTrue(AiSpeechTone.LATI.promptInstruction.contains("ملوان"))
        assertTrue(AiSpeechTone.GEN_Z_80S.promptInstruction.contains("پیک‌می"))

        val genZSettings = GameSettings(aiSpeechTone = AiSpeechTone.GEN_Z_80S)
        val prompt = AiPromptBuilder.buildWordFinderPrompt(
            targetLetter = "م",
            scriptModeLabel = "PERSIAN",
            categoryFilter = Category.BOY_NAME,
            language = AppLanguage.PERSIAN,
            aiSettings = genZSettings,
        )
        assertTrue(prompt.contains("دهه هشتادی"))
        assertTrue(prompt.contains("رل"))
    }

    @Test
    fun `release history spans accurately across active build days`() {
        val uniqueDates = ReleaseHistoryCatalog.entries.map { it.releaseGregorianDate }.toSet()
        assertEquals(15, uniqueDates.size)
        assertEquals("2026-11-22", ReleaseHistoryCatalog.entries.first().releaseGregorianDate)
        assertEquals("2026-12-06", ReleaseHistoryCatalog.entries.last().releaseGregorianDate)
        val versions = ReleaseHistoryCatalog.entries.map { it.version }
        assertEquals((1..57).toList(), versions)
    }

    @Test
    fun `built in AI TTS supports Persian plus US GB IN English accents and Male Female voices`() {
        val defaults = GameSettings()
        assertEquals(AiTtsLanguage.AUTO, defaults.aiTtsLanguage)
        assertEquals(AiTtsGender.FEMALE, defaults.aiTtsGender)

        assertEquals(
            setOf("auto", "fa-IR", "en-US", "en-GB", "en-IN"),
            AiTtsLanguage.entries.map { it.id }.toSet(),
        )
        assertEquals(setOf(AiTtsGender.FEMALE, AiTtsGender.MALE), AiTtsGender.entries.toSet())

        // AUTO detects Persian text even if app UI is English, and English text cleanly
        assertEquals(
            "fa-IR",
            AiTtsController.resolveLanguageCode(AiTtsLanguage.AUTO, "سلام دنیا", AppLanguage.ENGLISH),
        )
        assertEquals(
            "en-US",
            AiTtsController.resolveLanguageCode(AiTtsLanguage.AUTO, "Hello world", AppLanguage.PERSIAN),
        )
        assertEquals(
            "en-GB",
            AiTtsController.resolveLanguageCode(AiTtsLanguage.ENGLISH_GB, "سلام", AppLanguage.PERSIAN),
        )
        assertEquals(
            "en-IN",
            AiTtsController.resolveLanguageCode(AiTtsLanguage.ENGLISH_IN, "سلام", AppLanguage.PERSIAN),
        )
        assertEquals(
            "fa-IR",
            AiTtsController.resolveLanguageCode(AiTtsLanguage.PERSIAN, "Hello", AppLanguage.ENGLISH),
        )

        // Male & Female prebuilt voices remain distinct per tone
        AiSpeechTone.entries.forEach { tone ->
            val femaleVoice = AiTtsController.resolveVoiceName(AiTtsGender.FEMALE, tone)
            val maleVoice = AiTtsController.resolveVoiceName(AiTtsGender.MALE, tone)
            assertNotEquals(femaleVoice, maleVoice)
            assertTrue(femaleVoice.isNotBlank())
            assertTrue(maleVoice.isNotBlank())
        }

        // Standard 44-byte RIFF/WAVE header is cleanly stripped while headerless L16 PCM stays untouched
        val fakeWav = ByteArray(48) { idx -> idx.toByte() }
        fakeWav[0] = 'R'.code.toByte()
        fakeWav[1] = 'I'.code.toByte()
        fakeWav[2] = 'F'.code.toByte()
        fakeWav[3] = 'F'.code.toByte()
        fakeWav[8] = 'W'.code.toByte()
        fakeWav[9] = 'A'.code.toByte()
        fakeWav[10] = 'V'.code.toByte()
        fakeWav[11] = 'E'.code.toByte()
        fakeWav[36] = 'd'.code.toByte()
        fakeWav[37] = 'a'.code.toByte()
        fakeWav[38] = 't'.code.toByte()
        fakeWav[39] = 'a'.code.toByte()
        val stripped = AiTtsController.stripWavHeaderIfPresent(fakeWav, "audio/wav")
        assertEquals(4, stripped.size)

        val rawPcm = ByteArray(48) { 7 }
        val untouched = AiTtsController.stripWavHeaderIfPresent(rawPcm, "audio/l16")
        assertEquals(48, untouched.size)

        // New defaults for speed & line-pause
        assertEquals(1.0f, defaults.aiTtsSpeed)
        assertTrue(defaults.aiTtsPauseBetweenLines)
        assertEquals(0.6f, AiTtsController.clampTtsSpeed(0.1f))
        assertEquals(1.75f, AiTtsController.clampTtsSpeed(3.0f))

        // Female formal voice uses authentic warm female voice Aoede instead of firm/masculine-leaning voices
        assertEquals("Aoede", AiTtsController.resolveVoiceName(AiTtsGender.FEMALE, AiSpeechTone.FORMAL))
        assertFalse(
            AiSpeechTone.entries.any { tone ->
                AiTtsController.resolveVoiceName(AiTtsGender.FEMALE, tone) == "Pulcherrima"
            },
        )

        // Multi-line responses preserve every single line (no 3-line cutoff) in both pause and continuous modes
        val sixLineText = (1..6).joinToString("\n") { idx -> "خط شماره $idx برای تست کامل متن هوش مصنوعی است." }
        val pausedChunks = AiTtsController.splitIntoSpeechChunks(sixLineText, pauseBetweenLines = true)
        assertEquals(6, pausedChunks.size)
        assertTrue(pausedChunks.dropLast(1).all { it.pauseAfterMs > 0L })
        assertEquals(0L, pausedChunks.last().pauseAfterMs)

        val continuousChunks = AiTtsController.splitIntoSpeechChunks(sixLineText, pauseBetweenLines = false)
        assertTrue(continuousChunks.all { it.pauseAfterMs == 0L })
        val joinedContinuous = continuousChunks.joinToString(" ") { it.text }
        (1..6).forEach { idx ->
            assertTrue(joinedContinuous.contains("خط شماره $idx"))
        }
    }
}
