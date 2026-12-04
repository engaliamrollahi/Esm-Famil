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
            val (ok, next) = EconomyAndEnergyEngine.tryConsumeEnergy(state, day1, nowMs = 1_000_000L + idx * 100L)
            assertTrue("Consume #${idx + 1} should succeed", ok)
            state = next
        }
        assertEquals(0, state.currentEnergy)
        assertTrue(state.isExhausted)

        val (blocked, afterBlocked) = EconomyAndEnergyEngine.tryConsumeEnergy(state, day1, nowMs = 1_005_000L)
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
    fun `progressive recovery timer scales 1 3 5 up to 19 minutes and auto-recovers`() {
        assertEquals(0, EconomyAndEnergyEngine.recoveryDurationMinutesForEnergy(10))
        assertEquals(1, EconomyAndEnergyEngine.recoveryDurationMinutesForEnergy(9))
        assertEquals(3, EconomyAndEnergyEngine.recoveryDurationMinutesForEnergy(8))
        assertEquals(5, EconomyAndEnergyEngine.recoveryDurationMinutesForEnergy(7))
        assertEquals(19, EconomyAndEnergyEngine.recoveryDurationMinutesForEnergy(0))

        val day = "2026-12-04"
        val t0 = 10_000_000L
        // Consume 1 -> energy 9, timer should be +1 minute
        val (ok1, s9) = EconomyAndEnergyEngine.tryConsumeEnergy(EnergyState(lastResetDateKey = day), day, t0)
        assertTrue(ok1)
        assertEquals(9, s9.currentEnergy)
        assertEquals(t0 + 60_000L, s9.nextRecoveryAtMs)

        // Consume 2nd -> energy 8, timer should be +3 minutes
        val t1 = t0 + 10_000L
        val (ok2, s8) = EconomyAndEnergyEngine.tryConsumeEnergy(s9, day, t1)
        assertTrue(ok2)
        assertEquals(8, s8.currentEnergy)
        assertEquals(t1 + 180_000L, s8.nextRecoveryAtMs)

        // Advance +3 minutes -> auto recovers to 9 and schedules +1 minute for 10
        val tAfter3m = t1 + 180_000L
        val recovered9 = EconomyAndEnergyEngine.processRecoveryTicks(s8, tAfter3m)
        assertEquals(9, recovered9.currentEnergy)
        assertEquals(tAfter3m + 60_000L, recovered9.nextRecoveryAtMs)

        // Advance +1 more minute -> reaches 10 and clears timer
        val recovered10 = EconomyAndEnergyEngine.processRecoveryTicks(recovered9, tAfter3m + 60_000L)
        assertEquals(10, recovered10.currentEnergy)
        assertEquals(0L, recovered10.nextRecoveryAtMs)
    }

    @Test
    fun `coffee adds 1 energy and energy drink sets 15 with orange bar until reaching 10`() {
        val day = "2026-12-04"
        val t0 = 50_000_000L

        val lowState = EnergyState(currentEnergy = 8, lastResetDateKey = day, nextRecoveryAtMs = t0 + 180_000L)
        val afterCoffee = EconomyAndEnergyEngine.addCoffeeEnergy(lowState, day, t0)
        assertEquals(9, afterCoffee.currentEnergy)
        assertFalse(afterCoffee.isOrangeBoosted)

        val boosted = EconomyAndEnergyEngine.activateEnergyDrink(day)
        assertEquals(15, boosted.currentEnergy)
        assertTrue(boosted.isOrangeBoosted)

        // Consuming 15 -> 14 -> 13 -> 12 -> 11 keeps orange boost active
        var cursor = boosted
        repeat(4) { idx ->
            val (ok, next) = EconomyAndEnergyEngine.tryConsumeEnergy(cursor, day, t0 + idx * 1_000L)
            assertTrue(ok)
            assertTrue("Should stay orange at ${next.currentEnergy} (>10)", next.isOrangeBoosted)
            cursor = next
        }
        assertEquals(11, cursor.currentEnergy)

        // Dropping to 10 turns the bar back to green (isOrangeBoosted == false)
        val (okLastBoost, atTen) = EconomyAndEnergyEngine.tryConsumeEnergy(cursor, day, t0 + 5_000L)
        assertTrue(okLastBoost)
        assertEquals(10, atTen.currentEnergy)
        assertFalse("Bar must return to green upon reaching 10", atTen.isOrangeBoosted)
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
