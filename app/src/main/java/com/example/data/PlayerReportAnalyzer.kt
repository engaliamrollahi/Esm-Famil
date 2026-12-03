package com.example.data

import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BehavioralInsight
import com.example.model.BehavioralTraitKind
import com.example.model.Category
import com.example.model.CategoryPerformanceStat
import com.example.model.GameMode
import com.example.model.GameVariant
import com.example.model.LetterAssistRank
import com.example.model.LetterPerformanceStat
import com.example.model.LetterReportRow
import com.example.model.ModePerformanceStat
import com.example.model.ModeReportRow
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PersianTextHelper
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportGrade
import com.example.model.PlayerReportSummary
import com.example.model.RoundResult
import com.example.model.WordFrequencyStat
import com.example.ui.localization.title
import kotlin.math.roundToInt

object PlayerReportAnalyzer {

    fun applyAssistUsage(
        current: PlayerAnalyticsState,
        isCheat: Boolean,
        targetLetter: String,
        secondaryLetter: String? = null,
    ): PlayerAnalyticsState {
        val letters = buildList {
            if (targetLetter in PERSIAN_ALPHABET) add(targetLetter)
            if (!secondaryLetter.isNullOrBlank() && secondaryLetter in PERSIAN_ALPHABET && secondaryLetter != targetLetter) {
                add(secondaryLetter)
            }
        }
        return if (isCheat) {
            val nextMap = current.cheatsByLetter.toMutableMap()
            letters.forEach { l -> nextMap[l] = (nextMap[l] ?: 0) + 1 }
            current.copy(
                totalCheatsUsed = current.totalCheatsUsed + 1,
                cheatsByLetter = nextMap,
            )
        } else {
            val nextMap = current.hintsByLetter.toMutableMap()
            letters.forEach { l -> nextMap[l] = (nextMap[l] ?: 0) + 1 }
            current.copy(
                totalHintsUsed = current.totalHintsUsed + 1,
                hintsByLetter = nextMap,
            )
        }
    }

    fun applyRoundMetrics(
        current: PlayerAnalyticsState,
        roundResult: RoundResult,
        elapsedSeconds: Int,
        triggeredByPeerStop: Boolean,
        timedOut: Boolean,
    ): PlayerAnalyticsState {
        val safeElapsed = elapsedSeconds.coerceAtLeast(0)
        val evals = roundResult.evaluations
        val validCount = evals.count { it.isPlayerValid }
        val attempts = evals.size
        val uniqueTenCount = evals.count { it.isPlayerValid && it.playerScore >= 10 }
        val sharedFiveCount = evals.count { it.isPlayerValid && it.playerScore == 5 }
        val roundWon = roundResult.playerRoundScore > roundResult.botRoundScore
        val pressedStop = !triggeredByPeerStop && !timedOut

        val nextFastest = when {
            safeElapsed <= 0 -> current.fastestRoundSeconds
            current.fastestRoundSeconds <= 0 -> safeElapsed
            else -> minOf(current.fastestRoundSeconds, safeElapsed)
        }
        val nextSlowest = if (safeElapsed > current.slowestRoundSeconds) safeElapsed else current.slowestRoundSeconds

        val activeLetters = buildList {
            if (roundResult.targetLetter in PERSIAN_ALPHABET) add(roundResult.targetLetter)
            val secondary = roundResult.secondaryTargetLetter
            if (roundResult.gameVariant.usesDualLetters() &&
                !secondary.isNullOrBlank() &&
                secondary in PERSIAN_ALPHABET &&
                secondary != roundResult.targetLetter
            ) {
                add(secondary)
            }
        }

        val updatedLetterStats = current.letterStats.toMutableMap()
        activeLetters.forEach { letter ->
            val prev = updatedLetterStats[letter] ?: LetterPerformanceStat(letter = letter)
            val prevFast = prev.fastestRoundSeconds
            val letterFast = when {
                safeElapsed <= 0 -> prevFast
                prevFast <= 0 -> safeElapsed
                else -> minOf(prevFast, safeElapsed)
            }
            updatedLetterStats[letter] = prev.copy(
                roundsPlayed = prev.roundsPlayed + 1,
                roundsWon = prev.roundsWon + if (roundWon) 1 else 0,
                validAnswers = prev.validAnswers + validCount,
                categoriesAttempted = prev.categoriesAttempted + attempts,
                totalScore = prev.totalScore + roundResult.playerRoundScore,
                totalElapsedSeconds = prev.totalElapsedSeconds + safeElapsed,
                bestRoundScore = maxOf(prev.bestRoundScore, roundResult.playerRoundScore),
                fastestRoundSeconds = letterFast,
            )
        }

        val updatedCatStats = current.categoryStats.toMutableMap()
        val updatedWordUsage = current.wordUsageCounts.toMutableMap()
        evals.forEach { eval ->
            val catId = eval.category.id
            val prev = updatedCatStats[catId] ?: CategoryPerformanceStat(categoryId = catId)
            updatedCatStats[catId] = prev.copy(
                attempts = prev.attempts + 1,
                validCount = prev.validCount + if (eval.isPlayerValid) 1 else 0,
                tenPointCount = prev.tenPointCount + if (eval.isPlayerValid && eval.playerScore >= 10) 1 else 0,
            )

            val candidateWord = (eval.convertedPlayerAnswer?.takeIf { it.isNotBlank() } ?: eval.playerAnswer)
                .replace("|", " ")
                .replace("\n", " ")
                .trim()
            if (candidateWord.isNotBlank()) {
                val norm = PersianTextHelper.normalize(candidateWord)
                if (norm.length >= 2) {
                    val wordKey = "${catId}::$norm"
                    val prevWord = updatedWordUsage[wordKey]
                    updatedWordUsage[wordKey] = WordFrequencyStat(
                        key = wordKey,
                        categoryId = catId,
                        displayWord = prevWord?.displayWord ?: candidateWord,
                        count = (prevWord?.count ?: 0) + 1,
                    )
                }
            }
        }

        val trimmedWords = if (updatedWordUsage.size > PlayerAnalyticsState.MAX_TRACKED_WORDS) {
            updatedWordUsage.entries
                .sortedByDescending { it.value.count }
                .take(PlayerAnalyticsState.MAX_TRACKED_WORDS)
                .associate { it.key to it.value }
        } else {
            updatedWordUsage
        }

        val modeKey = roundResult.gameMode.name
        val prevModeStat = current.modeStats[modeKey] ?: ModePerformanceStat(key = modeKey)
        val updatedModeStats = current.modeStats.toMutableMap()
        updatedModeStats[modeKey] = prevModeStat.copy(
            roundsPlayed = prevModeStat.roundsPlayed + 1,
            validAnswers = prevModeStat.validAnswers + validCount,
            categoriesAttempted = prevModeStat.categoriesAttempted + attempts,
            totalScore = prevModeStat.totalScore + roundResult.playerRoundScore,
            totalElapsedSeconds = prevModeStat.totalElapsedSeconds + safeElapsed,
        )

        val variantKey = roundResult.gameVariant.name
        val prevVariantStat = current.variantStats[variantKey] ?: ModePerformanceStat(key = variantKey)
        val updatedVariantStats = current.variantStats.toMutableMap()
        updatedVariantStats[variantKey] = prevVariantStat.copy(
            roundsPlayed = prevVariantStat.roundsPlayed + 1,
            validAnswers = prevVariantStat.validAnswers + validCount,
            categoriesAttempted = prevVariantStat.categoriesAttempted + attempts,
            totalScore = prevVariantStat.totalScore + roundResult.playerRoundScore,
            totalElapsedSeconds = prevVariantStat.totalElapsedSeconds + safeElapsed,
        )

        return current.copy(
            totalRoundsPlayed = current.totalRoundsPlayed + 1,
            totalRoundDurationSeconds = current.totalRoundDurationSeconds + safeElapsed,
            fastestRoundSeconds = nextFastest,
            slowestRoundSeconds = nextSlowest,
            stopButtonPresses = current.stopButtonPresses + if (pressedStop) 1 else 0,
            timedOutRounds = current.timedOutRounds + if (timedOut) 1 else 0,
            totalValidAnswers = current.totalValidAnswers + validCount,
            totalCategoriesAttempted = current.totalCategoriesAttempted + attempts,
            totalUniqueTenAnswers = current.totalUniqueTenAnswers + uniqueTenCount,
            totalSharedFiveAnswers = current.totalSharedFiveAnswers + sharedFiveCount,
            letterStats = updatedLetterStats,
            categoryStats = updatedCatStats,
            modeStats = updatedModeStats,
            variantStats = updatedVariantStats,
            wordUsageCounts = trimmedWords,
        )
    }

    fun applyMatchMetrics(
        current: PlayerAnalyticsState,
        matchElapsedSeconds: Int,
        gameMode: GameMode,
        gameVariant: GameVariant,
        won: Boolean = false,
    ): PlayerAnalyticsState {
        val nextModes = current.gamesByMode.toMutableMap()
        nextModes[gameMode.name] = (nextModes[gameMode.name] ?: 0) + 1

        val nextVariants = current.gamesByVariant.toMutableMap()
        nextVariants[gameVariant.name] = (nextVariants[gameVariant.name] ?: 0) + 1

        val nextModeStats = current.modeStats.toMutableMap()
        val prevMode = nextModeStats[gameMode.name] ?: ModePerformanceStat(key = gameMode.name)
        nextModeStats[gameMode.name] = prevMode.copy(
            matchesPlayed = prevMode.matchesPlayed + 1,
            matchesWon = prevMode.matchesWon + if (won) 1 else 0,
        )

        val nextVariantStats = current.variantStats.toMutableMap()
        val prevVar = nextVariantStats[gameVariant.name] ?: ModePerformanceStat(key = gameVariant.name)
        nextVariantStats[gameVariant.name] = prevVar.copy(
            matchesPlayed = prevVar.matchesPlayed + 1,
            matchesWon = prevVar.matchesWon + if (won) 1 else 0,
        )

        return current.copy(
            totalMatchDurationSeconds = current.totalMatchDurationSeconds + matchElapsedSeconds.coerceAtLeast(0),
            gamesByMode = nextModes,
            gamesByVariant = nextVariants,
            modeStats = nextModeStats,
            variantStats = nextVariantStats,
        )
    }

    fun analyze(
        stats: AppStats,
        analytics: PlayerAnalyticsState,
    ): PlayerReportSummary {
        val allLettersReport = PERSIAN_ALPHABET.map { letter ->
            val stat = analytics.letterStats[letter] ?: LetterPerformanceStat(letter = letter)
            LetterReportRow(
                letter = letter,
                stat = stat,
                masteryPercent = stat.masteryPercent,
                avgRoundSeconds = stat.avgRoundSeconds,
                secondsPerValidWord = stat.secondsPerValidWord,
                wordsPerMinute = stat.wordsPerMinute,
            )
        }

        val playedLetters = allLettersReport.filter { it.isPlayed }
        val coveredLettersCount = playedLetters.size
        val avgMasteryAcrossAll32 = (allLettersReport.sumOf { it.masteryPercent } / PERSIAN_ALPHABET.size.toFloat()).roundToInt()

        val strongestLetters = playedLetters
            .sortedWith(compareByDescending<LetterReportRow> { it.masteryPercent }.thenByDescending { it.stat.roundsPlayed })
            .take(3)

        val fastestLetters = playedLetters
            .filter { it.avgRoundSeconds > 0f }
            .sortedBy { if (it.secondsPerValidWord > 0f) it.secondsPerValidWord else it.avgRoundSeconds }
            .take(3)

        val weakestLetters = playedLetters
            .sortedWith(compareBy<LetterReportRow> { it.masteryPercent }.thenBy { it.stat.roundsPlayed })
            .take(3)

        val catStatsList = analytics.categoryStats.values.filter { it.attempts > 0 }
        val strongestCategory = catStatsList.maxWithOrNull(
            compareBy<CategoryPerformanceStat> { it.accuracyPercent }.thenBy { it.tenPointCount }
        )
        val weakestCategory = if (catStatsList.size >= 2) {
            catStatsList.minWithOrNull(
                compareBy<CategoryPerformanceStat> { it.accuracyPercent }.thenByDescending { it.attempts }
            )
        } else {
            null
        }

        val modeReports = GameMode.entries.map { mode ->
            val rawStat = analytics.modeStats[mode.name] ?: ModePerformanceStat(
                key = mode.name,
                matchesPlayed = analytics.gamesByMode[mode.name] ?: 0,
            )
            val effectiveStat = if (rawStat.matchesPlayed == 0 && (analytics.gamesByMode[mode.name] ?: 0) > 0) {
                rawStat.copy(matchesPlayed = analytics.gamesByMode[mode.name] ?: 0)
            } else {
                rawStat
            }
            val titleEn = when (mode) {
                GameMode.AI -> "Solo AI"
                GameMode.LOCAL_NETWORK -> "Local Network"
                GameMode.ONLINE -> "Cloud Online"
            }
            ModeReportRow(
                key = mode.name,
                titleFa = mode.titleFa,
                titleEn = titleEn,
                stat = effectiveStat,
                strengthPercent = effectiveStat.strengthPercent,
            )
        }.sortedByDescending { it.strengthPercent }

        val playedModeReports = modeReports.filter { it.isPlayed }
        val strongestMode = playedModeReports.maxWithOrNull(
            compareBy<ModeReportRow> { it.strengthPercent }.thenBy { it.stat.roundsPlayed }.thenBy { it.stat.matchesPlayed }
        )
        val weakestMode = if (playedModeReports.size >= 2) {
            playedModeReports.minWithOrNull(
                compareBy<ModeReportRow> { it.strengthPercent }.thenByDescending { it.stat.roundsPlayed }
            )
        } else {
            null
        }

        val variantReports = GameVariant.entries.map { variant ->
            val rawStat = analytics.variantStats[variant.name] ?: ModePerformanceStat(
                key = variant.name,
                matchesPlayed = analytics.gamesByVariant[variant.name] ?: 0,
            )
            val effectiveStat = if (rawStat.matchesPlayed == 0 && (analytics.gamesByVariant[variant.name] ?: 0) > 0) {
                rawStat.copy(matchesPlayed = analytics.gamesByVariant[variant.name] ?: 0)
            } else {
                rawStat
            }
            ModeReportRow(
                key = variant.name,
                titleFa = variant.titleFa,
                titleEn = variant.titleEn,
                stat = effectiveStat,
                strengthPercent = effectiveStat.strengthPercent,
            )
        }.sortedByDescending { it.strengthPercent }

        val playedVariantReports = variantReports.filter { it.isPlayed }
        val strongestVariant = playedVariantReports.maxWithOrNull(
            compareBy<ModeReportRow> { it.strengthPercent }.thenBy { it.stat.roundsPlayed }.thenBy { it.stat.matchesPlayed }
        )
        val weakestVariant = if (playedVariantReports.size >= 2) {
            playedVariantReports.minWithOrNull(
                compareBy<ModeReportRow> { it.strengthPercent }.thenByDescending { it.stat.roundsPlayed }
            )
        } else {
            null
        }

        val playedLetterKeys = (playedLetters.map { it.letter } +
            analytics.hintsByLetter.keys +
            analytics.cheatsByLetter.keys).distinct()

        val mostHintedLetters = analytics.hintsByLetter.entries
            .filter { it.value > 0 }
            .sortedByDescending { it.value }
            .map { LetterAssistRank(letter = it.key, count = it.value) }
            .take(5)

        val leastHintedLetters = if (playedLetterKeys.isNotEmpty() && analytics.totalHintsUsed > 0) {
            playedLetterKeys
                .map { l -> LetterAssistRank(letter = l, count = analytics.hintsByLetter[l] ?: 0) }
                .sortedWith(compareBy<LetterAssistRank> { it.count }.thenBy { it.letter })
                .take(5)
        } else {
            emptyList()
        }

        val mostCheatedLetters = analytics.cheatsByLetter.entries
            .filter { it.value > 0 }
            .sortedByDescending { it.value }
            .map { LetterAssistRank(letter = it.key, count = it.value) }
            .take(5)

        val leastCheatedLetters = if (playedLetterKeys.isNotEmpty() && analytics.totalCheatsUsed > 0) {
            playedLetterKeys
                .map { l -> LetterAssistRank(letter = l, count = analytics.cheatsByLetter[l] ?: 0) }
                .sortedWith(compareBy<LetterAssistRank> { it.count }.thenBy { it.letter })
                .take(5)
        } else {
            emptyList()
        }

        val topRepeatedWords = analytics.wordUsageCounts.values
            .filter { it.count > 0 && it.displayWord.isNotBlank() }
            .sortedWith(compareByDescending<WordFrequencyStat> { it.count }.thenBy { it.displayWord })
            .take(10)

        val totalMatches = stats.totalGamesPlayed
        val wins = stats.totalWins
        val draws = stats.totalDraws
        val losses = stats.effectiveLosses

        val avgMatchDurationSeconds = when {
            totalMatches > 0 && analytics.totalMatchDurationSeconds > 0L ->
                analytics.totalMatchDurationSeconds.toFloat() / totalMatches
            analytics.totalRoundsPlayed > 0 && analytics.totalRoundDurationSeconds > 0L ->
                analytics.totalRoundDurationSeconds.toFloat() / analytics.totalRoundsPlayed
            else -> 0f
        }

        val accuracy = analytics.overallAccuracyPercent
        val uniquePct = analytics.uniqueAnswerPercent
        val coveragePct = ((coveredLettersCount * 100f) / PERSIAN_ALPHABET.size).roundToInt()

        val overallIndex = if (totalMatches == 0 && analytics.totalRoundsPlayed == 0) {
            0
        } else {
            val winComponent = if (totalMatches > 0) stats.winRatePercent else (accuracy * 0.8f).roundToInt()
            val uniqueComponent = if (uniquePct > 0) uniquePct else accuracy
            (winComponent * 0.35f + accuracy * 0.35f + uniqueComponent * 0.15f + coveragePct * 0.15f)
                .roundToInt()
                .coerceIn(0, 100)
        }

        val grade = when {
            overallIndex >= 88 && totalMatches >= 5 -> PlayerReportGrade.S_PLUS
            overallIndex >= 78 && totalMatches >= 2 -> PlayerReportGrade.A_PLUS
            overallIndex >= 66 -> PlayerReportGrade.A
            overallIndex >= 54 -> PlayerReportGrade.B_PLUS
            overallIndex >= 40 -> PlayerReportGrade.B
            overallIndex >= 20 -> PlayerReportGrade.C
            else -> PlayerReportGrade.D
        }

        val favoriteModeEntry = analytics.gamesByMode.maxByOrNull { it.value }?.key
        val favoriteVariantEntry = analytics.gamesByVariant.maxByOrNull { it.value }?.key

        val (personaTitleFa, personaTitleEn, personaSummaryFa, personaSummaryEn) = buildPersona(
            stats = stats,
            analytics = analytics,
            accuracy = accuracy,
            uniquePct = uniquePct,
        )

        val insights = buildBehavioralInsights(
            stats = stats,
            analytics = analytics,
            strongestCategory = strongestCategory,
            weakestCategory = weakestCategory,
            strongestLetters = strongestLetters,
            fastestLetters = fastestLetters,
            weakestLetters = weakestLetters,
            unplayedLettersCount = PERSIAN_ALPHABET.size - coveredLettersCount,
            strongestMode = strongestMode,
            weakestMode = weakestMode,
            strongestVariant = strongestVariant,
            weakestVariant = weakestVariant,
            mostHintedLetters = mostHintedLetters,
            mostCheatedLetters = mostCheatedLetters,
        )

        return PlayerReportSummary(
            grade = grade,
            overallIndex = overallIndex,
            totalMatches = totalMatches,
            wins = wins,
            draws = draws,
            losses = losses,
            winRatePercent = stats.winRatePercent,
            drawRatePercent = stats.drawRatePercent,
            lossRatePercent = stats.lossRatePercent,
            avgMatchDurationSeconds = avgMatchDurationSeconds,
            avgRoundDurationSeconds = analytics.avgRoundDurationSeconds,
            fastestRoundSeconds = analytics.fastestRoundSeconds,
            slowestRoundSeconds = analytics.slowestRoundSeconds,
            wordsPerMinute = analytics.wordsPerMinute,
            stopDecisivenessPercent = analytics.stopDecisivenessPercent,
            overallAccuracyPercent = accuracy,
            uniqueAnswerPercent = uniquePct,
            coveredLettersCount = coveredLettersCount,
            avgMasteryAcrossAll32 = avgMasteryAcrossAll32,
            allLettersReport = allLettersReport,
            strongestLetters = strongestLetters,
            fastestLetters = fastestLetters,
            weakestLetters = weakestLetters,
            strongestCategory = strongestCategory,
            weakestCategory = weakestCategory,
            favoriteModeName = favoriteModeEntry,
            favoriteVariantName = favoriteVariantEntry,
            modeReports = modeReports,
            strongestMode = strongestMode,
            weakestMode = weakestMode,
            variantReports = variantReports,
            strongestVariant = strongestVariant,
            weakestVariant = weakestVariant,
            totalHintsUsed = analytics.totalHintsUsed,
            totalCheatsUsed = analytics.totalCheatsUsed,
            mostHintedLetters = mostHintedLetters,
            leastHintedLetters = leastHintedLetters,
            mostCheatedLetters = mostCheatedLetters,
            leastCheatedLetters = leastCheatedLetters,
            topRepeatedWords = topRepeatedWords,
            personaTitleFa = personaTitleFa,
            personaTitleEn = personaTitleEn,
            personaSummaryFa = personaSummaryFa,
            personaSummaryEn = personaSummaryEn,
            insights = insights,
        )
    }

    private data class PersonaTuple(
        val titleFa: String,
        val titleEn: String,
        val summaryFa: String,
        val summaryEn: String,
    )

    private fun buildPersona(
        stats: AppStats,
        analytics: PlayerAnalyticsState,
        accuracy: Int,
        uniquePct: Int,
    ): PersonaTuple {
        if (analytics.totalRoundsPlayed == 0 && stats.totalGamesPlayed == 0) {
            return PersonaTuple(
                titleFa = "آماده شروع تحلیل",
                titleEn = "Ready to Profile",
                summaryFa = "هنوز دوری ثبت نشده است. با انجام اولین مسابقه، سبک بازی، سرعت پاسخگویی، عملکرد مودها و درصد مهارت شما در تمام ۳۲ حرف در اینجا رسم می‌شود.",
                summaryEn = "No rounds recorded yet. Play your first match to unlock speed telemetry, mode rankings, 32-letter mastery, and behavioral insights.",
            )
        }

        val wpm = analytics.wordsPerMinute
        val stopPct = analytics.stopDecisivenessPercent

        return when {
            wpm >= 14f && stopPct >= 60 && accuracy >= 65 -> PersonaTuple(
                titleFa = "شکارچی برق‌آسای استاپ!",
                titleEn = "Lightning STOP! Hunter",
                summaryFa = "شما با سرعت بالای ${wpm.roundToInt()} کلمه در دقیقه و زدن به موقع دکمه استاپ ($stopPct٪ دورها)، حریفان را غافلگیر می‌کنید و هم‌زمان دقت $accuracy٪ خود را حفظ کرده‌اید.",
                summaryEn = "At ${wpm.roundToInt()} words/min and $stopPct% early STOP calls, you pressure opponents quickly while holding $accuracy% accuracy.",
            )
            uniquePct >= 70 && accuracy >= 70 -> PersonaTuple(
                titleFa = "ادیب خلاق و کم‌تکرار",
                titleEn = "Creative Wordsmith",
                summaryFa = "$uniquePct٪ پاسخ‌های صحیح شما کاملاً یکتا (۱۰ امتیازی) هستند! با دقت $accuracy٪ ترجیح می‌دهید کلمات خاص و غیرتکراری پیدا کنید.",
                summaryEn = "$uniquePct% of your scored answers are 10-pt unique words! You favor rare, original vocabulary at $accuracy% precision.",
            )
            stopPct < 45 && analytics.timedOutRounds > analytics.stopButtonPresses -> PersonaTuple(
                titleFa = "تایپیست صبور و دقیق",
                titleEn = "Methodical Full-Timer",
                summaryFa = "بیشتر ترجیح می‌دهید از تمام زمان دور استفاده کنید تا پاسخ‌ها کامل و مطمئن باشند (میانگین هر دور ${analytics.avgRoundDurationSeconds.roundToInt()} ثانیه).",
                summaryEn = "You prefer utilizing the full timer (${analytics.avgRoundDurationSeconds.roundToInt()}s avg/round) to craft thorough, high-accuracy answers.",
            )
            stats.winRatePercent >= 65 && stats.totalGamesPlayed >= 3 -> PersonaTuple(
                titleFa = "فرمانده میدان رقابت",
                titleEn = "Arena Strategist",
                summaryFa = "با نرخ پیروزی ${stats.winRatePercent}٪ و دقت $accuracy٪، تعادل بسیار خوبی بین سرعت، انتخاب کلمات امن و مدیریت راندها برقرار کرده‌اید.",
                summaryEn = "With a ${stats.winRatePercent}% win rate and $accuracy% accuracy, you balance speed, consistency, and tactical round timing.",
            )
            else -> PersonaTuple(
                titleFa = "بازیکن رو‌به‌رشد و متعادل",
                titleEn = "Balanced Contender",
                summaryFa = "عملکرد متعادل با دقت $accuracy٪ و سرعت ${wpm.roundToInt()} کلمه در دقیقه؛ با تمرین حروف ضعیف‌تر به راحتی به رده S می‌رسید.",
                summaryEn = "Steady performance with $accuracy% accuracy and ${wpm.roundToInt()} WPM. Practicing weaker letters will push you to S-rank.",
            )
        }
    }

    private fun buildBehavioralInsights(
        stats: AppStats,
        analytics: PlayerAnalyticsState,
        strongestCategory: CategoryPerformanceStat?,
        weakestCategory: CategoryPerformanceStat?,
        strongestLetters: List<LetterReportRow>,
        fastestLetters: List<LetterReportRow>,
        weakestLetters: List<LetterReportRow>,
        unplayedLettersCount: Int,
        strongestMode: ModeReportRow?,
        weakestMode: ModeReportRow?,
        strongestVariant: ModeReportRow?,
        weakestVariant: ModeReportRow?,
        mostHintedLetters: List<LetterAssistRank>,
        mostCheatedLetters: List<LetterAssistRank>,
    ): List<BehavioralInsight> {
        if (analytics.totalRoundsPlayed == 0 && stats.totalGamesPlayed == 0 &&
            analytics.totalHintsUsed == 0 && analytics.totalCheatsUsed == 0
        ) return emptyList()

        val list = mutableListOf<BehavioralInsight>()

        // 1. Speed & STOP behavior
        val avgRound = analytics.avgRoundDurationSeconds.roundToInt()
        val fastStr = if (analytics.fastestRoundSeconds > 0) "${analytics.fastestRoundSeconds}ث" else "—"
        val fastStrEn = if (analytics.fastestRoundSeconds > 0) "${analytics.fastestRoundSeconds}s" else "—"
        list += BehavioralInsight(
            kind = BehavioralTraitKind.SPEED_STYLE,
            titleFa = "ریتم سرعت و مدیریت زمان",
            titleEn = "Pace & Time Management",
            detailFa = "میانگین هر دور $avgRound ثانیه، سریع‌ترین دور $fastStr و در ${analytics.stopDecisivenessPercent}٪ دورها شما دکمه «استپ!» را زده‌اید.",
            detailEn = "Average round is ${avgRound}s, fastest round is $fastStrEn, and you triggered STOP! in ${analytics.stopDecisivenessPercent}% of rounds.",
        )

        // 2. Vocabulary uniqueness
        val totalScored = analytics.totalUniqueTenAnswers + analytics.totalSharedFiveAnswers
        if (totalScored > 0) {
            list += BehavioralInsight(
                kind = BehavioralTraitKind.VOCABULARY_STYLE,
                titleFa = "تنوع و یکتایی دایره لغات",
                titleEn = "Vocabulary Uniqueness",
                detailFa = "از ${analytics.totalValidAnswers} پاسخ صحیح، ${analytics.totalUniqueTenAnswers} کلمه ۱۰ امتیازی یکتا (${analytics.uniqueAnswerPercent}٪) و ${analytics.totalSharedFiveAnswers} کلمه مشترک ۵ امتیازی داشته‌اید.",
                detailEn = "Out of ${analytics.totalValidAnswers} valid answers, ${analytics.totalUniqueTenAnswers} were unique 10-pt picks (${analytics.uniqueAnswerPercent}%) and ${analytics.totalSharedFiveAnswers} were shared 5-pt words.",
            )
        }

        // 3. Mode & Variant strength comparison
        if (strongestVariant != null || strongestMode != null) {
            val variantFa = buildString {
                if (strongestVariant != null) {
                    append("قوی‌ترین سبک بازی: «${strongestVariant.titleFa}» (${strongestVariant.strengthPercent}٪ قدرت)")
                    if (weakestVariant != null && weakestVariant.key != strongestVariant.key) {
                        append(" و ضعیف‌ترین سبک: «${weakestVariant.titleFa}» (${weakestVariant.strengthPercent}٪).")
                    } else {
                        append(".")
                    }
                }
                if (strongestMode != null) {
                    if (isNotEmpty()) append(" ")
                    append("بهترین میدان: «${strongestMode.titleFa}» (${strongestMode.strengthPercent}٪)")
                    if (weakestMode != null && weakestMode.key != strongestMode.key) {
                        append(" در مقابل «${weakestMode.titleFa}» (${weakestMode.strengthPercent}٪).")
                    }
                }
            }
            val variantEn = buildString {
                if (strongestVariant != null) {
                    append("Strongest variant: ${strongestVariant.titleEn} (${strongestVariant.strengthPercent}% strength)")
                    if (weakestVariant != null && weakestVariant.key != strongestVariant.key) {
                        append("; weakest: ${weakestVariant.titleEn} (${weakestVariant.strengthPercent}%).")
                    } else {
                        append(".")
                    }
                }
                if (strongestMode != null) {
                    if (isNotEmpty()) append(" ")
                    append("Top mode: ${strongestMode.titleEn} (${strongestMode.strengthPercent}%)")
                    if (weakestMode != null && weakestMode.key != strongestMode.key) {
                        append(" vs ${weakestMode.titleEn} (${weakestMode.strengthPercent}%).")
                    }
                }
            }
            list += BehavioralInsight(
                kind = BehavioralTraitKind.FAVORITE_ARENA,
                titleFa = "تحلیل مودها و سبک‌های بازی",
                titleEn = "Modes & Variants Strength",
                detailFa = variantFa,
                detailEn = variantEn,
            )
        }

        // 4. Category mastery
        if (strongestCategory != null) {
            val bestCat = Category.entries.find { it.id == strongestCategory.categoryId }
            val bestFa = bestCat?.titleFa ?: strongestCategory.categoryId
            val bestEn = bestCat?.title(AppLanguage.ENGLISH) ?: strongestCategory.categoryId
            val weakCat = weakestCategory?.let { wk -> Category.entries.find { it.id == wk.categoryId } }
            val detailFa = if (weakCat != null && weakestCategory.categoryId != strongestCategory.categoryId) {
                "قوی‌ترین دسته‌بندی شما «$bestFa» (${strongestCategory.accuracyPercent}٪ دقت) و کم‌دقت‌ترین بخش «${weakCat.titleFa}» (${weakestCategory.accuracyPercent}٪) است."
            } else {
                "در دسته‌بندی «$bestFa» بالاترین تسلط (${strongestCategory.accuracyPercent}٪ دقت) را دارید."
            }
            val detailEn = if (weakCat != null && weakestCategory.categoryId != strongestCategory.categoryId) {
                "Strongest category: $bestEn (${strongestCategory.accuracyPercent}%). Needs boost: ${weakCat.title(AppLanguage.ENGLISH)} (${weakestCategory.accuracyPercent}%)."
            } else {
                "Highest category mastery in $bestEn (${strongestCategory.accuracyPercent}%)."
            }
            list += BehavioralInsight(
                kind = BehavioralTraitKind.CATEGORY_FOCUS,
                titleFa = "تحلیل بخش‌های ۲۰گانه",
                titleEn = "Category Strengths",
                detailFa = detailFa,
                detailEn = detailEn,
            )
        }

        // 5. Alphabet coaching
        if (strongestLetters.isNotEmpty()) {
            val bestJoined = strongestLetters.joinToString("، ") { "«${it.letter}» (${it.masteryPercent}٪)" }
            val fastFirst = fastestLetters.firstOrNull()
            val fastPartFa = if (fastFirst != null && fastFirst.secondsPerValidWord > 0f) {
                " سریع‌ترین واکنش شما روی حرف «${fastFirst.letter}» (${String.format(java.util.Locale.US, "%.1f", fastFirst.secondsPerValidWord)} ثانیه به ازای هر کلمه) است."
            } else ""
            val weakJoined = weakestLetters.filter { it.masteryPercent < 70 }.joinToString("، ") { "«${it.letter}»" }
            val advicePartFa = when {
                weakJoined.isNotBlank() -> " حروف $weakJoined نیاز به تمرین بیشتری دارند."
                unplayedLettersCount > 0 -> " هنوز $unplayedLettersCount حرف را امتحان نکرده‌اید."
                else -> " تسلط شما در همه ۳۲ حرف چشمگیر است!"
            }

            val bestEn = strongestLetters.joinToString(", ") { "«${it.letter}» (${it.masteryPercent}%)" }
            val fastPartEn = if (fastFirst != null && fastFirst.secondsPerValidWord > 0f) {
                " Fastest letter: «${fastFirst.letter}» (${String.format(java.util.Locale.US, "%.1f", fastFirst.secondsPerValidWord)}s/word)."
            } else ""
            val weakEn = weakestLetters.filter { it.masteryPercent < 70 }.joinToString(", ") { "«${it.letter}»" }
            val advicePartEn = when {
                weakEn.isNotBlank() -> " Practice $weakEn to raise mastery."
                unplayedLettersCount > 0 -> " $unplayedLettersCount letters remain unplayed."
                else -> " Impressive coverage across all 32 letters!"
            }

            list += BehavioralInsight(
                kind = BehavioralTraitKind.LETTER_ADVICE,
                titleFa = "تحلیل تخصصی ۳۲ حرف الفبا",
                titleEn = "32-Letter Mastery Coaching",
                detailFa = "در حروف $bestJoined بیشترین تسلط را دارید.$fastPartFa$advicePartFa",
                detailEn = "Top mastered: $bestEn.$fastPartEn$advicePartEn",
            )
        }

        // 6. Hint & Cheat behavior
        if (analytics.totalHintsUsed > 0 || analytics.totalCheatsUsed > 0) {
            val topHint = mostHintedLetters.firstOrNull()
            val topCheat = mostCheatedLetters.firstOrNull()
            val detailFa = buildString {
                append("در مجموع ${analytics.totalHintsUsed} بار راهنما و ${analytics.totalCheatsUsed} بار تقلب استفاده کرده‌اید.")
                if (topHint != null) append(" بیشترین راهنما روی «${topHint.letter}» (${topHint.count} بار).")
                if (topCheat != null) append(" بیشترین تقلب روی «${topCheat.letter}» (${topCheat.count} بار).")
            }
            val detailEn = buildString {
                append("Used ${analytics.totalHintsUsed} Hints and ${analytics.totalCheatsUsed} Cheats total.")
                if (topHint != null) append(" Top hint letter: «${topHint.letter}» (${topHint.count}x).")
                if (topCheat != null) append(" Top cheat letter: «${topCheat.letter}» (${topCheat.count}x).")
            }
            list += BehavioralInsight(
                kind = BehavioralTraitKind.ASSIST_HABITS,
                titleFa = "عادت استفاده از راهنما و تقلب",
                titleEn = "Hint & Cheat Habits",
                detailFa = detailFa,
                detailEn = detailEn,
            )
        }

        return list
    }
}
