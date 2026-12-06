package com.example.ai

import com.example.data.VariantTextHelper
import com.example.model.AiProvider
import com.example.model.AiResponseStyle
import com.example.model.AiSpeechTone
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.ChangelogBatch
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.LetterReportRow
import com.example.model.PersianHumorAndPersonaEngine
import com.example.model.PersonaProfile
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerGender
import com.example.model.PlayerReportSummary
import com.example.model.ReleaseHistoryCatalog
import com.example.ai.AiJsonCodec.arr
import com.example.ai.AiJsonCodec.optBoolean
import com.example.ai.AiJsonCodec.optString
import com.example.ui.localization.title

internal object AiPromptBuilder {

    fun styleInstruction(style: AiResponseStyle): String {
        return "\nResponse Style Preference: ${style.promptInstruction}"
    }

    fun toneInstruction(tone: AiSpeechTone): String {
        return "\nAI Persona & Speech Tone (MANDATORY — adopt this exact voice in notes, tips, commentary, and summaries): ${tone.promptInstruction}"
    }

    fun styleAndToneInstruction(aiSettings: GameSettings): String {
        return styleInstruction(aiSettings.aiResponseStyle) + toneInstruction(aiSettings.aiSpeechTone)
    }

    private fun promptLanguageInstruction(language: AppLanguage): String = when (language) {
        AppLanguage.PERSIAN -> "Persian (Farsi)"
        AppLanguage.PERSIAN_SLANG -> "Humorous, playful, colloquial Iranian Persian (فارسی محاوره‌ای، خودمونی و خنده‌دار با لحن صمیمی و باحال)"
        AppLanguage.ENGLISH -> "English"
    }

    fun disabledErrorResult(provider: AiProvider, language: AppLanguage): IllegalStateException {
        val brandEn = provider.shortEn
        return IllegalStateException(
            when (language) {
                AppLanguage.PERSIAN ->
                    "هوش مصنوعی در تنظیمات برنامه غیرفعال است. از بخش «تنظیمات ← هوش مصنوعی» آن را روشن کنید."
                AppLanguage.PERSIAN_SLANG ->
                    "هوش مصنوعی تو تنظیمات خاموشه رفیق! برو «تنظیمات ← هوش مصنوعی» روشنش کن تا کمکت کنه!"
                AppLanguage.ENGLISH ->
                    "$brandEn AI is turned off in Settings. Enable it under Settings → AI Studio."
            }
        )
    }

    fun dialogueAddressingNote(
        stats: AppStats,
        language: AppLanguage = AppLanguage.PERSIAN,
    ): String {
        val persona = PersonaProfile(
            playerName = stats.playerName,
            gender = stats.gender,
            ageYears = stats.effectiveAgeYears,
        )
        // If neither gender nor age is set, keep prompts completely unchanged!
        if (!persona.hasDemographics) return ""

        val vocativeHint = PersianHumorAndPersonaEngine.vocative(persona, language).orEmpty()
        val parts = buildList {
            persona.cleanName?.let { add("name=$it") }
            when (stats.gender) {
                PlayerGender.MALE -> add("gender=Male")
                PlayerGender.FEMALE -> add("gender=Female")
                PlayerGender.UNSPECIFIED -> Unit
            }
            stats.effectiveAgeYears?.let { age ->
                add("age=$age years (bracket=${persona.ageBracket.name})")
            }
            if (vocativeHint.isNotBlank()) {
                add("preferred_addressing=\"$vocativeHint\"")
            }
        }
        return "\nConversational dialogue personalization ONLY (do NOT alter game rules or scoring): ${parts.joinToString(", ")}. Adapt humor and tone naturally to this age and gender."
    }

    fun buildWordFinderPrompt(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
        val categories = if (categoryFilter != null) {
            listOf(categoryFilter)
        } else {
            listOf(
                Category.BOY_NAME,
                Category.GIRL_NAME,
                Category.CITY,
                Category.COUNTRY,
                Category.ANIMAL,
                Category.FOOD,
                Category.JOB,
                Category.CELEBRITY,
            )
        }
        val categoriesPrompt = categories.joinToString("\n") { cat ->
            "- id=\"${cat.id}\", titleFa=\"${cat.titleFa}\", titleEn=\"${cat.title(AppLanguage.ENGLISH)}\""
        }

        val scriptInstruction = when (scriptModeLabel) {
            "ENGLISH" -> "Provide genuine English words starting with English letter '$englishLetter' (mapped from Persian letter '$targetLetter')."
            "FINGLISH" -> "Provide genuine Persian Esm Famil words starting with '$targetLetter' written in Latin Finglish transliteration (e.g. Sib, Sara, Shiraz)."
            else -> "Provide genuine Persian words starting with the Persian letter '$targetLetter' (treat 'آ' and 'ا' equivalently if targetLetter is 'ا')."
        }

        return """
            You are an expert Iranian Esm Famil (اسم فامیل) word coach.
            $scriptInstruction
            Language for notes, strategyTip, and categoryTitle: $langLabel.
            Prefer creative, real, uncommon words that score 10 points (unlikely to be guessed by opponents).
            Only return real, verifiable names/nouns/places.${styleAndToneInstruction(aiSettings)}
            Categories:
            $categoriesPrompt
        """.trimIndent()
    }

    fun parseWordFinderResponse(
        rawJson: String,
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        brandEn: String,
    ): Result<GeminiWordFinderUiState.Success> {
        val cleaned = stripCodeFences(rawJson)
        val json = AiJsonCodec.parseObject(cleaned)
        val strategyTip = json.optString("strategyTip").trim()
        val arr = json.arr("suggestions")
        val parsed = buildList {
            if (arr != null) {
                for (rawItem in arr) {
                    @Suppress("UNCHECKED_CAST")
                    val item = rawItem as? Map<String, Any?> ?: continue
                    val word = item.optString("word").trim()
                    if (word.isBlank()) continue
                    val catId = item.optString("categoryId", categoryFilter?.id ?: "").trim()
                    val catTitle = item.optString("categoryTitle").trim()
                    val note = item.optString("note").trim()
                    add(
                        GeminiWordSuggestion(
                            categoryId = catId,
                            categoryTitle = catTitle,
                            word = word,
                            note = note,
                        )
                    )
                }
            }
        }
        return if (parsed.isEmpty()) {
            Result.failure(IllegalStateException("No word suggestions were returned by $brandEn."))
        } else {
            Result.success(
                GeminiWordFinderUiState.Success(
                    targetLetter = targetLetter,
                    scriptLabel = scriptModeLabel,
                    suggestions = parsed.take(8),
                    strategyTip = strategyTip,
                )
            )
        }
    }

    fun buildLetterCoachPrompt(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
        val catDesc = categoryFilter?.let { "${it.titleFa} (${it.title(AppLanguage.ENGLISH)})" } ?: "general categories"
        val letterInfo = if (scriptModeLabel == "ENGLISH") {
            "English letter '$englishLetter' (mapped from '$targetLetter')"
        } else {
            "Persian letter '$targetLetter' (mode: $scriptModeLabel)"
        }
        return """
            In $langLabel, give 3 concise, high-value tips for winning an Esm Famil (اسم فامیل) round on $letterInfo focused on $catDesc.
            Use clean short bullet lines without markdown headings.${styleAndToneInstruction(aiSettings)}
        """.trimIndent()
    }

    fun buildReportCardCoachPrompt(
        stats: AppStats,
        analytics: PlayerAnalyticsState,
        report: PlayerReportSummary,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val strongLetters = report.allLettersReport
            .filter { it.isPlayed }
            .sortedByDescending { it.masteryPercent }
            .take(3)
            .joinToString(", ") { "${it.letter}(${it.masteryPercent}%)" }
            .ifBlank { "none yet" }
        val weakLetters = report.allLettersReport
            .sortedWith(compareBy<LetterReportRow> { it.masteryPercent }.thenBy { it.stat.roundsPlayed })
            .take(4)
            .joinToString(", ") { "${it.letter}(${it.masteryPercent}%)" }
        val modeSummary = buildString {
            report.strongestVariant?.let { append("Strongest variant=${it.titleEn}(${it.strengthPercent}%)") }
            report.weakestVariant?.let { append(", Weakest variant=${it.titleEn}(${it.strengthPercent}%)") }
            report.strongestMode?.let { append(", Best mode=${it.titleEn}(${it.strengthPercent}%)") }
        }.ifBlank { "no modes yet" }
        val topWordsStr = report.topRepeatedWords.take(5).joinToString(", ") { w ->
            val catName = Category.entries.find { it.id == w.categoryId }?.titleFa ?: w.categoryId
            "${w.displayWord}[$catName]=${w.count}x"
        }.ifBlank { "none yet" }
        val topHintLetters = report.mostHintedLetters.take(3).joinToString(",") { "${it.letter}(${it.count})" }.ifBlank { "none" }
        val topCheatLetters = report.mostCheatedLetters.take(3).joinToString(",") { "${it.letter}(${it.count})" }.ifBlank { "none" }

        return """
            You are an encouraging, sharp personal Esm Famil (اسم فامیل) coach analyzing a player's Report Card.
            Respond strictly in $langLabel without markdown hashtags or tables so it reads aloud smoothly.${styleAndToneInstruction(aiSettings)}${dialogueAddressingNote(stats, language)}
            Player Data:
            - Grade: ${report.grade.code} (${report.overallIndex}/100)
            - Playstyle: ${report.personaTitleEn}
            - Record: ${report.totalMatches} matches | ${report.wins} wins (${report.winRatePercent}%), ${report.draws} draws, ${report.losses} losses
            - Timing: avg match ${report.avgMatchDurationSeconds.toInt()}s, avg round ${report.avgRoundDurationSeconds.toInt()}s, speed ${"%.1f".format(report.wordsPerMinute)} words/min, STOP ratio ${report.stopDecisivenessPercent}%
            - Rounds played: ${analytics.totalRoundsPlayed}, High score: ${stats.highScore}, Win streak best: ${stats.bestWinStreak}
            - Modes & Variants: $modeSummary
            - Assists: Hints=${report.totalHintsUsed} (most on: $topHintLetters), Cheats=${report.totalCheatsUsed} (most on: $topCheatLetters)
            - Most repeated words: $topWordsStr
            - Covered Persian letters: ${report.coveredLettersCount}/32 (avg mastery ${report.avgMasteryAcrossAll32}%)
            - Strongest letters: $strongLetters
            - Weakest/unplayed letters: $weakLetters
        """.trimIndent()
    }

    fun buildAboutFeaturesSummaryPrompt(
        providerBrandEn: String,
        language: AppLanguage,
        stats: AppStats,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        return """
            You are $providerBrandEn AI inside the About screen of Esm Famil Notebook (دفترچه اسم فامیل).
            Respond strictly in $langLabel in natural plain text without markdown headings or bullet asterisks summarizing these 16 app capabilities clearly:${styleAndToneInstruction(aiSettings)}
            20 categories, 32 Persian letters, 7 game variants (Classic, Hybrid, Challenger dual mandatory letters, Turbo 60s, Reverse, Finglish, English), Solo 3-tier AI, 12-player Wi-Fi/Bluetooth LAN, Cloud Online rooms with referee selection, Gemini & ChatGPT AI referee/coach/guide/advisor/solo companion + customizable AI settings + VPN status check + TTS Read Aloud, Pro 32-letter & Mode Report Card + Top 10 words, Gold Coins economy, Daily 10-Coffee Energy bar, 100 Achievements & Google Play Games sync, 3D/Game Hero avatars + Google profile, 20+ music & 8 SFX packs, Studio personalization & custom fonts, Daily Global Challenge, and offline DataStore + APK/XAPK/AAB export.${dialogueAddressingNote(stats, language)}
        """.trimIndent()
    }

    fun buildAboutChangelogSummaryPrompt(
        language: AppLanguage,
        stats: AppStats,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val cadence = ReleaseHistoryCatalog.computeCadenceStats()
        val entries = ReleaseHistoryCatalog.entries
        val firstDate = entries.first().localizedDate(language)
        val lastDate = entries.last().localizedDate(language)
        val digest = entries.joinToString("\n") { e ->
            val dt = e.localizedDate(language)
            "v${e.version} ($dt): ${if (language.isPersian) e.titleFa else e.titleEn} - ${if (language.isPersian) e.summaryFa else e.summaryEn}"
        }
        return """
            Summarize the rapid ${cadence.activeDaysCount}-day evolution of Esm Famil Notebook from version 1 ($firstDate) to version ${entries.last().version} ($lastDate) strictly in $langLabel without markdown headings.${styleAndToneInstruction(aiSettings)}
            Use the exact ${if (language.isPersian) "Solar Hijri / شمسی" else "Gregorian"} dates shown below (all updates happened across these ${cadence.activeDaysCount} active days).${dialogueAddressingNote(stats, language)}
            Full changelog:
            $digest
        """.trimIndent()
    }

    fun buildAboutChangelogBatchSummaryPrompt(
        batch: ChangelogBatch,
        language: AppLanguage,
        stats: AppStats,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val chronologicalEntries = batch.entries.sortedBy { it.version }
        val firstDate = chronologicalEntries.firstOrNull()?.localizedDate(language).orEmpty()
        val lastDate = chronologicalEntries.lastOrNull()?.localizedDate(language).orEmpty()
        val digest = chronologicalEntries.joinToString("\n") { e ->
            val dt = e.localizedDate(language)
            "v${e.version} ($dt): ${if (language.isPersian) e.titleFa else e.titleEn} — ${if (language.isPersian) e.summaryFa else e.summaryEn}"
        }
        return """
            You are an expert product storyteller inside Esm Famil Notebook (دفترچه اسم فامیل).
            Explain and summarize builds v${batch.startVersion} through v${batch.endVersion} ($firstDate to $lastDate) in $langLabel with rich, clear, meaningful prose (no markdown headings or bullet asterisks).${styleAndToneInstruction(aiSettings)}
            Highlight how these ${chronologicalEntries.size} updates fit together, what major capabilities were unlocked for players, and why this milestone mattered in the app's evolution.${dialogueAddressingNote(stats, language)}
            Builds in this group:
            $digest
        """.trimIndent()
    }

    fun buildAboutNextVersionPredictionPrompt(
        providerBrandEn: String,
        language: AppLanguage,
        stats: AppStats,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val cadence = ReleaseHistoryCatalog.computeCadenceStats()
        val recentLog = ReleaseHistoryCatalog.entries.takeLast(6).joinToString("\n") { e ->
            "- v${e.version}: Solar=${e.localizedDate(AppLanguage.PERSIAN)} | Gregorian=${e.releaseGregorianDate} (${e.titleFa})"
        }
        return """
            You are $providerBrandEn AI forecasting the next version (v${cadence.latestVersion + 1}) of Esm Famil Notebook based strictly on the real ${cadence.activeDaysCount}-day release timeline.
            Respond strictly in $langLabel in concise plain text without markdown headings.${styleAndToneInstruction(aiSettings)}
            Explicitly cite:
            1. The real development pace: ${cadence.latestVersion} versions built across ${cadence.activeDaysCount} consecutive days (~${"%.1f".format(cadence.avgUpdatesPerDay)} updates/day, averaging roughly once every ${"%.1f".format(cadence.avgHoursBetweenUpdates)} hours).
            2. The latest released version (v${cadence.latestVersion} on ${if (language.isPersian) cadence.latestDateFa else cadence.latestDateEn}).
            3. Your estimated window for v${cadence.latestVersion + 1} around ${if (language.isPersian) cadence.estimatedNextDateFa else cadence.estimatedNextDateEn} (or even later today given the rapid multi-build-per-day pace) along with plausible next polish ideas.${dialogueAddressingNote(stats, language)}
            Recent release history:
            $recentLog
        """.trimIndent()
    }

    fun buildAboutPrivacySummaryPrompt(
        language: AppLanguage,
        stats: AppStats,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        return """
            Summarize the app's Permissions & Privacy commitments strictly in $langLabel in plain text without markdown headings.${styleAndToneInstruction(aiSettings)}
            Cover clearly:
            - Storage is only used for offline progress & local Downloads APK/XAPK/AAB backup.
            - Internet, Wi-Fi (NSD) & Bluetooth are used strictly for online/LAN multiplayer, leaderboard, VPN status check & AI features (Gemini / ChatGPT); legacy Android location permission is only a system requirement for Bluetooth scanning and never stored/sent.
            - Photo Picker selects one avatar image without full gallery access.
            - CRITICAL PRIVACY RULE: Google Sign-In never requests birthday/gender OAuth permissions; optional Age, Solar Hijri Birth Date & Gender saved in Profile ONLY personalize respectful greetings and in-app dialogues—they have ZERO effect on gameplay, AI difficulty, scoring, letter selection, or word judging.${dialogueAddressingNote(stats, language)}
        """.trimIndent()
    }

    fun buildGuideAssistantPrompt(
        question: String,
        language: AppLanguage,
        stats: AppStats,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val cleanQ = question.trim().ifBlank {
            if (language.isPersian) "توضیح کوتاه قوانین، امتیازدهی و حالت‌های مختلف بازی"
            else "Give a quick overview of rules, scoring, and all 7 game variants"
        }
        return """
            You are the official in-app assistant for this Iranian Esm Famil (اسم فامیل) Android game.
            Answer strictly in $langLabel in clean plain text without markdown headings or tables so it also reads cleanly via Text-to-Speech.${styleAndToneInstruction(aiSettings)}${dialogueAddressingNote(stats, language)}
            Game facts you MUST stay faithful to:
            - 20 categories and 32 Persian letters; 10 pts for unique valid word, 5 pts for shared valid word, 0 for invalid/blank.
            - 7 Variants: Classic (starts with letter), Hybrid (starts with EITHER of 2 letters), Challenger (word must contain BOTH mandatory letters anywhere in any order), Turbo (60s blitz), Reverse (type words backwards), Finglish (type Persian in Latin letters, auto-converted), English (Persian letter maps to English starting letter).
            - Modes: Solo AI (with Auto Referee or Self Referee + 2-stage Hint/Cheat bulb), 12-player Local Wi-Fi/Bluetooth, Cloud Online rooms, plus Global Daily Challenge (1 unique letter & 5 categories daily).
            - AI Studio: Users can switch between Google Gemini and OpenAI ChatGPT and choose their favorite model in Settings.
            - Progression: Coins (+100 win, +50 draw, +10 loss, +1 coin per match point, plus difficulty-scaled coins for unlocking 100 achievements & honor badges) and Progressive Coffee Energy (1, 3, 5... 19 min auto-recovery up to 10; +1 via Coffee or 15 via Energy Drink orange boost).
            User question: $cleanQ
        """.trimIndent()
    }

    fun buildSettingsAdvisorPrompt(
        settings: GameSettings,
        stats: AppStats,
        question: String,
        language: AppLanguage,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val cleanQ = question.trim().ifBlank {
            if (language.isPersian) "بر اساس آمار و تنظیمات فعلی‌ام، بهترین ترکیب تنظیمات را پیشنهاد بده."
            else "Recommend the best gameplay and UX settings based on my current profile and active rules."
        }
        val activeModelName = if (settings.aiProvider == AiProvider.CHATGPT) {
            settings.openAiModelPreset.modelName
        } else {
            settings.aiModelPreset.modelName
        }
        return """
            You are a smart Settings Advisor for an Iranian Esm Famil (اسم فامیل) game.
            Respond strictly in $langLabel with practical, specific suggestions formatted cleanly without markdown headers.${styleAndToneInstruction(settings)}${dialogueAddressingNote(stats, language)}
            Active Settings:
            - Variant: ${settings.gameVariant.name}, Difficulty: ${settings.botDifficulty.name}
            - Timer: ${if (settings.timerSeconds <= 0) "Unlimited" else "${settings.timerSeconds}s"}, Rounds: ${settings.roundsCount}
            - Letter Pick: ${settings.letterPickMode.name}, Allowed letters: ${settings.selectedLetters.size}/32
            - AI Studio: Provider=${settings.aiProvider.name}, Model=$activeModelName, Speed=${settings.aiThinkingPreset.name}, Style=${settings.aiResponseStyle.name}, Tone=${settings.aiSpeechTone.name}, Creativity=${"%.1f".format(settings.aiCreativity)}
            - UX: Theme=${settings.themeMode.name}, Palette=${settings.colorPalette.name}, FontScale=${settings.fontScalePreset.name}, ConfirmBeforeStop=${settings.confirmBeforeStop}, KeepScreenOn=${settings.keepScreenOn}, ReduceAnimations=${settings.reduceAnimations}
            Player Snapshot:
            - Games: ${stats.totalGamesPlayed}, Wins: ${stats.totalWins} (${stats.winRatePercent}%), HighScore: ${stats.highScore}, Coins: ${stats.coins}
            User Request: $cleanQ
        """.trimIndent()
    }

    fun buildSoloRoundHelperPrompt(
        providerBrandEn: String,
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        emptyCategories: List<Category>,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
        val catsToHelp = emptyCategories.take(6).ifEmpty { Category.entries.take(6) }
        val catsList = catsToHelp.joinToString(", ") { "${it.titleFa} (${it.title(AppLanguage.ENGLISH)})" }
        val ruleDesc = when (gameVariant) {
            GameVariant.CLASSIC, GameVariant.TURBO ->
                "Persian words starting with '$targetLetter' (treat آ and ا equivalently)."
            GameVariant.HYBRID ->
                "Persian words starting with EITHER '$targetLetter' OR '${secondaryTargetLetter.orEmpty()}'."
            GameVariant.CHALLENGER ->
                "Challenger Mode: Persian words containing BOTH letters '$targetLetter' AND '${secondaryTargetLetter.orEmpty()}' anywhere in the word in any order."
            GameVariant.REVERSE ->
                "Persian words starting with '$targetLetter' (also mention the backwards spelling for typing in Reverse mode)."
            GameVariant.FINGLISH ->
                "Persian words starting with '$targetLetter' written in Latin Finglish (e.g. Sib, Behnam)."
            GameVariant.ENGLISH ->
                "Genuine English words starting with English letter '$englishLetter' (mapped from '$targetLetter')."
        }
        return """
            You are a quick solo-play $providerBrandEn word companion during a live Esm Famil round.
            Respond strictly in $langLabel, formatted as clean single lines ("Category: word") plus one short 10-point tip. No markdown headings.${styleAndToneInstruction(aiSettings)}
            Rule: $ruleDesc
            Suggest 1 valid, uncommon 10-point example for each of these unfilled categories: $catsList.
        """.trimIndent()
    }

    fun buildJudgePrompt(
        gameVariant: GameVariant,
        targetLetter: String,
        secondaryTargetLetter: String?,
        evaluations: List<CategoryEvaluation>,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): String {
        val nonBlankEvals = evaluations.filter { it.playerAnswer.isNotBlank() }
        val langLabel = promptLanguageInstruction(language)
        val variantRule = when (gameVariant) {
            GameVariant.CLASSIC, GameVariant.TURBO ->
                "Persian word must genuinely belong to its category and start with '$targetLetter' (treat 'آ' and 'ا' as equivalent)."
            GameVariant.HYBRID ->
                "Persian word must belong to its category and start with either '$targetLetter' or '${secondaryTargetLetter.orEmpty()}'."
            GameVariant.CHALLENGER ->
                "Challenger Mode: Persian word must belong to its category AND must contain BOTH letters '$targetLetter' and '${secondaryTargetLetter.orEmpty()}' anywhere inside the word in any order or position (treat 'آ' and 'ا' as equivalent). Reject words missing either letter."
            GameVariant.REVERSE ->
                "Player typed the Persian word backwards; 'convertedPlayerAnswer' is the forward word which must belong to the category and start with '$targetLetter'."
            GameVariant.FINGLISH ->
                "Player typed a Persian word using Latin Finglish; 'convertedPlayerAnswer' is the Persian conversion. Accept if the intended Persian word is real, fits the category, and starts with '$targetLetter'."
            GameVariant.ENGLISH ->
                "English word must be a real English entry fitting the category and starting with '${VariantTextHelper.persianToEnglishLetter(targetLetter)}'."
        }

        val answersBlock = nonBlankEvals.joinToString("\n") { eval ->
            val convertedPart = eval.convertedPlayerAnswer?.takeIf { it.isNotBlank() }?.let { " | converted=\"$it\"" }.orEmpty()
            "- categoryId=\"${eval.category.id}\", category=\"${eval.category.titleFa} (${eval.category.title(AppLanguage.ENGLISH)})\", answer=\"${eval.playerAnswer}\"$convertedPart"
        }

        return """
            You are an impartial, knowledgeable referee for the Iranian word game Esm Famil (اسم فامیل).
            Game Variant: ${gameVariant.name}
            Rule: $variantRule
            Response language for summary and reason: $langLabel.${styleAndToneInstruction(aiSettings)}
            Evaluate each player answer below strictly yet fairly (accept real Persian/English proper nouns, dishes, movies, cities, animals, etc., even if uncommon, and reject gibberish, non-matching categories, or wrong starting letters):
            $answersBlock
        """.trimIndent()
    }

    fun parseJudgeResponse(
        rawJson: String,
        roundNumber: Int,
        brandEn: String,
    ): Result<GeminiJudgeUiState.Success> {
        val cleaned = stripCodeFences(rawJson)
        val json = AiJsonCodec.parseObject(cleaned)
        val summary = json.optString("summary").trim()
        val arr = json.arr("verdicts")
        val verdictMap = buildMap {
            if (arr != null) {
                for (rawObj in arr) {
                    @Suppress("UNCHECKED_CAST")
                    val obj = rawObj as? Map<String, Any?> ?: continue
                    val catId = obj.optString("categoryId").trim()
                    if (catId.isBlank()) continue
                    val isValid = obj.optBoolean("isValid", false)
                    val reason = obj.optString("reason").trim()
                    put(
                        catId,
                        GeminiCategoryVerdict(
                            categoryId = catId,
                            isValid = isValid,
                            reason = reason,
                        )
                    )
                }
            }
        }
        return if (verdictMap.isEmpty()) {
            Result.failure(IllegalStateException("$brandEn returned no structured category verdicts."))
        } else {
            Result.success(
                GeminiJudgeUiState.Success(
                    roundNumber = roundNumber,
                    verdictsByCategoryId = verdictMap,
                    summary = summary,
                    verdictsApplied = false,
                )
            )
        }
    }

    fun buildUnbeatableBotPrompt(
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        categories: List<Category>,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): String {
        val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
        val catsBlock = categories.joinToString("\n") { cat ->
            "- categoryId=\"${cat.id}\", titleFa=\"${cat.titleFa}\", titleEn=\"${cat.title(AppLanguage.ENGLISH)}\""
        }
        val ruleDesc = when (gameVariant) {
            GameVariant.CLASSIC, GameVariant.TURBO ->
                "Provide rare, creative, 100%-real PERSIAN words starting with '$targetLetter' (treat 'آ' and 'ا' equivalently)."
            GameVariant.HYBRID ->
                "Provide real PERSIAN words starting with EITHER '$targetLetter' OR '${secondaryTargetLetter.orEmpty()}'."
            GameVariant.CHALLENGER ->
                "Provide real PERSIAN words containing BOTH letters '$targetLetter' AND '${secondaryTargetLetter.orEmpty()}' anywhere inside the word in any order (treat 'آ' and 'ا' equivalently)."
            GameVariant.REVERSE ->
                "Provide rare, valid PERSIAN words written FORWARD starting with '$targetLetter' (do NOT reverse them yourself; the app handles reversal)."
            GameVariant.FINGLISH ->
                "Provide rare, valid PERSIAN words starting with '$targetLetter' written in genuine PERSIAN script (the app converts to Finglish for display)."
            GameVariant.ENGLISH ->
                "Provide genuine, uncommon ENGLISH words starting with English letter '$englishLetter' (mapped from '$targetLetter')."
        }
        return """
            You are an Unbeatable Grandmaster AI opponent playing Iranian Esm Famil (اسم فامیل).
            $ruleDesc
            CRITICAL: Return ONE real, creative, uncommon 10-point answer for EVERY categoryId listed below (no blanks, no explanations in the word field).${styleAndToneInstruction(aiSettings)}
            Categories:
            $catsBlock
        """.trimIndent()
    }

    fun parseUnbeatableBotResponse(
        rawJson: String,
        brandEn: String,
    ): Result<Map<Category, String>> {
        val cleaned = stripCodeFences(rawJson)
        val json = AiJsonCodec.parseObject(cleaned)
        val arr = json.arr("answers")
        val map = buildMap<Category, String> {
            if (arr != null) {
                for (rawObj in arr) {
                    @Suppress("UNCHECKED_CAST")
                    val obj = rawObj as? Map<String, Any?> ?: continue
                    val catId = obj.optString("categoryId").trim()
                    val word = obj.optString("word").trim()
                    val cat = Category.entries.find { it.id.equals(catId, ignoreCase = true) || it.name.equals(catId, ignoreCase = true) }
                    if (cat != null && word.isNotBlank()) {
                        put(cat, word)
                    }
                }
            }
        }
        return if (map.isEmpty()) {
            Result.failure(IllegalStateException("$brandEn Unbeatable opponent returned no answers."))
        } else {
            Result.success(map)
        }
    }

    fun buildBilingualTranslatePrompt(
        query: String,
        toEnglish: Boolean,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): String {
        val langLabel = promptLanguageInstruction(language)
        val direction = if (toEnglish) "Persian (Farsi) -> English" else "English -> Persian (Farsi)"
        return """
            You are an accurate Persian ⇄ English dictionary & Esm Famil (اسم فامیل) translator.
            Direction: $direction
            Input text: "${query.trim()}"
            Respond cleanly in $langLabel (plain text, no markdown headings) with:
            1. Direct translation (and 1-2 short natural synonyms or common usage).
            2. If useful for Esm Famil (اسم فامیل), mention the starting Persian/English letter.${styleAndToneInstruction(aiSettings)}
        """.trimIndent()
    }

    fun buildPlayerNameLocalizationPrompt(
        rawName: String,
        finglishBaseline: String,
    ): String {
        val cleanRaw = rawName.trim()
        val cleanBaseline = finglishBaseline.trim()
        return """
            You are a Persian name & title localization helper for a voice welcome greeting in an Iranian Android game.
            Input name (may be English, Finglish, camelCase, Google display name, or contain abbreviations): "$cleanRaw"
            Local Finglish-to-Persian tool suggestion: "$cleanBaseline"

            Task:
            1. Convert all Latin/Finglish words and names into natural, accurate Persian script (e.g. "Ali Amrollahi" -> "علی امراللهی", "Sara" -> "سارا", "Mohammad" -> "محمد").
            2. Split joined or camelCase words cleanly (e.g. "EngAliAmrollahi" -> "مهندس علی امراللهی", "DevReza" -> "توسعه‌دهنده رضا").
            3. Recognize and expand professional/honorific abbreviations into natural Persian titles:
               - eng / engr -> مهندس
               - dr / doc -> دکتر
               - dev / swe / prog -> توسعه‌دهنده
               - prof -> پروفسور
               - arch -> معمار
               - mr -> آقای
               - ms / mrs / miss -> خانم
               - ceo -> مدیرعامل
               - mgr / pm -> مدیر
               - stu -> دانشجو
               - adv -> وکیل
            4. Refine any awkward phonetic syllables in the local tool suggestion into genuine Persian spelling.

            CRITICAL OUTPUT RULE:
            Return ONLY the final Persian title + name on a single line (for example: مهندس علی امراللهی).
            Do NOT include greeting words like "سلام" or "خوش آمدید", quotes, emojis, bullets, or explanations.
        """.trimIndent()
    }

    fun sanitizeLocalizedPlayerName(
        rawOutput: String,
        fallbackBaseline: String,
    ): String {
        val cleaned = stripCodeFences(rawOutput)
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
            .trim('"', '\'', '«', '»', '`', '.', '،', '!', ':', '؛', '-', '*')
            .removePrefix("سلام")
            .removeSuffix("خوش آمدید")
            .trim('"', '\'', '«', '»', '.', '،', '!', ':', ' ')
            .replace(Regex("\\s+"), " ")
        val hasPersian = cleaned.any { it in '\u0600'..'\u06FF' }
        return if (hasPersian && cleaned.length in 2..64) {
            cleaned
        } else {
            fallbackBaseline.trim().ifBlank { cleaned }
        }
    }

    internal fun stripCodeFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val firstNewline = trimmed.indexOf('\n')
        val body = if (firstNewline >= 0) trimmed.substring(firstNewline + 1) else trimmed.removePrefix("```")
        return body.removeSuffix("```").trim()
    }
}
