package com.example.model

import kotlin.math.roundToInt

data class LetterPerformanceStat(
    val letter: String,
    val roundsPlayed: Int = 0,
    val roundsWon: Int = 0,
    val validAnswers: Int = 0,
    val categoriesAttempted: Int = 0,
    val totalScore: Int = 0,
    val totalElapsedSeconds: Long = 0L,
    val bestRoundScore: Int = 0,
    val fastestRoundSeconds: Int = 0,
) {
    val accuracyFraction: Float
        get() = if (categoriesAttempted <= 0) 0f else (validAnswers.toFloat() / categoriesAttempted).coerceIn(0f, 1f)

    val accuracyPercent: Int
        get() = (accuracyFraction * 100f).roundToInt().coerceIn(0, 100)

    val winRateFraction: Float
        get() = if (roundsPlayed <= 0) 0f else (roundsWon.toFloat() / roundsPlayed).coerceIn(0f, 1f)

    val masteryPercent: Int
        get() = if (roundsPlayed <= 0) {
            0
        } else {
            ((accuracyFraction * 0.65f + winRateFraction * 0.35f) * 100f).roundToInt().coerceIn(0, 100)
        }

    val avgRoundSeconds: Float
        get() = if (roundsPlayed <= 0 || totalElapsedSeconds <= 0L) 0f else totalElapsedSeconds.toFloat() / roundsPlayed

    val secondsPerValidWord: Float
        get() = if (validAnswers <= 0 || totalElapsedSeconds <= 0L) 0f else totalElapsedSeconds.toFloat() / validAnswers

    val wordsPerMinute: Float
        get() = if (validAnswers <= 0 || totalElapsedSeconds <= 0L) 0f else (validAnswers * 60f) / totalElapsedSeconds
}

data class CategoryPerformanceStat(
    val categoryId: String,
    val attempts: Int = 0,
    val validCount: Int = 0,
    val tenPointCount: Int = 0,
) {
    val accuracyPercent: Int
        get() = if (attempts <= 0) 0 else ((validCount * 100f) / attempts).roundToInt().coerceIn(0, 100)
}

data class ModePerformanceStat(
    val key: String,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val roundsPlayed: Int = 0,
    val validAnswers: Int = 0,
    val categoriesAttempted: Int = 0,
    val totalScore: Int = 0,
    val totalElapsedSeconds: Long = 0L,
) {
    val winRatePercent: Int
        get() = if (matchesPlayed <= 0) {
            0
        } else {
            ((matchesWon * 100f) / matchesPlayed).roundToInt().coerceIn(0, 100)
        }

    val accuracyPercent: Int
        get() = if (categoriesAttempted <= 0) {
            0
        } else {
            ((validAnswers * 100f) / categoriesAttempted).roundToInt().coerceIn(0, 100)
        }

    val avgRoundScore: Float
        get() = if (roundsPlayed <= 0) 0f else totalScore.toFloat() / roundsPlayed

    val strengthPercent: Int
        get() = when {
            roundsPlayed <= 0 && matchesPlayed <= 0 -> 0
            matchesPlayed > 0 && categoriesAttempted > 0 ->
                (winRatePercent * 0.45f + accuracyPercent * 0.55f).roundToInt().coerceIn(0, 100)
            categoriesAttempted > 0 -> accuracyPercent
            else -> winRatePercent
        }
}

data class WordFrequencyStat(
    val key: String,
    val categoryId: String,
    val displayWord: String,
    val count: Int = 0,
)

data class PlayerAnalyticsState(
    val totalRoundsPlayed: Int = 0,
    val totalMatchDurationSeconds: Long = 0L,
    val totalRoundDurationSeconds: Long = 0L,
    val fastestRoundSeconds: Int = 0,
    val slowestRoundSeconds: Int = 0,
    val stopButtonPresses: Int = 0,
    val timedOutRounds: Int = 0,
    val totalValidAnswers: Int = 0,
    val totalCategoriesAttempted: Int = 0,
    val totalUniqueTenAnswers: Int = 0,
    val totalSharedFiveAnswers: Int = 0,
    val totalHintsUsed: Int = 0,
    val totalCheatsUsed: Int = 0,
    val gamesByMode: Map<String, Int> = emptyMap(),
    val gamesByVariant: Map<String, Int> = emptyMap(),
    val letterStats: Map<String, LetterPerformanceStat> = emptyMap(),
    val categoryStats: Map<String, CategoryPerformanceStat> = emptyMap(),
    val modeStats: Map<String, ModePerformanceStat> = emptyMap(),
    val variantStats: Map<String, ModePerformanceStat> = emptyMap(),
    val hintsByLetter: Map<String, Int> = emptyMap(),
    val cheatsByLetter: Map<String, Int> = emptyMap(),
    val wordUsageCounts: Map<String, WordFrequencyStat> = emptyMap(),
) {
    val overallAccuracyPercent: Int
        get() = if (totalCategoriesAttempted <= 0) {
            0
        } else {
            ((totalValidAnswers * 100f) / totalCategoriesAttempted).roundToInt().coerceIn(0, 100)
        }

    val uniqueAnswerPercent: Int
        get() {
            val totalScored = totalUniqueTenAnswers + totalSharedFiveAnswers
            return if (totalScored <= 0) 0 else ((totalUniqueTenAnswers * 100f) / totalScored).roundToInt().coerceIn(0, 100)
        }

    val avgRoundDurationSeconds: Float
        get() = if (totalRoundsPlayed <= 0 || totalRoundDurationSeconds <= 0L) {
            0f
        } else {
            totalRoundDurationSeconds.toFloat() / totalRoundsPlayed
        }

    val wordsPerMinute: Float
        get() = if (totalValidAnswers <= 0 || totalRoundDurationSeconds <= 0L) {
            0f
        } else {
            (totalValidAnswers * 60f) / totalRoundDurationSeconds
        }

    val stopDecisivenessPercent: Int
        get() = if (totalRoundsPlayed <= 0) {
            0
        } else {
            ((stopButtonPresses * 100f) / totalRoundsPlayed).roundToInt().coerceIn(0, 100)
        }

    /**
     * Pure-Kotlin line-delimited persistence encoding (safe in both Android runtime and offline JVM tests).
     */
    fun encode(): String = buildString {
        appendLine(
            "meta|$totalRoundsPlayed|$totalMatchDurationSeconds|$totalRoundDurationSeconds|" +
                "$fastestRoundSeconds|$slowestRoundSeconds|$stopButtonPresses|$timedOutRounds|" +
                "$totalValidAnswers|$totalCategoriesAttempted|$totalUniqueTenAnswers|$totalSharedFiveAnswers|" +
                "$totalHintsUsed|$totalCheatsUsed"
        )
        gamesByMode.forEach { (k, v) ->
            if (k.isNotBlank() && v > 0) appendLine("mode|${k.replace("|", "_")}|$v")
        }
        gamesByVariant.forEach { (k, v) ->
            if (k.isNotBlank() && v > 0) appendLine("variant|${k.replace("|", "_")}|$v")
        }
        letterStats.values.forEach { stat ->
            if (stat.letter.isNotBlank() && stat.roundsPlayed > 0) {
                appendLine(
                    "letter|${stat.letter}|${stat.roundsPlayed}|${stat.roundsWon}|${stat.validAnswers}|" +
                        "${stat.categoriesAttempted}|${stat.totalScore}|${stat.totalElapsedSeconds}|" +
                        "${stat.bestRoundScore}|${stat.fastestRoundSeconds}"
                )
            }
        }
        categoryStats.values.forEach { stat ->
            if (stat.categoryId.isNotBlank() && stat.attempts > 0) {
                appendLine(
                    "cat|${stat.categoryId.replace("|", "_")}|${stat.attempts}|${stat.validCount}|${stat.tenPointCount}"
                )
            }
        }
        modeStats.values.forEach { stat ->
            if (stat.key.isNotBlank() && (stat.roundsPlayed > 0 || stat.matchesPlayed > 0)) {
                appendLine(
                    "mstat|${stat.key.replace("|", "_")}|${stat.matchesPlayed}|${stat.matchesWon}|" +
                        "${stat.roundsPlayed}|${stat.validAnswers}|${stat.categoriesAttempted}|" +
                        "${stat.totalScore}|${stat.totalElapsedSeconds}"
                )
            }
        }
        variantStats.values.forEach { stat ->
            if (stat.key.isNotBlank() && (stat.roundsPlayed > 0 || stat.matchesPlayed > 0)) {
                appendLine(
                    "vstat|${stat.key.replace("|", "_")}|${stat.matchesPlayed}|${stat.matchesWon}|" +
                        "${stat.roundsPlayed}|${stat.validAnswers}|${stat.categoriesAttempted}|" +
                        "${stat.totalScore}|${stat.totalElapsedSeconds}"
                )
            }
        }
        hintsByLetter.forEach { (letter, count) ->
            if (letter.isNotBlank() && count > 0) {
                appendLine("hlet|${letter.replace("|", "")}|$count")
            }
        }
        cheatsByLetter.forEach { (letter, count) ->
            if (letter.isNotBlank() && count > 0) {
                appendLine("clet|${letter.replace("|", "")}|$count")
            }
        }
        wordUsageCounts.values
            .filter { it.count > 0 && it.displayWord.isNotBlank() }
            .sortedByDescending { it.count }
            .take(MAX_TRACKED_WORDS)
            .forEach { entry ->
                val safeKey = entry.key.replace("|", "_")
                val safeCat = entry.categoryId.replace("|", "_")
                val safeWord = entry.displayWord.replace("|", " ").replace("\n", " ").trim()
                if (safeWord.isNotBlank()) {
                    appendLine("word|$safeKey|$safeCat|$safeWord|${entry.count}")
                }
            }
    }

    companion object {
        const val MAX_TRACKED_WORDS = 400

        fun decode(raw: String?): PlayerAnalyticsState {
            if (raw.isNullOrBlank()) return PlayerAnalyticsState()
            var totalRoundsPlayed = 0
            var totalMatchDurationSeconds = 0L
            var totalRoundDurationSeconds = 0L
            var fastestRoundSeconds = 0
            var slowestRoundSeconds = 0
            var stopButtonPresses = 0
            var timedOutRounds = 0
            var totalValidAnswers = 0
            var totalCategoriesAttempted = 0
            var totalUniqueTenAnswers = 0
            var totalSharedFiveAnswers = 0
            var totalHintsUsed = 0
            var totalCheatsUsed = 0
            val modes = mutableMapOf<String, Int>()
            val variants = mutableMapOf<String, Int>()
            val letters = mutableMapOf<String, LetterPerformanceStat>()
            val categories = mutableMapOf<String, CategoryPerformanceStat>()
            val modeStatsMap = mutableMapOf<String, ModePerformanceStat>()
            val variantStatsMap = mutableMapOf<String, ModePerformanceStat>()
            val hintLetters = mutableMapOf<String, Int>()
            val cheatLetters = mutableMapOf<String, Int>()
            val wordsMap = mutableMapOf<String, WordFrequencyStat>()

            raw.lineSequence().forEach { line ->
                if (line.isBlank()) return@forEach
                val parts = line.split('|')
                when (parts.firstOrNull()) {
                    "meta" -> if (parts.size >= 12) {
                        totalRoundsPlayed = parts[1].toIntOrNull() ?: 0
                        totalMatchDurationSeconds = parts[2].toLongOrNull() ?: 0L
                        totalRoundDurationSeconds = parts[3].toLongOrNull() ?: 0L
                        fastestRoundSeconds = parts[4].toIntOrNull() ?: 0
                        slowestRoundSeconds = parts[5].toIntOrNull() ?: 0
                        stopButtonPresses = parts[6].toIntOrNull() ?: 0
                        timedOutRounds = parts[7].toIntOrNull() ?: 0
                        totalValidAnswers = parts[8].toIntOrNull() ?: 0
                        totalCategoriesAttempted = parts[9].toIntOrNull() ?: 0
                        totalUniqueTenAnswers = parts[10].toIntOrNull() ?: 0
                        totalSharedFiveAnswers = parts[11].toIntOrNull() ?: 0
                        if (parts.size >= 14) {
                            totalHintsUsed = parts[12].toIntOrNull() ?: 0
                            totalCheatsUsed = parts[13].toIntOrNull() ?: 0
                        }
                    }
                    "mode" -> if (parts.size >= 3) {
                        val key = parts[1]
                        val count = parts[2].toIntOrNull() ?: 0
                        if (key.isNotBlank() && count > 0) modes[key] = count
                    }
                    "variant" -> if (parts.size >= 3) {
                        val key = parts[1]
                        val count = parts[2].toIntOrNull() ?: 0
                        if (key.isNotBlank() && count > 0) variants[key] = count
                    }
                    "letter" -> if (parts.size >= 10) {
                        val letter = parts[1]
                        if (letter.isNotBlank()) {
                            letters[letter] = LetterPerformanceStat(
                                letter = letter,
                                roundsPlayed = parts[2].toIntOrNull() ?: 0,
                                roundsWon = parts[3].toIntOrNull() ?: 0,
                                validAnswers = parts[4].toIntOrNull() ?: 0,
                                categoriesAttempted = parts[5].toIntOrNull() ?: 0,
                                totalScore = parts[6].toIntOrNull() ?: 0,
                                totalElapsedSeconds = parts[7].toLongOrNull() ?: 0L,
                                bestRoundScore = parts[8].toIntOrNull() ?: 0,
                                fastestRoundSeconds = parts[9].toIntOrNull() ?: 0,
                            )
                        }
                    }
                    "cat" -> if (parts.size >= 5) {
                        val catId = parts[1]
                        if (catId.isNotBlank()) {
                            categories[catId] = CategoryPerformanceStat(
                                categoryId = catId,
                                attempts = parts[2].toIntOrNull() ?: 0,
                                validCount = parts[3].toIntOrNull() ?: 0,
                                tenPointCount = parts[4].toIntOrNull() ?: 0,
                            )
                        }
                    }
                    "mstat" -> if (parts.size >= 9) {
                        val key = parts[1]
                        if (key.isNotBlank()) {
                            modeStatsMap[key] = ModePerformanceStat(
                                key = key,
                                matchesPlayed = parts[2].toIntOrNull() ?: 0,
                                matchesWon = parts[3].toIntOrNull() ?: 0,
                                roundsPlayed = parts[4].toIntOrNull() ?: 0,
                                validAnswers = parts[5].toIntOrNull() ?: 0,
                                categoriesAttempted = parts[6].toIntOrNull() ?: 0,
                                totalScore = parts[7].toIntOrNull() ?: 0,
                                totalElapsedSeconds = parts[8].toLongOrNull() ?: 0L,
                            )
                        }
                    }
                    "vstat" -> if (parts.size >= 9) {
                        val key = parts[1]
                        if (key.isNotBlank()) {
                            variantStatsMap[key] = ModePerformanceStat(
                                key = key,
                                matchesPlayed = parts[2].toIntOrNull() ?: 0,
                                matchesWon = parts[3].toIntOrNull() ?: 0,
                                roundsPlayed = parts[4].toIntOrNull() ?: 0,
                                validAnswers = parts[5].toIntOrNull() ?: 0,
                                categoriesAttempted = parts[6].toIntOrNull() ?: 0,
                                totalScore = parts[7].toIntOrNull() ?: 0,
                                totalElapsedSeconds = parts[8].toLongOrNull() ?: 0L,
                            )
                        }
                    }
                    "hlet" -> if (parts.size >= 3) {
                        val letter = parts[1]
                        val count = parts[2].toIntOrNull() ?: 0
                        if (letter.isNotBlank() && count > 0) hintLetters[letter] = count
                    }
                    "clet" -> if (parts.size >= 3) {
                        val letter = parts[1]
                        val count = parts[2].toIntOrNull() ?: 0
                        if (letter.isNotBlank() && count > 0) cheatLetters[letter] = count
                    }
                    "word" -> if (parts.size >= 5) {
                        val key = parts[1]
                        val catId = parts[2]
                        val display = parts[3]
                        val count = parts[4].toIntOrNull() ?: 0
                        if (key.isNotBlank() && catId.isNotBlank() && display.isNotBlank() && count > 0) {
                            wordsMap[key] = WordFrequencyStat(
                                key = key,
                                categoryId = catId,
                                displayWord = display,
                                count = count,
                            )
                        }
                    }
                }
            }

            return PlayerAnalyticsState(
                totalRoundsPlayed = totalRoundsPlayed,
                totalMatchDurationSeconds = totalMatchDurationSeconds,
                totalRoundDurationSeconds = totalRoundDurationSeconds,
                fastestRoundSeconds = fastestRoundSeconds,
                slowestRoundSeconds = slowestRoundSeconds,
                stopButtonPresses = stopButtonPresses,
                timedOutRounds = timedOutRounds,
                totalValidAnswers = totalValidAnswers,
                totalCategoriesAttempted = totalCategoriesAttempted,
                totalUniqueTenAnswers = totalUniqueTenAnswers,
                totalSharedFiveAnswers = totalSharedFiveAnswers,
                totalHintsUsed = totalHintsUsed,
                totalCheatsUsed = totalCheatsUsed,
                gamesByMode = modes,
                gamesByVariant = variants,
                letterStats = letters,
                categoryStats = categories,
                modeStats = modeStatsMap,
                variantStats = variantStatsMap,
                hintsByLetter = hintLetters,
                cheatsByLetter = cheatLetters,
                wordUsageCounts = wordsMap,
            )
        }
    }
}

enum class PlayerReportGrade(
    val code: String,
    val titleFa: String,
    val titleEn: String,
) {
    S_PLUS("S+", "نابغه افسانه‌ای واژگان", "Legendary Word Grandmaster"),
    A_PLUS("A+", "استاد تیزهوش و چیره‌دست", "Elite Rapid Wordsmith"),
    A("A", "قهرمان مسلط و دقیق", "Master Word Tactician"),
    B_PLUS("B+", "رقیب پرامید و چابک", "Agile Rising Contender"),
    B("B", "بازیکن متعادل و منظم", "Steady All-Rounder"),
    C("C", "در مسیر رشد و تمرین", "Developing Explorer"),
    D("D", "تازه‌وارد میدان مسابقه", "Fresh Challenger"),
}

enum class BehavioralTraitKind {
    SPEED_STYLE,
    VOCABULARY_STYLE,
    FAVORITE_ARENA,
    CATEGORY_FOCUS,
    LETTER_ADVICE,
    ASSIST_HABITS,
}

data class BehavioralInsight(
    val kind: BehavioralTraitKind,
    val titleFa: String,
    val titleEn: String,
    val detailFa: String,
    val detailEn: String,
)

data class LetterReportRow(
    val letter: String,
    val stat: LetterPerformanceStat,
    val masteryPercent: Int,
    val avgRoundSeconds: Float,
    val secondsPerValidWord: Float,
    val wordsPerMinute: Float,
) {
    val isPlayed: Boolean get() = stat.roundsPlayed > 0
}

data class ModeReportRow(
    val key: String,
    val titleFa: String,
    val titleEn: String,
    val stat: ModePerformanceStat,
    val strengthPercent: Int,
) {
    val isPlayed: Boolean get() = stat.roundsPlayed > 0 || stat.matchesPlayed > 0
}

data class LetterAssistRank(
    val letter: String,
    val count: Int,
)

data class PlayerReportSummary(
    val grade: PlayerReportGrade,
    val overallIndex: Int,
    val totalMatches: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val winRatePercent: Int,
    val drawRatePercent: Int,
    val lossRatePercent: Int,
    val avgMatchDurationSeconds: Float,
    val avgRoundDurationSeconds: Float,
    val fastestRoundSeconds: Int,
    val slowestRoundSeconds: Int,
    val wordsPerMinute: Float,
    val stopDecisivenessPercent: Int,
    val overallAccuracyPercent: Int,
    val uniqueAnswerPercent: Int,
    val coveredLettersCount: Int,
    val avgMasteryAcrossAll32: Int,
    val allLettersReport: List<LetterReportRow>,
    val strongestLetters: List<LetterReportRow>,
    val fastestLetters: List<LetterReportRow>,
    val weakestLetters: List<LetterReportRow>,
    val strongestCategory: CategoryPerformanceStat?,
    val weakestCategory: CategoryPerformanceStat?,
    val favoriteModeName: String?,
    val favoriteVariantName: String?,
    val modeReports: List<ModeReportRow> = emptyList(),
    val strongestMode: ModeReportRow? = null,
    val weakestMode: ModeReportRow? = null,
    val variantReports: List<ModeReportRow> = emptyList(),
    val strongestVariant: ModeReportRow? = null,
    val weakestVariant: ModeReportRow? = null,
    val totalHintsUsed: Int = 0,
    val totalCheatsUsed: Int = 0,
    val mostHintedLetters: List<LetterAssistRank> = emptyList(),
    val leastHintedLetters: List<LetterAssistRank> = emptyList(),
    val mostCheatedLetters: List<LetterAssistRank> = emptyList(),
    val leastCheatedLetters: List<LetterAssistRank> = emptyList(),
    val topRepeatedWords: List<WordFrequencyStat> = emptyList(),
    val personaTitleFa: String,
    val personaTitleEn: String,
    val personaSummaryFa: String,
    val personaSummaryEn: String,
    val insights: List<BehavioralInsight>,
)
