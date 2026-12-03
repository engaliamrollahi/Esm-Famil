package com.example.ai

import android.util.Log
import com.example.data.VariantTextHelper
import com.example.model.AiModelPreset
import com.example.model.AiResponseStyle
import com.example.model.AiThinkingPreset
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerGender
import com.example.model.PlayerReportSummary
import com.example.model.ReleaseHistoryCatalog
import com.example.ui.localization.title
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

data class GeminiWordSuggestion(
    val categoryId: String,
    val categoryTitle: String,
    val word: String,
    val note: String,
)

sealed interface GeminiWordFinderUiState {
    data object Idle : GeminiWordFinderUiState
    data object Loading : GeminiWordFinderUiState
    data class Streaming(val text: String) : GeminiWordFinderUiState
    data class Success(
        val targetLetter: String,
        val scriptLabel: String,
        val suggestions: List<GeminiWordSuggestion>,
        val strategyTip: String,
    ) : GeminiWordFinderUiState
    data class Error(val message: String) : GeminiWordFinderUiState
}

data class GeminiCategoryVerdict(
    val categoryId: String,
    val isValid: Boolean,
    val reason: String,
)

sealed interface GeminiJudgeUiState {
    data object Idle : GeminiJudgeUiState
    data object Loading : GeminiJudgeUiState
    data class Success(
        val roundNumber: Int,
        val verdictsByCategoryId: Map<String, GeminiCategoryVerdict>,
        val summary: String,
        val verdictsApplied: Boolean = false,
    ) : GeminiJudgeUiState
    data class Error(val message: String) : GeminiJudgeUiState
}

sealed interface GeminiTextAssistUiState {
    data object Idle : GeminiTextAssistUiState
    data object Loading : GeminiTextAssistUiState
    data class Streaming(val text: String) : GeminiTextAssistUiState
    data class Success(val text: String) : GeminiTextAssistUiState
    data class Error(val message: String) : GeminiTextAssistUiState
}

class GeminiAiRepository {

    companion object {
        const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

        fun resolveThinkingLevel(
            model: AiModelPreset,
            preset: AiThinkingPreset,
        ): ThinkingLevel {
            return if (model.supportsMinimalThinking) {
                when (preset) {
                    AiThinkingPreset.FAST -> ThinkingLevel.MINIMAL
                    AiThinkingPreset.BALANCED -> ThinkingLevel.LOW
                    AiThinkingPreset.DEEP -> ThinkingLevel.MEDIUM
                }
            } else {
                when (preset) {
                    AiThinkingPreset.FAST -> ThinkingLevel.LOW
                    AiThinkingPreset.BALANCED -> ThinkingLevel.MEDIUM
                    AiThinkingPreset.DEEP -> ThinkingLevel.HIGH
                }
            }
        }
    }

    private val wordFinderSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "strategyTip" to Schema.string(
                    description = "One concise strategy tip for playing this letter in Esm Famil",
                ),
                "suggestions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "categoryId" to Schema.string(
                                description = "Exact category id from the provided category list",
                            ),
                            "categoryTitle" to Schema.string(
                                description = "Display name of the category in the requested language",
                            ),
                            "word" to Schema.string(
                                description = "A real, valid creative Esm Famil answer matching the letter and script",
                            ),
                            "note" to Schema.string(
                                description = "Short 3-8 word explanation of the word",
                            ),
                        ),
                    ),
                    description = "Up to 8 creative and valid word suggestions",
                ),
            ),
            optionalProperties = listOf("strategyTip"),
        )
    }

    private val judgeSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "summary" to Schema.string(
                    description = "One short overall referee summary sentence in the requested language",
                ),
                "verdicts" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "categoryId" to Schema.string(
                                description = "Exact category id from the input list",
                            ),
                            "isValid" to Schema.boolean(
                                description = "True only if the answer is a real word fitting both the category and target letter rule",
                            ),
                            "reason" to Schema.string(
                                description = "Concise 4-10 word referee explanation in the requested language",
                            ),
                        ),
                    ),
                    description = "Referee verdict for each evaluated category",
                ),
            ),
        )
    }

    private fun createConfiguredTextModel(
        modelPreset: AiModelPreset,
        thinkingPreset: AiThinkingPreset,
        temperature: Float,
    ): GenerativeModel {
        val safeTemp = temperature.coerceIn(0.2f, 1.2f)
        val level = resolveThinkingLevel(modelPreset, thinkingPreset)
        val config = generationConfig {
            this.temperature = safeTemp
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
        return Firebase.ai.generativeModel(
            modelName = modelPreset.modelName,
            generationConfig = config,
        )
    }

    private fun createFallbackTextModel(temperature: Float): GenerativeModel {
        val safeTemp = temperature.coerceIn(0.2f, 1.2f)
        val config = generationConfig {
            this.temperature = safeTemp
            thinkingConfig = thinkingConfig {
                thinkingLevel = ThinkingLevel.MINIMAL
            }
        }
        return Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = config,
        )
    }

    private fun createConfiguredJsonModel(
        modelPreset: AiModelPreset,
        thinkingPreset: AiThinkingPreset,
        temperature: Float,
        schema: Schema,
    ): GenerativeModel {
        val safeTemp = temperature.coerceIn(0.2f, 1.2f)
        val level = resolveThinkingLevel(modelPreset, thinkingPreset)
        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
            this.temperature = safeTemp
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
        return Firebase.ai.generativeModel(
            modelName = modelPreset.modelName,
            generationConfig = config,
        )
    }

    private fun createFallbackJsonModel(
        temperature: Float,
        schema: Schema,
    ): GenerativeModel {
        val safeTemp = temperature.coerceIn(0.2f, 1.2f)
        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
            this.temperature = safeTemp
            thinkingConfig = thinkingConfig {
                thinkingLevel = ThinkingLevel.MINIMAL
            }
        }
        return Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = config,
        )
    }

    private fun isTransientDemandError(error: Throwable): Boolean {
        val causeChain = generateSequence(error) { it.cause }
        if (causeChain.any {
                it is TimeoutCancellationException ||
                    it is RequestTimeoutException ||
                    it is QuotaExceededException
            }
        ) {
            return true
        }
        val msg = causeChain
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()

        // Client/auth/schema configuration errors must never be retried or masked as high demand
        if ("400" in msg || "401" in msg || "403" in msg || "app check" in msg) {
            return false
        }

        if (causeChain.any { it is ServerException }) {
            return "429" in msg ||
                "503" in msg ||
                "504" in msg ||
                "high demand" in msg ||
                "overloaded" in msg ||
                "unavailable" in msg ||
                "resource_exhausted" in msg ||
                "try again later" in msg ||
                "spikes in demand" in msg
        }

        return "high demand" in msg ||
            "overloaded" in msg ||
            "unavailable" in msg ||
            "resource_exhausted" in msg ||
            "try again later" in msg ||
            "spikes in demand" in msg ||
            "503" in msg ||
            "429" in msg ||
            "504" in msg
    }

    private suspend fun collectJsonStream(model: GenerativeModel, prompt: String): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val part = chunk.text.orEmpty()
            if (part.isNotEmpty()) {
                buffer.append(part)
            }
        }
        val result = buffer.toString().trim()
        if (result.isEmpty()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }
        return result
    }

    private suspend fun executeJsonStreamWithFallback(
        operationName: String,
        aiSettings: GameSettings,
        schema: Schema,
        prompt: String,
    ): String {
        val primaryModel = createConfiguredJsonModel(
            modelPreset = aiSettings.aiModelPreset,
            thinkingPreset = aiSettings.aiThinkingPreset,
            temperature = aiSettings.aiCreativity,
            schema = schema,
        )
        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                collectJsonStream(primaryModel, prompt)
            }
        } catch (t: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "$operationName timed out on ${aiSettings.aiModelPreset.modelName}; failing over to $FALLBACK_MODEL_NAME", t)
            delay(350L)
            val fallbackModel = createFallbackJsonModel(aiSettings.aiCreativity, schema)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                collectJsonStream(fallbackModel, prompt)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            currentCoroutineContext().ensureActive()
            if (!isTransientDemandError(primaryError)) {
                throw primaryError
            }
            Log.w(TAG, "$operationName hit transient error on ${aiSettings.aiModelPreset.modelName}; failing over to $FALLBACK_MODEL_NAME", primaryError)
            delay(450L)
            val fallbackModel = createFallbackJsonModel(aiSettings.aiCreativity, schema)
            try {
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    collectJsonStream(fallbackModel, prompt)
                }
            } catch (t: TimeoutCancellationException) {
                throw t
            } catch (e: CancellationException) {
                throw e
            } catch (fallbackError: Exception) {
                currentCoroutineContext().ensureActive()
                if (!isTransientDemandError(fallbackError)) {
                    throw fallbackError
                }
                Log.w(TAG, "$operationName retrying $FALLBACK_MODEL_NAME after transient error", fallbackError)
                delay(1_000L)
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    collectJsonStream(fallbackModel, prompt)
                }
            }
        }
    }

    private fun formatFriendlyError(error: Throwable, language: AppLanguage): IllegalStateException {
        if (error is TimeoutCancellationException || error is RequestTimeoutException) {
            return IllegalStateException(
                if (language == AppLanguage.PERSIAN) {
                    "زمان پاسخ‌دهی Gemini تمام شد. در صورت خاموش بودن تحریم‌شکن (VPN)، آن را روشن کرده و دوباره تلاش کنید."
                } else {
                    "Gemini request timed out. Please check your connection or VPN and retry."
                },
                error,
            )
        }
        if (isTransientDemandError(error)) {
            return IllegalStateException(
                if (language == AppLanguage.PERSIAN) {
                    "سرور هوش مصنوعی Gemini هم‌اکنون بسیار شلوغ است. چند لحظه صبر کرده و «تلاش مجدد» را بزنید."
                } else {
                    "Gemini servers are temporarily experiencing high demand. Please tap Retry in a moment."
                },
                error,
            )
        }
        val raw = error.localizedMessage?.takeIf { it.isNotBlank() }
        return IllegalStateException(
            raw ?: if (language == AppLanguage.PERSIAN) {
                "خطا در برقراری ارتباط با Gemini. اتصال اینترنت یا VPN را بررسی کنید."
            } else {
                "Failed to connect to Gemini. Please check your internet or VPN."
            },
            error,
        )
    }

    private fun styleInstruction(style: AiResponseStyle): String {
        return "\nResponse Style Preference: ${style.promptInstruction}"
    }

    private fun disabledErrorResult(language: AppLanguage): IllegalStateException {
        return IllegalStateException(
            if (language == AppLanguage.PERSIAN) {
                "هوش مصنوعی در تنظیمات برنامه غیرفعال است. از بخش «تنظیمات ← هوش مصنوعی» آن را روشن کنید."
            } else {
                "Gemini AI is turned off in Settings. Enable it under Settings → Gemini AI."
            }
        )
    }

    suspend fun suggestWords(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<GeminiWordFinderUiState.Success> {
        if (!aiSettings.aiEnabled) {
            return Result.failure(disabledErrorResult(language))
        }
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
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

        val prompt = """
            You are an expert Iranian Esm Famil (اسم فامیل) word coach.
            $scriptInstruction
            Language for notes, strategyTip, and categoryTitle: $langLabel.
            Prefer creative, real, uncommon words that score 10 points (unlikely to be guessed by opponents).
            Only return real, verifiable names/nouns/places.${styleInstruction(aiSettings.aiResponseStyle)}
            Categories:
            $categoriesPrompt
        """.trimIndent()

        return try {
            val jsonString = executeJsonStreamWithFallback(
                operationName = "suggestWords",
                aiSettings = aiSettings,
                schema = wordFinderSchema,
                prompt = prompt,
            )
            val json = JSONObject(jsonString)
            val strategyTip = json.optString("strategyTip", "").trim()
            val arr = json.optJSONArray("suggestions")
            val parsed = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val word = item.optString("word", "").trim()
                        if (word.isBlank()) continue
                        val catId = item.optString("categoryId", categoryFilter?.id ?: "").trim()
                        val catTitle = item.optString("categoryTitle", "").trim()
                        val note = item.optString("note", "").trim()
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
            if (parsed.isEmpty()) {
                Result.failure(IllegalStateException("No word suggestions were returned by Gemini."))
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
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini word suggestion timed out", e)
            Result.failure(formatFriendlyError(e, language))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini word suggestion failed", e)
            Result.failure(formatFriendlyError(e, language))
        }
    }

    private fun streamPromptWithFallback(
        operationName: String,
        prompt: String,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): Flow<String> = flow {
        if (!aiSettings.aiEnabled) {
            throw disabledErrorResult(language)
        }
        val primaryModel = createConfiguredTextModel(
            modelPreset = aiSettings.aiModelPreset,
            thinkingPreset = aiSettings.aiThinkingPreset,
            temperature = aiSettings.aiCreativity,
        )
        val accumulated = StringBuilder()

        suspend fun runFallbackStream() {
            val fallbackModel = createFallbackTextModel(aiSettings.aiCreativity)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text.orEmpty()
                    if (text.isNotEmpty()) {
                        accumulated.append(text)
                        emit(accumulated.toString())
                    }
                }
            }
        }

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                primaryModel.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text.orEmpty()
                    if (text.isNotEmpty()) {
                        accumulated.append(text)
                        emit(accumulated.toString())
                    }
                }
            }
        } catch (t: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (accumulated.isNotEmpty()) {
                throw t
            }
            Log.w(TAG, "$operationName timed out on ${aiSettings.aiModelPreset.modelName}; falling back to $FALLBACK_MODEL_NAME", t)
            delay(350L)
            runFallbackStream()
        } catch (e: CancellationException) {
            throw e
        } catch (primaryErr: Exception) {
            currentCoroutineContext().ensureActive()
            if (accumulated.isNotEmpty() || !isTransientDemandError(primaryErr)) {
                throw primaryErr
            }
            Log.w(TAG, "$operationName hit transient error on ${aiSettings.aiModelPreset.modelName}; falling back to $FALLBACK_MODEL_NAME", primaryErr)
            delay(450L)
            runFallbackStream()
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("Gemini returned an empty stream.")
        }
    }.catch { err ->
        if (err is CancellationException && err !is TimeoutCancellationException) {
            throw err
        }
        Log.e(TAG, "$operationName streaming failed", err)
        throw formatFriendlyError(err, language)
    }

    fun streamLetterCoach(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val englishLetter = VariantTextHelper.persianToEnglishLetter(targetLetter)
        val catDesc = categoryFilter?.let { "${it.titleFa} (${it.title(AppLanguage.ENGLISH)})" } ?: "general categories"
        val letterInfo = if (scriptModeLabel == "ENGLISH") {
            "English letter '$englishLetter' (mapped from '$targetLetter')"
        } else {
            "Persian letter '$targetLetter' (mode: $scriptModeLabel)"
        }
        val prompt = """
            In $langLabel, give 3 concise, high-value tips for winning an Esm Famil (اسم فامیل) round on $letterInfo focused on $catDesc.
            Use clean short bullet lines without markdown headings.${styleInstruction(aiSettings.aiResponseStyle)}
        """.trimIndent()
        return streamPromptWithFallback("streamLetterCoach", prompt, language, aiSettings)
    }

    private fun dialogueAddressingNote(stats: AppStats): String {
        val age = stats.effectiveAgeYears
        val parts = buildList {
            if (stats.playerName.isNotBlank() && stats.playerName != "بازیکن") {
                add("name=${stats.playerName}")
            }
            when (stats.gender) {
                PlayerGender.MALE -> add("gender=Male (address warmly/respectfully like جناب/آقا or Mr. when fitting)")
                PlayerGender.FEMALE -> add("gender=Female (address warmly/respectfully like بانو/خانم or Ms. when fitting)")
                PlayerGender.UNSPECIFIED -> Unit
            }
            if (age != null) {
                add("age=$age years (adjust only friendly conversational tone)")
            }
        }
        return if (parts.isEmpty()) {
            ""
        } else {
            "\nConversational dialogue personalization ONLY (do NOT alter game rules or scoring): ${parts.joinToString(", ")}."
        }
    }

    fun streamReportCardCoach(
        stats: AppStats,
        analytics: PlayerAnalyticsState,
        report: PlayerReportSummary,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val strongLetters = report.allLettersReport
            .filter { it.isPlayed }
            .sortedByDescending { it.masteryPercent }
            .take(3)
            .joinToString(", ") { "${it.letter}(${it.masteryPercent}%)" }
            .ifBlank { "none yet" }
        val weakLetters = report.allLettersReport
            .sortedWith(compareBy<com.example.model.LetterReportRow> { it.masteryPercent }.thenBy { it.stat.roundsPlayed })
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

        val prompt = """
            You are an encouraging, sharp personal Esm Famil (اسم فامیل) coach analyzing a player's Report Card.
            Respond strictly in $langLabel without markdown hashtags or tables so it reads aloud smoothly.${styleInstruction(aiSettings.aiResponseStyle)}${dialogueAddressingNote(stats)}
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
        return streamPromptWithFallback("streamReportCardCoach", prompt, language, aiSettings)
    }

    fun streamAboutFeaturesSummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val prompt = """
            You are Gemini AI inside the About screen of Esm Famil Notebook (دفترچه اسم فامیل).
            Respond strictly in $langLabel in natural plain text without markdown headings or bullet asterisks summarizing these 16 app capabilities clearly:${styleInstruction(aiSettings.aiResponseStyle)}
            20 categories, 32 Persian letters, 7 game variants (Classic, Hybrid, Challenger dual mandatory letters, Turbo 60s, Reverse, Finglish, English), Solo 3-tier AI, 12-player Wi-Fi/Bluetooth LAN, Cloud Online rooms with referee selection, Gemini AI referee/coach/guide/advisor/solo companion + customizable AI settings + VPN status check + TTS Read Aloud, Pro 32-letter & Mode Report Card + Top 10 words, Gold Coins economy, Daily 10-Coffee Energy bar, 100 Achievements & Google Play Games sync, 3D/Game Hero avatars + Google profile, 20+ music & 8 SFX packs, Studio personalization & custom fonts, Daily Global Challenge, and offline DataStore + APK/XAPK/AAB export.${dialogueAddressingNote(stats)}
        """.trimIndent()
        return streamPromptWithFallback("streamAboutFeaturesSummary", prompt, language, aiSettings)
    }

    fun streamAboutChangelogSummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val entries = ReleaseHistoryCatalog.entries
        val firstDate = entries.first().localizedDate(language)
        val lastDate = entries.last().localizedDate(language)
        val digest = entries.joinToString("\n") { e ->
            val dt = e.localizedDate(language)
            "v${e.version} ($dt): ${if (language == AppLanguage.PERSIAN) e.titleFa else e.titleEn} - ${if (language == AppLanguage.PERSIAN) e.summaryFa else e.summaryEn}"
        }
        val prompt = """
            Summarize the rapid 3-day evolution of Esm Famil Notebook from version 1 ($firstDate) to version ${entries.last().version} ($lastDate) strictly in $langLabel without markdown headings.${styleInstruction(aiSettings.aiResponseStyle)}
            Use the exact ${if (language == AppLanguage.PERSIAN) "Solar Hijri / شمسی" else "Gregorian"} dates shown below (all updates happened across these 3 active days).${dialogueAddressingNote(stats)}
            Full changelog:
            $digest
        """.trimIndent()
        return streamPromptWithFallback("streamAboutChangelogSummary", prompt, language, aiSettings)
    }

    fun streamAboutNextVersionPrediction(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val cadence = ReleaseHistoryCatalog.computeCadenceStats()
        val recentLog = ReleaseHistoryCatalog.entries.takeLast(6).joinToString("\n") { e ->
            "- v${e.version}: Solar=${e.localizedDate(AppLanguage.PERSIAN)} | Gregorian=${e.releaseGregorianDate} (${e.titleFa})"
        }
        val prompt = """
            You are Gemini AI forecasting the next version (v${cadence.latestVersion + 1}) of Esm Famil Notebook based strictly on the real 3-day release timeline.
            Respond strictly in $langLabel in concise plain text without markdown headings.${styleInstruction(aiSettings.aiResponseStyle)}
            Explicitly cite:
            1. The real development pace: ${cadence.latestVersion} versions built across ${cadence.activeDaysCount} consecutive days (~${"%.1f".format(cadence.avgUpdatesPerDay)} updates/day, averaging roughly once every ${"%.1f".format(cadence.avgHoursBetweenUpdates)} hours).
            2. The latest released version (v${cadence.latestVersion} on ${if (language == AppLanguage.PERSIAN) cadence.latestDateFa else cadence.latestDateEn}).
            3. Your estimated window for v${cadence.latestVersion + 1} around ${if (language == AppLanguage.PERSIAN) cadence.estimatedNextDateFa else cadence.estimatedNextDateEn} (or even later today given the rapid multi-build-per-day pace) along with plausible next polish ideas.${dialogueAddressingNote(stats)}
            Recent release history:
            $recentLog
        """.trimIndent()
        return streamPromptWithFallback("streamAboutNextVersionPrediction", prompt, language, aiSettings)
    }

    fun streamAboutPrivacySummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val prompt = """
            Summarize the app's Permissions & Privacy commitments strictly in $langLabel in plain text without markdown headings.${styleInstruction(aiSettings.aiResponseStyle)}
            Cover clearly:
            - Storage is only used for offline progress & local Downloads APK/XAPK/AAB backup.
            - Internet, Wi-Fi (NSD) & Bluetooth are used strictly for online/LAN multiplayer, leaderboard, VPN status check & Gemini AI; legacy Android location permission is only a system requirement for Bluetooth scanning and never stored/sent.
            - Photo Picker selects one avatar image without full gallery access.
            - CRITICAL PRIVACY RULE: Google Sign-In never requests birthday/gender OAuth permissions; optional Age, Solar Hijri Birth Date & Gender saved in Profile ONLY personalize respectful greetings and in-app dialogues—they have ZERO effect on gameplay, AI difficulty, scoring, letter selection, or word judging.${dialogueAddressingNote(stats)}
        """.trimIndent()
        return streamPromptWithFallback("streamAboutPrivacySummary", prompt, language, aiSettings)
    }

    fun streamGuideAssistant(
        question: String,
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val cleanQ = question.trim().ifBlank {
            if (language == AppLanguage.PERSIAN) "توضیح کوتاه قوانین، امتیازدهی و حالت‌های مختلف بازی"
            else "Give a quick overview of rules, scoring, and all 7 game variants"
        }
        val prompt = """
            You are the official in-app assistant for this Iranian Esm Famil (اسم فامیل) Android game.
            Answer strictly in $langLabel in clean plain text without markdown headings or tables so it also reads cleanly via Text-to-Speech.${styleInstruction(aiSettings.aiResponseStyle)}${dialogueAddressingNote(stats)}
            Game facts you MUST stay faithful to:
            - 20 categories and 32 Persian letters; 10 pts for unique valid word, 5 pts for shared valid word, 0 for invalid/blank.
            - 7 Variants: Classic (starts with letter), Hybrid (starts with EITHER of 2 letters), Challenger (word must contain BOTH mandatory letters anywhere in any order), Turbo (60s blitz), Reverse (type words backwards), Finglish (type Persian in Latin letters, auto-converted), English (Persian letter maps to English starting letter).
            - Modes: Solo AI (with Auto Referee or Self Referee + 2-stage Hint/Cheat bulb), 12-player Local Wi-Fi/Bluetooth, Cloud Online rooms, plus Global Daily Challenge (1 unique letter & 5 categories daily).
            - Progression: Coins (+100 win, +50 draw, +10 loss, +1 coin per match point, plus difficulty-scaled coins for unlocking 100 achievements & honor badges) and Daily Coffee Energy (10 matches/day; refills with the Energy Drink button or resets next day).
            User question: $cleanQ
        """.trimIndent()
        return streamPromptWithFallback("streamGuideAssistant", prompt, language, aiSettings)
    }

    fun streamSettingsAdvisor(
        settings: GameSettings,
        stats: AppStats,
        question: String,
        language: AppLanguage,
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
        val cleanQ = question.trim().ifBlank {
            if (language == AppLanguage.PERSIAN) "بر اساس آمار و تنظیمات فعلی‌ام، بهترین ترکیب تنظیمات را پیشنهاد بده."
            else "Recommend the best gameplay and UX settings based on my current profile and active rules."
        }
        val prompt = """
            You are a smart Settings Advisor for an Iranian Esm Famil (اسم فامیل) game.
            Respond strictly in $langLabel with practical, specific suggestions formatted cleanly without markdown headers.${styleInstruction(settings.aiResponseStyle)}${dialogueAddressingNote(stats)}
            Active Settings:
            - Variant: ${settings.gameVariant.name}, Difficulty: ${settings.botDifficulty.name}
            - Timer: ${if (settings.timerSeconds <= 0) "Unlimited" else "${settings.timerSeconds}s"}, Rounds: ${settings.roundsCount}
            - Letter Pick: ${settings.letterPickMode.name}, Allowed letters: ${settings.selectedLetters.size}/32
            - AI Studio: Model=${settings.aiModelPreset.modelName}, Speed=${settings.aiThinkingPreset.name}, Style=${settings.aiResponseStyle.name}, Creativity=${"%.1f".format(settings.aiCreativity)}
            - UX: Theme=${settings.themeMode.name}, Palette=${settings.colorPalette.name}, FontScale=${settings.fontScalePreset.name}, ConfirmBeforeStop=${settings.confirmBeforeStop}, KeepScreenOn=${settings.keepScreenOn}, ReduceAnimations=${settings.reduceAnimations}
            Player Snapshot:
            - Games: ${stats.totalGamesPlayed}, Wins: ${stats.totalWins} (${stats.winRatePercent}%), HighScore: ${stats.highScore}, Coins: ${stats.coins}
            User Request: $cleanQ
        """.trimIndent()
        return streamPromptWithFallback("streamSettingsAdvisor", prompt, language, settings)
    }

    fun streamSoloRoundHelper(
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        emptyCategories: List<Category>,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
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
        val prompt = """
            You are a quick solo-play Gemini word companion during a live Esm Famil round.
            Respond strictly in $langLabel, formatted as clean single lines ("Category: word") plus one short 10-point tip. No markdown headings.${styleInstruction(aiSettings.aiResponseStyle)}
            Rule: $ruleDesc
            Suggest 1 valid, uncommon 10-point example for each of these unfilled categories: $catsList.
        """.trimIndent()
        return streamPromptWithFallback("streamSoloRoundHelper", prompt, language, aiSettings)
    }

    suspend fun judgeRoundAnswers(
        roundNumber: Int,
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        evaluations: List<CategoryEvaluation>,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<GeminiJudgeUiState.Success> {
        if (!aiSettings.aiEnabled) {
            return Result.failure(disabledErrorResult(language))
        }
        val nonBlankEvals = evaluations.filter { it.playerAnswer.isNotBlank() }
        if (nonBlankEvals.isEmpty()) {
            return Result.failure(
                IllegalStateException(
                    if (language == AppLanguage.PERSIAN) {
                        "پاسخی برای داوری هوشمند ثبت نشده است."
                    } else {
                        "No non-empty player answers to judge."
                    }
                )
            )
        }

        val langLabel = if (language == AppLanguage.PERSIAN) "Persian (Farsi)" else "English"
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

        val prompt = """
            You are an impartial, knowledgeable referee for the Iranian word game Esm Famil (اسم فامیل).
            Game Variant: ${gameVariant.name}
            Rule: $variantRule
            Response language for summary and reason: $langLabel.${styleInstruction(aiSettings.aiResponseStyle)}
            Evaluate each player answer below strictly yet fairly (accept real Persian/English proper nouns, dishes, movies, cities, animals, etc., even if uncommon, and reject gibberish, non-matching categories, or wrong starting letters):
            $answersBlock
        """.trimIndent()

        return try {
            val jsonString = executeJsonStreamWithFallback(
                operationName = "judgeRoundAnswers",
                aiSettings = aiSettings,
                schema = judgeSchema,
                prompt = prompt,
            )
            val json = JSONObject(jsonString)
            val summary = json.optString("summary", "").trim()
            val arr = json.optJSONArray("verdicts")
            val verdictMap = buildMap {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val catId = obj.optString("categoryId", "").trim()
                        if (catId.isBlank()) continue
                        val isValid = obj.optBoolean("isValid", false)
                        val reason = obj.optString("reason", "").trim()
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
            if (verdictMap.isEmpty()) {
                Result.failure(IllegalStateException("Gemini returned no structured category verdicts."))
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
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini judging timed out", e)
            Result.failure(formatFriendlyError(e, language))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini judging failed", e)
            Result.failure(formatFriendlyError(e, language))
        }
    }
}
