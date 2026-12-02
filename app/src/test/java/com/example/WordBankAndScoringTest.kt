package com.example

import com.example.data.EnglishWordBank
import com.example.data.RoundEvaluator
import com.example.data.VariantTextHelper
import com.example.data.WordBank
import com.example.model.AchievementTrackerState
import com.example.model.AchievementsCatalog
import com.example.model.AppStats
import com.example.model.BotDifficulty
import com.example.model.Category
import com.example.model.GameSettings
import com.example.model.GameVariant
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
        assertEquals(20, MusicTrack.entries.size)
        assertEquals(8, SoundEffectPack.entries.size)
        val defaults = GameSettings()
        assertEquals(MusicTrack.CALM_EVENING, defaults.musicTrack)
        assertEquals(SoundEffectPack.CLASSIC_CHIME, defaults.soundEffectPack)
        assertEquals(GameVariant.CLASSIC, defaults.gameVariant)
    }

    @Test
    fun `hybrid mode accepts answers starting with either of two target letters`() {
        val evals = RoundEvaluator.evaluateTwoPlayers(
            targetLetter = "س",
            secondaryTargetLetter = "ب",
            gameVariant = GameVariant.HYBRID,
            localAnswers = mapOf(
                Category.GIRL_NAME to "سارا",
                Category.ANIMAL to "ببر",
                Category.FRUIT to "انار",
            ),
            opponentAnswers = mapOf(
                Category.GIRL_NAME to "سارا",
                Category.ANIMAL to "سمور",
                Category.FRUIT to "به",
            ),
        )
        val girl = evals.first { it.category == Category.GIRL_NAME }
        assertTrue(girl.isPlayerValid)
        assertTrue(girl.isSharedAnswer)
        assertEquals(5, girl.playerScore)

        val animal = evals.first { it.category == Category.ANIMAL }
        assertTrue(animal.isPlayerValid)
        assertFalse(animal.isSharedAnswer)
        assertEquals("ب", animal.matchedLetter)
        assertEquals(10, animal.playerScore)

        val fruit = evals.first { it.category == Category.FRUIT }
        assertFalse(fruit.isPlayerValid)
        assertEquals(0, fruit.playerScore)
        assertEquals(10, fruit.botScore)
    }

    @Test
    fun `reverse mode validates backwards words like ali as yla`() {
        val evals = RoundEvaluator.evaluateTwoPlayers(
            targetLetter = "ع",
            gameVariant = GameVariant.REVERSE,
            localAnswers = mapOf(
                Category.BOY_NAME to "یلع",
                Category.CITY to "تهران",
            ),
            opponentAnswers = mapOf(
                Category.BOY_NAME to "ندبع",
            ),
        )
        val boy = evals.first { it.category == Category.BOY_NAME }
        assertTrue(boy.startsWithCorrectLetter)
        assertTrue(boy.isPlayerValid)
        assertTrue(boy.isKnownInWordBank)
        assertEquals("علی", boy.convertedPlayerAnswer)
        assertEquals(10, boy.playerScore)

        val city = evals.first { it.category == Category.CITY }
        assertFalse(city.startsWithCorrectLetter)
        assertFalse(city.isPlayerValid)
        assertEquals(0, city.playerScore)
    }

    @Test
    fun `finglish mode converts finglish answers to persian at round end and scores accurately`() {
        val evals = RoundEvaluator.evaluateTwoPlayers(
            targetLetter = "س",
            gameVariant = GameVariant.FINGLISH,
            localAnswers = mapOf(
                Category.FRUIT to "sib",
                Category.GIRL_NAME to "sara",
                Category.BOY_NAME to "bahram",
            ),
            opponentAnswers = mapOf(
                Category.FRUIT to "sib",
                Category.GIRL_NAME to "setareh",
            ),
        )
        val fruit = evals.first { it.category == Category.FRUIT }
        assertTrue(fruit.startsWithCorrectLetter)
        assertTrue(fruit.isPlayerValid)
        assertEquals("سیب", fruit.convertedPlayerAnswer)
        assertTrue(fruit.isSharedAnswer)
        assertEquals(5, fruit.playerScore)

        val girl = evals.first { it.category == Category.GIRL_NAME }
        assertTrue(girl.isPlayerValid)
        assertEquals("سارا", girl.convertedPlayerAnswer)
        assertEquals(10, girl.playerScore)

        val wrongBoy = evals.first { it.category == Category.BOY_NAME }
        assertFalse(wrongBoy.startsWithCorrectLetter)
        assertFalse(wrongBoy.isPlayerValid)
        assertEquals(0, wrongBoy.playerScore)
    }

    @Test
    fun `english mode maps persian letters to english and covers all categories`() {
        assertEquals("J", VariantTextHelper.persianToEnglishLetter("ج"))
        for (persianLetter in PERSIAN_ALPHABET) {
            val enLetter = VariantTextHelper.persianToEnglishLetter(persianLetter)
            for (category in Category.entries) {
                val entries = EnglishWordBank.getEntries(enLetter, category)
                assertTrue("Missing English entries for $persianLetter -> $enLetter / $category", entries.isNotEmpty())
            }
        }

        val evals = RoundEvaluator.evaluateAgainstBot(
            targetLetter = "ج",
            gameVariant = GameVariant.ENGLISH,
            playerAnswers = mapOf(
                Category.BOY_NAME to "jan",
                Category.COUNTRY to "Japan",
                Category.GIRL_NAME to "Mary",
            ),
            difficulty = BotDifficulty.MEDIUM,
        )
        val boy = evals.first { it.category == Category.BOY_NAME }
        assertTrue(boy.startsWithCorrectLetter)
        assertTrue(boy.isPlayerValid)
        assertTrue(boy.isKnownInWordBank)

        val country = evals.first { it.category == Category.COUNTRY }
        assertTrue(country.isPlayerValid)

        val wrongGirl = evals.first { it.category == Category.GIRL_NAME }
        assertFalse(wrongGirl.startsWithCorrectLetter)
        assertFalse(wrongGirl.isPlayerValid)
        assertEquals(0, wrongGirl.playerScore)
    }

    @Test
    fun `challenger mode requires both letters anywhere regardless of position or order`() {
        assertTrue(PersianTextHelper.containsAllTargetLetters("آبتین", "ا", "ب"))
        assertTrue(PersianTextHelper.containsAllTargetLetters("ابتین", "ا", "ب"))
        assertTrue(PersianTextHelper.containsAllTargetLetters("بابک", "ا", "ب"))
        assertTrue(PersianTextHelper.containsAllTargetLetters("مهتاب", "م", "ت"))
        assertFalse(PersianTextHelper.containsAllTargetLetters("آرمین", "ا", "ب"))
        assertFalse(PersianTextHelper.containsAllTargetLetters("بهروز", "ا", "ب"))

        val evals = RoundEvaluator.evaluateTwoPlayers(
            targetLetter = "ا",
            secondaryTargetLetter = "ب",
            gameVariant = GameVariant.CHALLENGER,
            localAnswers = mapOf(
                Category.BOY_NAME to "آبتین",
                Category.GIRL_NAME to "مهتاب",
                Category.ANIMAL to "آرمین",
                Category.FRUIT to "بهروز",
            ),
            opponentAnswers = mapOf(
                Category.BOY_NAME to "آبتین",
                Category.GIRL_NAME to "زینب",
            ),
        )

        val sharedBoy = evals.first { it.category == Category.BOY_NAME }
        assertTrue(sharedBoy.startsWithCorrectLetter)
        assertTrue(sharedBoy.isPlayerValid)
        assertTrue(sharedBoy.isSharedAnswer)
        assertEquals(5, sharedBoy.playerScore)

        val validNonAdjacentGirl = evals.first { it.category == Category.GIRL_NAME }
        assertTrue(validNonAdjacentGirl.startsWithCorrectLetter)
        assertTrue(validNonAdjacentGirl.isPlayerValid)
        assertEquals(10, validNonAdjacentGirl.playerScore)

        val missingSecond = evals.first { it.category == Category.ANIMAL }
        assertFalse(missingSecond.startsWithCorrectLetter)
        assertFalse(missingSecond.isPlayerValid)
        assertEquals(0, missingSecond.playerScore)

        val missingFirst = evals.first { it.category == Category.FRUIT }
        assertFalse(missingFirst.startsWithCorrectLetter)
        assertFalse(missingFirst.isPlayerValid)
        assertEquals(0, missingFirst.playerScore)

        val botEvals = RoundEvaluator.evaluateAgainstBot(
            targetLetter = "ا",
            secondaryTargetLetter = "ب",
            gameVariant = GameVariant.CHALLENGER,
            playerAnswers = mapOf(Category.BOY_NAME to "آبتین"),
            difficulty = BotDifficulty.HARD,
        )
        assertEquals(Category.entries.size, botEvals.size)
        assertTrue(botEvals.first { it.category == Category.BOY_NAME }.isPlayerValid)

        val partner = WordBank.pickChallengerPartner("ا", PERSIAN_ALPHABET.filter { it != "ا" })
        assertNotNull(partner)
        assertTrue(partner != "ا")
    }
}
