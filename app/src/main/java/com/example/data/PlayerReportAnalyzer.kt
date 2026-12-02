package com.example.data

import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.BehavioralInsight
import com.example.model.BehavioralTraitKind
import com.example.model.Category
import com.example.model.CategoryPerformanceStat
import com.example.model.GameMode
import com.example.model.GameVariant
import com.example.model.LetterPerformanceStat
import com.example.model.LetterReportRow
import com.example.model.PERSIAN_ALPHABET
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportGrade
import com.example.model.PlayerReportSummary
import com.example.model.RoundResult
import com.example.ui.localization.title
import kotlin.math.roundToInt

object PlayerReportAnalyzer {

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
        evals.forEach { eval ->
            val catId = eval.category.id
            val prev = updatedCatStats[catId] ?: CategoryPerformanceStat(categoryId = catId)
            updatedCatStats[catId] = prev.copy(
                attempts = prev.attempts + 1,
                validCount = prev.validCount + if (eval.isPlayerValid) 1 else 0,
                tenPointCount = prev.tenPointCount + if (eval.isPlayerValid && eval.playerScore >= 10) 1 else 0,
            )
        }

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
        )
    }

    fun applyMatchMetrics(
        current: PlayerAnalyticsState,
        matchElapsedSeconds: Int,
        gameMode: GameMode,
        gameVariant: GameVariant,
    ): PlayerAnalyticsState {
        val nextModes = current.gamesByMode.toMutableMap()
        nextModes[gameMode.name] = (nextModes[gameMode.name] ?: 0) + 1

        val nextVariants = current.gamesByVariant.toMutableMap()
        nextVariants[gameVariant.name] = (nextVariants[gameVariant.name] ?: 0) + 1

        return current.copy(
            totalMatchDurationSeconds = current.totalMatchDurationSeconds + matchElapsedSeconds.coerceAtLeast(0),
            gamesByMode = nextModes,
            gamesByVariant = nextVariants,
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
            favoriteModeEntry = favoriteModeEntry,
            favoriteVariantEntry = favoriteVariantEntry,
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
                summaryFa = "هنوز دوری ثبت نشده است. با انجام اولین مسابقه، سبک بازی، سرعت پاسخگویی و درصد مهارت شما در تمام ۳۲ حرف در اینجا رسم می‌شود.",
                summaryEn = "No rounds recorded yet. Play your first match to unlock speed telemetry, 32-letter mastery, and behavioral insights.",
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
        favoriteModeEntry: String?,
        favoriteVariantEntry: String?,
    ): List<BehavioralInsight> {
        if (analytics.totalRoundsPlayed == 0 && stats.totalGamesPlayed == 0) return emptyList()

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

        // 3. Favorite arena & variant
        if (favoriteModeEntry != null || favoriteVariantEntry != null) {
            val modeFa = GameMode.entries.find { it.name == favoriteModeEntry }?.titleFa ?: "هوش مصنوعی"
            val modeEn = when (favoriteModeEntry) {
                GameMode.LOCAL_NETWORK.name -> "Local Network"
                GameMode.ONLINE.name -> "Cloud Online"
                else -> "Solo AI"
            }
            val variantObj = GameVariant.entries.find { it.name == favoriteVariantEntry }
            val variantFa = variantObj?.titleFa ?: GameVariant.CLASSIC.titleFa
            val variantEn = variantObj?.titleEn ?: GameVariant.CLASSIC.titleEn
            list += BehavioralInsight(
                kind = BehavioralTraitKind.FAVORITE_ARENA,
                titleFa = "میدان و سبک محبوب شما",
                titleEn = "Preferred Mode & Variant",
                detailFa = "بیشترین فعالیت در بخش «$modeFa» و سبک «$variantFa» ثبت شده است.",
                detailEn = "Most active in $modeEn using the $variantEn variant.",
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

        return list
    }
}
