package com.example

import com.example.data.DailyChallengeEngine
import com.example.data.RoundEvaluator
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.DailyChallengeSubmission
import com.example.model.DailyLeaderboardEntry
import com.example.model.PERSIAN_ALPHABET
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyChallengeEngineTest {

    @Test
    fun `dailyChallengeEngine assigns deterministic 5 categories and non-repeating consecutive letters`() {
        val day1 = DailyChallengeEngine.generateForDate("2026-12-01")
        val day1Repeat = DailyChallengeEngine.generateForDate("2026-12-01")
        val day2 = DailyChallengeEngine.generateForDate("2026-12-02")

        assertEquals(day1, day1Repeat)
        assertEquals(5, day1.categories.size)
        assertEquals(5, day1.categories.toSet().size)
        assertTrue(day1.targetLetter in PERSIAN_ALPHABET)
        assertNotEquals(day1.targetLetter, day2.targetLetter)
        assertEquals(90, day1.timerSeconds)

        // Verify consecutive days across a full month never repeat the same letter twice in a row
        var prevLetter = day1.targetLetter
        for (day in 2..31) {
            val key = "2026-12-${day.toString().padStart(2, '0')}"
            val spec = DailyChallengeEngine.generateForDate(key)
            assertNotEquals("Consecutive duplicate letter on $key", prevLetter, spec.targetLetter)
            assertEquals(5, spec.categories.toSet().size)
            prevLetter = spec.targetLetter
        }
    }

    @Test
    fun `dailyChallengeEngine merges local pending entry and calculates global rank`() {
        val remote = listOf(
            DailyLeaderboardEntry(
                userId = "u1",
                displayName = "Ali",
                dateKey = "2026-12-01",
                targetLetter = "س",
                score = 50,
                validCount = 5,
                elapsedSeconds = 25,
            ),
            DailyLeaderboardEntry(
                userId = "u2",
                displayName = "Sara",
                dateKey = "2026-12-01",
                targetLetter = "س",
                score = 35,
                validCount = 4,
                elapsedSeconds = 40,
            ),
        )
        val localSub = DailyChallengeSubmission(
            dateKey = "2026-12-01",
            targetLetter = "س",
            categoryIds = Category.entries.take(5).map { it.id },
            score = 45,
            validCount = 5,
            elapsedSeconds = 30,
            completedAtMs = 1000L,
            syncedToCloud = false,
        )

        val (ranked, myRank) = DailyChallengeEngine.mergeAndRankLeaderboard(
            remoteOrCachedEntries = remote,
            localSubmission = localSub,
            localUserId = "me_uid",
            localStats = AppStats(playerName = "Reza"),
        )

        assertEquals(3, ranked.size)
        assertEquals(2, myRank)
        assertEquals("u1", ranked[0].userId)
        assertEquals(1, ranked[0].rank)
        assertEquals("me_uid", ranked[1].userId)
        assertEquals(2, ranked[1].rank)
        assertTrue(ranked[1].isLocalPending)
    }

    @Test
    fun `dailyChallengeEngine tie-breaks equal scores by fastest elapsedSeconds`() {
        val remote = listOf(
            DailyLeaderboardEntry(
                userId = "slower",
                displayName = "Slow",
                dateKey = "2026-12-01",
                targetLetter = "م",
                score = 50,
                validCount = 5,
                elapsedSeconds = 45,
            ),
            DailyLeaderboardEntry(
                userId = "faster",
                displayName = "Fast",
                dateKey = "2026-12-01",
                targetLetter = "م",
                score = 50,
                validCount = 5,
                elapsedSeconds = 18,
            ),
        )

        val (ranked, myRank) = DailyChallengeEngine.mergeAndRankLeaderboard(
            remoteOrCachedEntries = remote,
            localSubmission = null,
            localUserId = "faster",
            localStats = AppStats(playerName = "Fast"),
        )

        assertEquals(2, ranked.size)
        assertEquals("faster", ranked[0].userId)
        assertEquals(1, ranked[0].rank)
        assertEquals("slower", ranked[1].userId)
        assertEquals(2, ranked[1].rank)
        assertEquals(1, myRank)
        assertFalse(ranked[0].isLocalPending)
    }

    @Test
    fun `roundEvaluator evaluates only the 5 daily categories when scoped`() {
        val spec = DailyChallengeEngine.generateForDate("2026-12-01")
        val answers = spec.categories.associateWith { "" }
        val evals = RoundEvaluator.evaluateTwoPlayers(
            targetLetter = spec.targetLetter,
            localAnswers = answers,
            opponentAnswers = emptyMap(),
            categories = spec.categories,
        )

        assertEquals(5, evals.size)
        assertEquals(spec.categories, evals.map { it.category })
    }
}
