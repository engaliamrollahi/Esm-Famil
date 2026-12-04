package com.example

import com.example.ai.AiPromptBuilder
import com.example.model.AgeBracket
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PersonaProfile
import com.example.model.PlayerGender
import com.example.ui.localization.tr
import com.example.ui.localization.trTone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianHumorAndPersonaTest {

    @Test
    fun `persian slang language uses persian calendar and colloquializes formal sentences safely`() {
        assertTrue(AppLanguage.PERSIAN_SLANG.isPersian)
        assertTrue(AppLanguage.PERSIAN_SLANG.isColloquial)
        assertTrue(AppLanguage.PERSIAN.isPersian)
        assertFalse(AppLanguage.PERSIAN.isColloquial)
        assertFalse(AppLanguage.ENGLISH.isPersian)

        val converted = tr(AppLanguage.PERSIAN_SLANG, "آیا مطمئن هستید که می‌خواهید خروج را تایید کنید؟", "Confirm exit?")
        assertTrue(converted.contains("مطمئنی دیگه می‌خوای"))
        assertTrue(converted.contains("حله"))

        // Explicit slang variant from trTone takes precedence over formal auto-conversion
        val explicit = trTone(AppLanguage.PERSIAN_SLANG, "رسمی", "خودمونیِ خنده‌دار", "Formal")
        assertEquals("خودمونیِ خنده‌دار", explicit)
    }

    @Test
    fun `unset age and gender keeps all dialogues completely unchanged`() {
        val unsetPersona = PersonaProfile(
            playerName = "بازیکن",
            gender = PlayerGender.UNSPECIFIED,
            ageYears = null,
        )
        assertFalse(unsetPersona.hasDemographics)
        assertEquals(AgeBracket.NONE, unsetPersona.ageBracket)
        assertNull(PersianHumorAndPersonaEngine.vocative(unsetPersona, AppLanguage.PERSIAN))
        assertNull(PersianHumorAndPersonaEngine.vocative(unsetPersona, AppLanguage.PERSIAN_SLANG))
        assertNull(PersianHumorAndPersonaEngine.vocative(unsetPersona, AppLanguage.ENGLISH))

        // Named player WITHOUT gender or age still must NOT alter demographic dialogues
        val namedWithoutDemographics = PersonaProfile(
            playerName = "علی",
            gender = PlayerGender.UNSPECIFIED,
            ageYears = null,
        )
        assertFalse(namedWithoutDemographics.hasDemographics)
        assertEquals(
            "انرژی کامل است",
            PersianHumorAndPersonaEngine.energyFullTitle(namedWithoutDemographics, AppLanguage.PERSIAN),
        )
        assertEquals(
            "فولِ فولی! انرژی تا خرخره پره ☕⚡",
            PersianHumorAndPersonaEngine.energyFullTitle(namedWithoutDemographics, AppLanguage.PERSIAN_SLANG),
        )
        assertEquals(
            "توقف و پایان دور",
            PersianHumorAndPersonaEngine.stopConfirmTitle(namedWithoutDemographics, AppLanguage.PERSIAN),
        )
        assertEquals(
            "تبریک! شما پادشاه این مسابقه شدید",
            PersianHumorAndPersonaEngine.matchOutcomeHeadline(namedWithoutDemographics, AppLanguage.PERSIAN, playerWon = true, isTie = false, opponentOrWinnerName = "ربات"),
        )
        assertEquals(
            "",
            AiPromptBuilder.dialogueAddressingNote(AppStats(playerName = "علی"), AppLanguage.PERSIAN_SLANG),
        )
    }

    @Test
    fun `age and gender dynamically tailor humorous dialogues across brackets`() {
        val kidBoy = PersonaProfile(playerName = "پارسا", gender = PlayerGender.MALE, ageYears = 9)
        val teenGirl = PersonaProfile(playerName = "نگار", gender = PlayerGender.FEMALE, ageYears = 16)
        val seniorMan = PersonaProfile(playerName = "بهرام", gender = PlayerGender.MALE, ageYears = 64)

        assertTrue(kidBoy.hasDemographics)
        assertEquals(AgeBracket.KID, kidBoy.ageBracket)
        assertEquals(AgeBracket.TEEN, teenGirl.ageBracket)
        assertEquals(AgeBracket.SENIOR, seniorMan.ageBracket)

        val kidWin = PersianHumorAndPersonaEngine.matchOutcomeHeadline(kidBoy, AppLanguage.PERSIAN_SLANG, playerWon = true, isTie = false, opponentOrWinnerName = "ربات")
        val teenWin = PersianHumorAndPersonaEngine.matchOutcomeHeadline(teenGirl, AppLanguage.PERSIAN_SLANG, playerWon = true, isTie = false, opponentOrWinnerName = "ربات")
        val seniorWin = PersianHumorAndPersonaEngine.matchOutcomeHeadline(seniorMan, AppLanguage.PERSIAN_SLANG, playerWon = true, isTie = false, opponentOrWinnerName = "ربات")

        assertTrue(kidWin.contains("پارسا"))
        assertTrue(teenWin.contains("نگار"))
        assertTrue(seniorWin.contains("بهرام"))
        assertNotEquals(kidWin, teenWin)
        assertNotEquals(teenWin, seniorWin)

        val stats = AppStats(
            playerName = "نگار",
            gender = PlayerGender.FEMALE,
            ageYears = 16,
        )
        val note = AiPromptBuilder.dialogueAddressingNote(stats, AppLanguage.PERSIAN_SLANG)
        assertTrue(note.contains("gender=Female"))
        assertTrue(note.contains("TEEN"))
        assertTrue(note.contains("آبجی خفن نگار"))
    }
}
