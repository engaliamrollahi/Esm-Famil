package com.example

import com.example.data.RoundEvaluator
import com.example.data.WordBank
import com.example.model.AchievementTrackerState
import com.example.model.AchievementsCatalog
import com.example.model.AppStats
import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.GameSettings
import com.example.model.HonorBadge
import com.example.model.LevelProgression
import com.example.model.MusicTrack
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PersianTextHelper
import com.example.model.SoundEffectPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordBankAndScoringTest {

    @Test
    fun `word bank covers every letter and category`() {
        for (letter in PERSIAN_ALPHABET) {
            for (category in Category.entries) {
                val entries = WordBank.getEntries(letter, category)
                assertTrue("Missing entries for $letter / $category", entries.isNotEmpty())
            }
        }
    }

    @Test
    fun `round evaluator scores shared and unique answers properly`() {
        val (sharedLocal, sharedOpp) = RoundEvaluator.computeScores(
            localValid = true,
            opponentValid = true,
            isShared = true,
        )
        assertEquals(5, sharedLocal)
        assertEquals(5, sharedOpp)

        val (uniqueLocal, uniqueOpp) = RoundEvaluator.computeScores(
            localValid = true,
            opponentValid = true,
            isShared = false,
        )
        assertEquals(10, uniqueLocal)
        assertEquals(10, uniqueOpp)

        val evals = RoundEvaluator.evaluateTwoPlayers(
            targetLetter = "س",
            localAnswers = mapOf(Category.GIRL_NAME to "سارا", Category.FRUIT to "سیب"),
            opponentAnswers = mapOf(Category.GIRL_NAME to "سارا", Category.FRUIT to "انار"),
        )
        val girlEval = evals.first { it.category == Category.GIRL_NAME }
        assertTrue(girlEval.isSharedAnswer)
        assertEquals(5, girlEval.playerScore)
        assertEquals(5, girlEval.botScore)

        val fruitEval = evals.first { it.category == Category.FRUIT }
        assertTrue(fruitEval.isPlayerValid)
        assertEquals(10, fruitEval.playerScore)
        assertEquals(0, fruitEval.botScore)
    }

    @Test
    fun `progression levels and badges unlock on wins`() {
        val stats = AppStats(totalGamesPlayed = 6, totalWins = 5, totalCareerScore = 1100, bestWinStreak = 3, hardWins = 1)
        assertEquals(3, LevelProgression.fromWins(stats.totalWins).level)
        assertTrue(HonorBadge.FIRST_VICTORY.isUnlocked(stats))
        assertTrue(HonorBadge.FIVE_WINS_WARRIOR.isUnlocked(stats))
        assertTrue(HonorBadge.CAREER_SCORER.isUnlocked(stats))
        assertFalse(HonorBadge.TEN_WINS_MASTER.isUnlocked(stats))
        assertTrue(PersianTextHelper.startsWithTargetLetter("آرش", "ا"))
    }

    @Test
    fun `evaluateAgainstBot returns all 20 categories`() {
        val evals = RoundEvaluator.evaluateAgainstBot(
            targetLetter = "ا",
            playerAnswers = mapOf(Category.BOY_NAME to "آرش"),
            difficulty = BotDifficulty.MEDIUM,
        )
        assertEquals(Category.entries.size, evals.size)
    }

    @Test
    fun `achievements catalog contains 100 unique achievements and tracks milestones accurately`() {
        val all = AchievementsCatalog.all
        assertEquals(100, all.size)
        assertEquals(100, all.map { it.id }.toSet().size)
        assertEquals(100, all.map { it.titleFa }.toSet().size)
        assertEquals(100, all.map { it.titleEn }.toSet().size)

        val letterA = all.firstOrNull { it.id == "letter_0" }
        assertNotNull(letterA)
        assertEquals(10, letterA?.target)

        val trackerBefore = AchievementTrackerState(
            letterWins = mapOf("ا" to 9),
            allCategoriesRounds = 0,
        )
        val progressBefore = AchievementsCatalog.evaluateProgress(AppStats(totalWins = 1), trackerBefore)
        assertTrue(progressBefore.first { it.definition.id == "first_win" }.isUnlocked)
        assertFalse(progressBefore.first { it.definition.id == "letter_0" }.isUnlocked)
        assertFalse(progressBefore.first { it.definition.id == "all_categories_round" }.isUnlocked)

        val trackerAfter = AchievementTrackerState(
            letterWins = mapOf("ا" to 10),
            allCategoriesRounds = 1,
        )
        val progressAfter = AchievementsCatalog.evaluateProgress(AppStats(totalWins = 10), trackerAfter)
        assertTrue(progressAfter.first { it.definition.id == "letter_0" }.isUnlocked)
        assertTrue(progressAfter.first { it.definition.id == "all_categories_round" }.isUnlocked)

        val encoded = AchievementTrackerState.encodeIntMap(mapOf("ا" to 10, "ب" to 3))
        val decoded = AchievementTrackerState.decodeIntMap(encoded)
        assertEquals(10, decoded["ا"])
        assertEquals(3, decoded["ب"])
    }

    @Test
    fun `audio tracks and sound effect packs have expected defaults and options`() {
        assertEquals(4, MusicTrack.entries.size)
        assertEquals(3, SoundEffectPack.entries.size)
        val defaults = GameSettings()
        assertEquals(MusicTrack.CALM_EVENING, defaults.musicTrack)
        assertEquals(SoundEffectPack.CLASSIC_CHIME, defaults.soundEffectPack)
    }
}
