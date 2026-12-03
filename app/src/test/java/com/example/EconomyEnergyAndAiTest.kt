package com.example

import com.example.ai.AiTtsController
import com.example.model.AchievementDifficulty
import com.example.model.AchievementsCatalog
import com.example.model.EconomyAndEnergyEngine
import com.example.model.EnergyState
import com.example.model.HonorBadge
import com.example.model.MatchOutcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EconomyEnergyAndAiTest {

    @Test
    fun `match coin breakdown pays 100 win 50 draw 10 loss plus 1 per point and achievements`() {
        val winCoins = EconomyAndEnergyEngine.calculateMatchCoins(
            playerScore = 145,
            outcome = MatchOutcome.WIN,
            achievementCoins = 90,
        )
        assertEquals(100, winCoins.outcomeCoins)
        assertEquals(145, winCoins.scoreCoins)
        assertEquals(90, winCoins.achievementCoins)
        assertEquals(335, winCoins.totalCoins)

        val drawCoins = EconomyAndEnergyEngine.calculateMatchCoins(
            playerScore = 80,
            outcome = MatchOutcome.DRAW,
            achievementCoins = 0,
        )
        assertEquals(50, drawCoins.outcomeCoins)
        assertEquals(80, drawCoins.scoreCoins)
        assertEquals(130, drawCoins.totalCoins)

        val lossCoins = EconomyAndEnergyEngine.calculateMatchCoins(
            playerScore = 42,
            outcome = MatchOutcome.LOSS,
            achievementCoins = 25,
        )
        assertEquals(10, lossCoins.outcomeCoins)
        assertEquals(42, lossCoins.scoreCoins)
        assertEquals(25, lossCoins.achievementCoins)
        assertEquals(77, lossCoins.totalCoins)
    }

    @Test
    fun `daily coffee energy allows 10 matches resets on new date and refills via energy drink`() {
        val day1 = "2026-12-03"
        val day2 = "2026-12-04"
        var state = EconomyAndEnergyEngine.normalizeEnergyForDate(EnergyState(), day1)
        assertEquals(10, state.currentEnergy)
        assertFalse(state.isExhausted)

        repeat(10) { idx ->
            val (ok, next) = EconomyAndEnergyEngine.tryConsumeEnergy(state, day1)
            assertTrue("Consume #${idx + 1} should succeed", ok)
            state = next
        }
        assertEquals(0, state.currentEnergy)
        assertTrue(state.isExhausted)

        val (blocked, afterBlocked) = EconomyAndEnergyEngine.tryConsumeEnergy(state, day1)
        assertFalse(blocked)
        assertEquals(0, afterBlocked.currentEnergy)

        val refilled = EconomyAndEnergyEngine.refillFullEnergy(day1)
        assertEquals(10, refilled.currentEnergy)
        assertFalse(refilled.isExhausted)

        val rolledOver = EconomyAndEnergyEngine.normalizeEnergyForDate(state, day2)
        assertEquals(10, rolledOver.currentEnergy)
        assertEquals(day2, rolledOver.lastResetDateKey)
    }

    @Test
    fun `all 100 achievements and honor badges define difficulty and positive coin rewards`() {
        assertEquals(100, AchievementsCatalog.all.size)
        AchievementsCatalog.all.forEach { ach ->
            assertTrue("Achievement ${ach.id} coinReward must be > 0", ach.coinReward > 0)
            assertTrue(ach.difficulty in AchievementDifficulty.entries)
        }
        HonorBadge.entries.forEach { badge ->
            assertTrue("Badge ${badge.id} coinReward must be > 0", badge.coinReward > 0)
            assertTrue(badge.difficulty in AchievementDifficulty.entries)
        }
    }

    @Test
    fun `tts sanitizer strips markdown symbols while preserving Persian and English text`() {
        val raw = "## **نکته مهم** • کلمه `آبشار` — امتیاز ۱۰ ← عالی!"
        val sanitized = AiTtsController.sanitizeForSpeech(raw)
        assertFalse(sanitized.contains("*"))
        assertFalse(sanitized.contains("#"))
        assertFalse(sanitized.contains("`"))
        assertTrue(sanitized.contains("نکته مهم"))
        assertTrue(sanitized.contains("آبشار"))
    }
}
