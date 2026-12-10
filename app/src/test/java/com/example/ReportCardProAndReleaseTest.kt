package com.example

import com.example.data.PlayerReportAnalyzer
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.GameMode
import com.example.model.GameVariant
import com.example.model.PlayerAnalyticsState
import com.example.model.ReleaseHistoryCatalog
import com.example.model.RoundResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportCardProAndReleaseTest {

    private fun buildRound(
        letter: String,
        mode: GameMode,
        variant: GameVariant,
        answersByCategory: Map<Category, Pair<String, String?>>,
        validCount: Int,
        playerScore: Int,
        botScore: Int,
    ): RoundResult {
        val evals = Category.entries.mapIndexed { idx, cat ->
            val rawPair = answersByCategory[cat]
            val raw = rawPair?.first.orEmpty()
            val converted = rawPair?.second
            val isValid = idx < validCount && raw.isNotBlank()
            CategoryEvaluation(
                category = cat,
                playerAnswer = raw,
                convertedPlayerAnswer = converted,
                botAnswer = "ربات",
                isPlayerValid = isValid,
                isKnownInWordBank = isValid,
                isSharedAnswer = false,
                playerScore = if (isValid) 10 else 0,
                botScore = 5,
                startsWithCorrectLetter = isValid,
            )
        }
        return RoundResult(
            roundNumber = 1,
            totalRounds = 1,
            targetLetter = letter,
            gameMode = mode,
            gameVariant = variant,
            evaluations = evals,
            playerRoundScore = playerScore,
            botRoundScore = botScore,
            elapsedSeconds = 40,
        )
    }

    @Test
    fun `analyzes strongest and weakest game modes and variants accurately`() {
        var analytics = PlayerAnalyticsState()

        // Classic Solo AI: high accuracy & won match
        analytics = PlayerReportAnalyzer.applyRoundMetrics(
            current = analytics,
            roundResult = buildRound(
                letter = "ب",
                mode = GameMode.AI,
                variant = GameVariant.CLASSIC,
                answersByCategory = Category.entries.associateWith { "بهرام" to null },
                validCount = 20,
                playerScore = 200,
                botScore = 80,
            ),
            elapsedSeconds = 35,
            triggeredByPeerStop = false,
            timedOut = false,
        )
        analytics = PlayerReportAnalyzer.applyMatchMetrics(
            current = analytics,
            matchElapsedSeconds = 35,
            gameMode = GameMode.AI,
            gameVariant = GameVariant.CLASSIC,
            won = true,
        )

        // Reverse Cloud Online: lower accuracy & lost match
        analytics = PlayerReportAnalyzer.applyRoundMetrics(
            current = analytics,
            roundResult = buildRound(
                letter = "س",
                mode = GameMode.ONLINE,
                variant = GameVariant.REVERSE,
                answersByCategory = mapOf(Category.BOY_NAME to ("انیم" to "مینا")),
                validCount = 1,
                playerScore = 10,
                botScore = 120,
            ),
            elapsedSeconds = 80,
            triggeredByPeerStop = true,
            timedOut = false,
        )
        analytics = PlayerReportAnalyzer.applyMatchMetrics(
            current = analytics,
            matchElapsedSeconds = 80,
            gameMode = GameMode.ONLINE,
            gameVariant = GameVariant.REVERSE,
            won = false,
        )

        val report = PlayerReportAnalyzer.analyze(
            stats = AppStats(totalGamesPlayed = 2, totalWins = 1, totalLosses = 1),
            analytics = analytics,
        )

        assertEquals(GameMode.AI.name, report.strongestMode?.key)
        assertEquals(GameMode.ONLINE.name, report.weakestMode?.key)
        assertEquals(GameVariant.CLASSIC.name, report.strongestVariant?.key)
        assertEquals(GameVariant.REVERSE.name, report.weakestVariant?.key)
        assertTrue((report.strongestVariant?.strengthPercent ?: 0) > (report.weakestVariant?.strengthPercent ?: 100))
    }

    @Test
    fun `tracks hints and cheats totals plus most and least affected letters`() {
        var analytics = PlayerAnalyticsState()

        // Play rounds on ب, م, ژ so all 3 are in playedLetterKeys
        listOf("ب", "م", "ژ").forEach { ltr ->
            analytics = PlayerReportAnalyzer.applyRoundMetrics(
                current = analytics,
                roundResult = buildRound(
                    letter = ltr,
                    mode = GameMode.AI,
                    variant = GameVariant.CLASSIC,
                    answersByCategory = emptyMap(),
                    validCount = 0,
                    playerScore = 0,
                    botScore = 20,
                ),
                elapsedSeconds = 30,
                triggeredByPeerStop = false,
                timedOut = false,
            )
        }

        // Hints: 4 on ژ, 1 on م, 0 on ب
        repeat(4) {
            analytics = PlayerReportAnalyzer.applyAssistUsage(analytics, isCheat = false, targetLetter = "ژ")
        }
        analytics = PlayerReportAnalyzer.applyAssistUsage(analytics, isCheat = false, targetLetter = "م")

        // Cheats: 3 on ژ, 1 on ب, 0 on م
        repeat(3) {
            analytics = PlayerReportAnalyzer.applyAssistUsage(analytics, isCheat = true, targetLetter = "ژ")
        }
        analytics = PlayerReportAnalyzer.applyAssistUsage(analytics, isCheat = true, targetLetter = "ب")

        val report = PlayerReportAnalyzer.analyze(AppStats(totalGamesPlayed = 1), analytics)

        assertEquals(5, report.totalHintsUsed)
        assertEquals(4, report.totalCheatsUsed)
        assertEquals("ژ", report.mostHintedLetters.first().letter)
        assertEquals(4, report.mostHintedLetters.first().count)
        assertEquals("ب", report.leastHintedLetters.first().letter)
        assertEquals(0, report.leastHintedLetters.first().count)

        assertEquals("ژ", report.mostCheatedLetters.first().letter)
        assertEquals(3, report.mostCheatedLetters.first().count)
        assertEquals("م", report.leastCheatedLetters.first().letter)
        assertEquals(0, report.leastCheatedLetters.first().count)
    }

    @Test
    fun `computes top 10 repeated words across modes and merges converted reverse and finglish answers`() {
        var analytics = PlayerAnalyticsState()

        // Use بیتا 6 times in Girl Name (4 classic + 1 reverse + 1 finglish)
        repeat(4) {
            analytics = PlayerReportAnalyzer.applyRoundMetrics(
                current = analytics,
                roundResult = buildRound(
                    letter = "ب",
                    mode = GameMode.AI,
                    variant = GameVariant.CLASSIC,
                    answersByCategory = mapOf(
                        Category.GIRL_NAME to ("بیتا" to null),
                        Category.CITY to ("بابل" to null),
                        Category.FOOD to ("باقالی پلو" to null),
                        Category.ANIMAL to ("ببر" to null),
                        Category.FRUIT to ("به" to null),
                    ),
                    validCount = 4,
                    playerScore = 40,
                    botScore = 20,
                ),
                elapsedSeconds = 25,
                triggeredByPeerStop = false,
                timedOut = false,
            )
        }
        analytics = PlayerReportAnalyzer.applyRoundMetrics(
            current = analytics,
            roundResult = buildRound(
                letter = "ب",
                mode = GameMode.ONLINE,
                variant = GameVariant.REVERSE,
                answersByCategory = mapOf(
                    Category.GIRL_NAME to ("اتیب" to "بیتا"),
                    Category.COLOR to ("بنفش" to null),
                    Category.FLOWER to ("بنفشه" to null),
                    Category.COUNTRY to ("برزیل" to null),
                    Category.OBJECT to ("بشقاب" to null),
                    Category.JOB to ("بنا" to null),
                    Category.CELEBRITY to ("بهرام رادان" to null),
                ),
                validCount = 7,
                playerScore = 70,
                botScore = 50,
            ),
            elapsedSeconds = 30,
            triggeredByPeerStop = false,
            timedOut = false,
        )
        analytics = PlayerReportAnalyzer.applyRoundMetrics(
            current = analytics,
            roundResult = buildRound(
                letter = "ب",
                mode = GameMode.LOCAL_NETWORK,
                variant = GameVariant.FINGLISH,
                answersByCategory = mapOf(
                    Category.GIRL_NAME to ("bita" to "بیتا"),
                    Category.CITY to ("babol" to "بابل"),
                ),
                validCount = 2,
                playerScore = 20,
                botScore = 10,
            ),
            elapsedSeconds = 20,
            triggeredByPeerStop = false,
            timedOut = false,
        )

        // Encode & decode round-trip verification
        val roundTripped = PlayerAnalyticsState.decode(analytics.encode())
        val report = PlayerReportAnalyzer.analyze(AppStats(totalGamesPlayed = 6), roundTripped)

        assertEquals(10, report.topRepeatedWords.size)
        val first = report.topRepeatedWords.first()
        assertEquals(Category.GIRL_NAME.id, first.categoryId)
        assertEquals("بیتا", first.displayWord)
        assertEquals(6, first.count)

        val second = report.topRepeatedWords[1]
        assertEquals(Category.CITY.id, second.categoryId)
        assertEquals(5, second.count)

        // Verify non-increasing order 1..10
        report.topRepeatedWords.zipWithNext { a, b ->
            assertTrue(a.count >= b.count)
        }
    }

    @Test
    fun `release history catalog provides localized Jalali and Gregorian dates plus next version forecast`() {
        val entries = ReleaseHistoryCatalog.entries
        assertEquals(68, entries.size)
        assertEquals(1, entries.first().version)
        assertEquals(68, entries.last().version)
        assertEquals("2026-11-22", entries.first().releaseGregorianDate)
        assertEquals("۱۴۰۵/۰۹/۰۱", entries.first().localizedDate(AppLanguage.PERSIAN))

        val latest = entries.last()
        assertEquals("2026-12-10", latest.localizedDate(AppLanguage.ENGLISH))
        assertEquals("۱۴۰۵/۰۹/۱۹", latest.localizedDate(AppLanguage.PERSIAN))
        assertEquals("۱۴۰۵/۰۹/۱۹", latest.localizedDate(AppLanguage.PERSIAN_SLANG))

        val cadence = ReleaseHistoryCatalog.computeCadenceStats()
        assertEquals(68, cadence.latestVersion)
        assertEquals(19, cadence.activeDaysCount)
        assertTrue(cadence.avgUpdatesPerDay >= 2f)
        assertTrue(cadence.avgHoursBetweenUpdates in 4f..12f)
        assertNotNull(cadence.estimatedNextDateFa)
        assertNotNull(cadence.estimatedNextDateEn)
        assertTrue(cadence.estimatedNextDateEn > latest.releaseGregorianDate)

        val batchesAsc = ReleaseHistoryCatalog.groupedBatches(batchSize = 10, newestFirst = false)
        assertEquals(7, batchesAsc.size)
        assertEquals(1, batchesAsc.first().startVersion)
        assertEquals(10, batchesAsc.first().endVersion)
        assertEquals(10, batchesAsc.first().entries.size)
        assertEquals(61, batchesAsc.last().startVersion)
        assertEquals(68, batchesAsc.last().endVersion)
        assertTrue(batchesAsc.all { it.briefSummaryFa.isNotBlank() && it.briefSummaryEn.isNotBlank() })
    }
}
