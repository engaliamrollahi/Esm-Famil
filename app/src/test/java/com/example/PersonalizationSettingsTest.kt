package com.example

import com.example.data.CustomFontManager
import com.example.model.AnimationLevel
import com.example.model.AppCardStyle
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.AppSpeedPreset
import com.example.model.BackgroundAtmosphere
import com.example.model.BotDifficulty
import com.example.model.FontScalePreset
import com.example.model.GameSettings
import com.example.model.GraphicsQuality
import com.example.model.LetterPickMode
import com.example.model.MusicGenre
import com.example.model.MusicTrack
import com.example.model.PERSIAN_ALPHABET
import com.example.model.SoundEffectPack
import com.example.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PersonalizationSettingsTest {

    @Test
    fun `customFontManager validates TTF OTF TTC headers and rejects invalid bytes`() {
        val validTtf = File.createTempFile("font_ttf", ".ttf")
        val validOtf = File.createTempFile("font_otf", ".otf")
        val validTtc = File.createTempFile("font_ttc", ".ttc")
        val invalidZip = File.createTempFile("not_a_font", ".zip")
        try {
            validTtf.writeBytes(byteArrayOf(0x00, 0x01, 0x00, 0x00, 0x00, 0x10))
            validOtf.writeBytes("OTTO\u0000\u000C".toByteArray(Charsets.US_ASCII))
            validTtc.writeBytes("ttcf\u0000\u0001".toByteArray(Charsets.US_ASCII))
            invalidZip.writeBytes("PK\u0003\u0004invalid".toByteArray(Charsets.US_ASCII))

            assertTrue(CustomFontManager.hasValidFontSignature(validTtf))
            assertTrue(CustomFontManager.hasValidFontSignature(validOtf))
            assertTrue(CustomFontManager.hasValidFontSignature(validTtc))
            assertFalse(CustomFontManager.hasValidFontSignature(invalidZip))
        } finally {
            validTtf.delete()
            validOtf.delete()
            validTtc.delete()
            invalidZip.delete()
        }
    }

    @Test
    fun `gameSettings personalization defaults and option sets match expected counts`() {
        val defaults = GameSettings()
        assertEquals(0, defaults.timerSeconds)
        assertEquals(1, defaults.roundsCount)
        assertEquals(BotDifficulty.MEDIUM, defaults.botDifficulty)
        assertEquals(7, defaults.aiBotSmartnessLevel)
        assertEquals(6, defaults.aiBotSpeedLevel)
        assertEquals(LetterPickMode.RANDOM_FROM_SELECTED, defaults.letterPickMode)
        assertEquals(PERSIAN_ALPHABET.size, defaults.selectedLetters.size)
        assertEquals(ThemeMode.SYSTEM, defaults.themeMode)
        assertEquals(AppLanguage.PERSIAN, defaults.language)
        assertEquals(AppFontPreset.VAZIRMATN, defaults.fontPreset)
        assertEquals(FontScalePreset.NORMAL, defaults.fontScalePreset)
        assertEquals(AppColorPalette.LAPIS_SAPPHIRE, defaults.colorPalette)
        assertEquals(AppCornerStyle.PILL_SOFT, defaults.cornerStyle)
        assertEquals(AppCardStyle.THEME_MATCHED, defaults.cardStyle)
        assertEquals(BackgroundAtmosphere.MOONLIGHT, defaults.backgroundAtmosphere)
        assertEquals(AppSpeedPreset.TURBO, defaults.appSpeedPreset)
        assertEquals(AnimationLevel.FULL, defaults.animationLevel)
        assertEquals(GraphicsQuality.HIGH, defaults.graphicsQuality)
        assertTrue(defaults.enable3dSurfaces)
        assertFalse(defaults.batterySaverEnabled)
        assertEquals(0.35f, defaults.musicVolume, 0.001f)
        assertEquals(0.85f, defaults.sfxVolume, 0.001f)
        assertTrue(defaults.hapticsEnabled)
        assertTrue(defaults.keepScreenOn)
        assertFalse(defaults.reduceAnimations)
        assertTrue(defaults.confirmBeforeStop)

        assertEquals(8, AppFontPreset.entries.size)
        assertEquals(11, AppColorPalette.entries.size)
        assertEquals(4, FontScalePreset.entries.size)
        assertEquals(3, AppCornerStyle.entries.size)
        assertEquals(0xFF0E7490L, defaults.customPrimaryColorHex)
        assertEquals(0xFFD4AF37L, defaults.customSecondaryColorHex)
    }

    @Test
    fun `music tracks, sound packs, and volume defaults stay valid`() {
        assertEquals(20, MusicTrack.entries.size)
        assertEquals(5, MusicGenre.entries.size)
        assertEquals(8, SoundEffectPack.entries.size)
        assertEquals("calm_evening", MusicTrack.CALM_EVENING.id)
        assertEquals("happy_festival", MusicTrack.HAPPY_FESTIVAL.id)
        assertEquals("classic", SoundEffectPack.CLASSIC_CHIME.id)
        assertEquals("crystal", SoundEffectPack.CRYSTAL_HARP.id)

        val defaults = GameSettings()
        assertTrue(defaults.musicEnabled)
        assertTrue(defaults.soundEnabled)
        assertEquals(MusicTrack.CALM_EVENING, defaults.musicTrack)
        assertEquals(SoundEffectPack.CLASSIC_CHIME, defaults.soundEffectPack)
        assertTrue(defaults.musicVolume in 0f..1f)
        assertTrue(defaults.sfxVolume in 0f..1f)
    }
}
