package com.example

import com.example.data.PlayerReportAnalyzer
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.GameMode
import com.example.model.GameVariant
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportGrade
import com.example.model.RoundResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerReportAnalyzerTest {

    private fun sampleRound(
        letter: String,
        secondaryLetter: String? = null,
        variant: GameVariant = GameVariant.CLASSIC,
        playerScore: Int,
        botScore: Int,
        elapsedSeconds: Int,
        validCount: Int,
        uniqueCount: Int = validCount,
    ): RoundResult {
        val evals = Category.entries.mapIndexed { idx, cat ->
            val isValid = idx < validCount
            val isUnique = isValid && idx < uniqueCount
            CategoryEvaluation(
                category = cat,
                playerAnswer = if (isValid) "کلمه$idx" else "",
                botAnswer = "ربات$idx",
                isPlayerValid = isValid,
                isKnownInWordBank = isValid,
                isSharedAnswer = isValid && !isUnique,
                playerScore = if (!isValid) 0 else if (isUnique) 10 else 5,
                botScore = 5,
                startsWithCorrectLetter = isValid,
            )
        }
        return RoundResult(
            roundNumber = 1,
            totalRounds = 1,
            targetLetter = letter,
            secondaryTargetLetter = secondaryLetter,
            gameVariant = variant,
            evaluations = evals,
            playerRoundScore = playerScore,
            botRoundScore = botScore,
            elapsedSeconds = elapsedSeconds,
        )
    }

    @Test
    fun `analytics tracks all 32 letters with mastery percentage and response speeds`() {
        var analytics = PlayerAnalyticsState()
        // Fast high-mastery round on letter م (18 valid in 45s)
        analytics = PlayerReportAnalyzer.applyRoundMetrics(
            current = analytics,
            roundResult = sampleRound(
                letter = "م",
                playerScore = 160,
                botScore = 110,
                elapsedSeconds = 45,
                validCount = 18,
                uniqueCount = 14,
            ),
            elapsedSeconds = 45,
            triggeredByPeerStop = false,
            timedOut = false,
        )
        // Slower low-mastery round on letter ض (6 valid in 110s, lost round)
        analytics = PlayerReportAnalyzer.applyRoundMetrics(
            current = analytics,
            roundResult = sampleRound(
                letter = "ض",
                playerScore = 50,
                botScore = 95,
                elapsedSeconds = 110,
                validCount = 6,
                uniqueCount = 4,
            ),
            elapsedSeconds = 110,
            triggeredByPeerStop = false,
            timedOut = true,
        )
        // Record 3 matches (1 win, 1 draw, 1 loss)
        analytics = PlayerReportAnalyzer.applyMatchMetrics(analytics, 45, GameMode.AI, GameVariant.CLASSIC)
        analytics = PlayerReportAnalyzer.applyMatchMetrics(analytics, 110, GameMode.AI, GameVariant.CHALLENGER)

        val stats = AppStats(
            totalGamesPlayed = 3,
            totalWins = 1,
            totalDraws = 1,
            totalLosses = 1,
            highScore = 160,
        )

        val report = PlayerReportAnalyzer.analyze(stats, analytics)

        assertEquals(32, report.allLettersReport.size)
        assertEquals(PERSIAN_ALPHABET, report.allLettersReport.map { it.letter })
        assertEquals(2, report.coveredLettersCount)

        val mimRow = report.allLettersReport.first { it.letter == "م" }
        assertTrue(mimRow.isPlayed)
        assertTrue(mimRow.masteryPercent in 85..100)
        assertEquals(45f, mimRow.avgRoundSeconds, 0.01f)
        assertEquals(2.5f, mimRow.secondsPerValidWord, 0.01f)

        val zadRow = report.allLettersReport.first { it.letter == "ض" }
        assertTrue(zadRow.isPlayed)
        assertTrue(zadRow.masteryPercent < mimRow.masteryPercent)

        val unplayedRow = report.allLettersReport.first { it.letter == "ژ" }
        assertEquals(0, unplayedRow.masteryPercent)
        assertEquals(0f, unplayedRow.avgRoundSeconds, 0.01f)

        assertEquals(1, report.wins)
        assertEquals(1, report.draws)
        assertEquals(1, report.losses)
        assertEquals(45, report.fastestRoundSeconds)
        assertEquals(110, report.slowestRoundSeconds)
        assertEquals(50, report.stopDecisivenessPercent)
        assertNotNull(report.strongestCategory)
        assertTrue(report.insights.size >= 4)
        assertEquals("م", report.strongestLetters.first().letter)
        assertEquals("م", report.fastestLetters.first().letter)
    }

    @Test
    fun `analytics encode and decode preserve full round telemetry and 32-letter map`() {
        var original = PlayerAnalyticsState()
        original = PlayerReportAnalyzer.applyRoundMetrics(
            current = original,
            roundResult = sampleRound(
                letter = "ا",
                secondaryLetter = "ب",
                variant = GameVariant.CHALLENGER,
                playerScore = 150,
                botScore = 100,
                elapsedSeconds = 60,
                validCount = 15,
            ),
            elapsedSeconds = 60,
            triggeredByPeerStop = false,
            timedOut = false,
        )
        original = PlayerReportAnalyzer.applyMatchMetrics(original, 60, GameMode.ONLINE, GameVariant.CHALLENGER)

        val encoded = original.encode()
        val decoded = PlayerAnalyticsState.decode(encoded)

        assertEquals(original.totalRoundsPlayed, decoded.totalRoundsPlayed)
        assertEquals(original.totalMatchDurationSeconds, decoded.totalMatchDurationSeconds)
        assertEquals(original.fastestRoundSeconds, decoded.fastestRoundSeconds)
        assertEquals(original.stopButtonPresses, decoded.stopButtonPresses)
        assertEquals(original.totalValidAnswers, decoded.totalValidAnswers)
        assertEquals(original.gamesByMode, decoded.gamesByMode)
        assertEquals(original.gamesByVariant, decoded.gamesByVariant)
        assertEquals(original.letterStats["ا"], decoded.letterStats["ا"])
        assertEquals(original.letterStats["ب"], decoded.letterStats["ب"])
        assertEquals(original.categoryStats, decoded.categoryStats)
    }

    @Test
    fun `appStats effectiveLosses gracefully handles legacy pre-draw records`() {
        val legacyStats = AppStats(
            totalGamesPlayed = 10,
            totalWins = 7,
            totalDraws = 0,
            totalLosses = 0,
        )
        assertEquals(3, legacyStats.effectiveLosses)

        val modernStats = AppStats(
            totalGamesPlayed = 10,
            totalWins = 6,
            totalDraws = 2,
            totalLosses = 2,
        )
        assertEquals(2, modernStats.effectiveLosses)
        assertEquals(60, modernStats.winRatePercent)
        assertEquals(20, modernStats.drawRatePercent)
        assertEquals(20, modernStats.lossRatePercent)
    }

    @Test
    fun `high performing player achieves S_PLUS grade`() {
        var analytics = PlayerAnalyticsState()
        for (letter in PERSIAN_ALPHABET) {
            analytics = PlayerReportAnalyzer.applyRoundMetrics(
                current = analytics,
                roundResult = sampleRound(
                    letter = letter,
                    playerScore = 190,
                    botScore = 110,
                    elapsedSeconds = 40,
                    validCount = 20,
                    uniqueCount = 19,
                ),
                elapsedSeconds = 40,
                triggeredByPeerStop = false,
                timedOut = false,
            )
        }
        repeat(6) {
            analytics = PlayerReportAnalyzer.applyMatchMetrics(analytics, 120, GameMode.AI, GameVariant.CLASSIC)
        }
        val stats = AppStats(totalGamesPlayed = 6, totalWins = 6, totalDraws = 0, totalLosses = 0, highScore = 190)
        val report = PlayerReportAnalyzer.analyze(stats, analytics)
        assertEquals(PlayerReportGrade.S_PLUS, report.grade)
        assertEquals(32, report.coveredLettersCount)
    }
}
