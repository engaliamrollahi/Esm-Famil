package com.example.ai

import android.util.Log
import com.example.model.AiModelPreset
import com.example.model.AiProvider
import com.example.model.AiThinkingPreset
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportSummary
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

    private val unbeatableBotSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "answers" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "categoryId" to Schema.string(
                                description = "Exact categoryId from the provided list",
                            ),
                            "word" to Schema.string(
                                description = "Rare, creative, valid answer fitting both the category and target letter rule",
                            ),
                        ),
                    ),
                    description = "Answers for all active categories",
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
                when (language) {
                    AppLanguage.PERSIAN -> "زمان پاسخ‌دهی Gemini تمام شد. در صورت خاموش بودن تحریم‌شکن (VPN)، آن را روشن کرده و دوباره تلاش کنید."
                    AppLanguage.PERSIAN_SLANG -> "جمنای دیر جواب داد! اگه فیلترشکن خاموشه روشنش کن و یه بار دیگه بزن!"
                    AppLanguage.ENGLISH -> "Gemini request timed out. Please check your connection or VPN and retry."
                },
                error,
            )
        }
        if (isTransientDemandError(error)) {
            return IllegalStateException(
                when (language) {
                    AppLanguage.PERSIAN -> "سرور هوش مصنوعی Gemini هم‌اکنون بسیار شلوغ است. چند لحظه صبر کرده و «تلاش مجدد» را بزنید."
                    AppLanguage.PERSIAN_SLANG -> "سرور جمنای الان خیلی شلوغه رفیق! دو ثانیه صبر کن دوباره بزن!"
                    AppLanguage.ENGLISH -> "Gemini servers are temporarily experiencing high demand. Please tap Retry in a moment."
                },
                error,
            )
        }
        val raw = error.localizedMessage?.takeIf { it.isNotBlank() }
        return IllegalStateException(
            raw ?: when (language) {
                AppLanguage.PERSIAN -> "خطا در برقراری ارتباط با Gemini. اتصال اینترنت یا VPN را بررسی کنید."
                AppLanguage.PERSIAN_SLANG -> "ارتباط با جمنای قطع شد؛ نت و تحریم‌شکن رو یه چک بکن!"
                AppLanguage.ENGLISH -> "Failed to connect to Gemini. Please check your internet or VPN."
            },
            error,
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
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.GEMINI, language))
        }
        val prompt = AiPromptBuilder.buildWordFinderPrompt(
            targetLetter = targetLetter,
            scriptModeLabel = scriptModeLabel,
            categoryFilter = categoryFilter,
            language = language,
            aiSettings = aiSettings,
        )

        return try {
            val jsonString = executeJsonStreamWithFallback(
                operationName = "suggestWords",
                aiSettings = aiSettings,
                schema = wordFinderSchema,
                prompt = prompt,
            )
            AiPromptBuilder.parseWordFinderResponse(
                rawJson = jsonString,
                targetLetter = targetLetter,
                scriptModeLabel = scriptModeLabel,
                categoryFilter = categoryFilter,
                brandEn = "Gemini",
            )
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
            throw AiPromptBuilder.disabledErrorResult(AiProvider.GEMINI, language)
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
        val prompt = AiPromptBuilder.buildLetterCoachPrompt(
            targetLetter = targetLetter,
            scriptModeLabel = scriptModeLabel,
            categoryFilter = categoryFilter,
            language = language,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamLetterCoach", prompt, language, aiSettings)
    }

    fun streamReportCardCoach(
        stats: AppStats,
        analytics: PlayerAnalyticsState,
        report: PlayerReportSummary,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildReportCardCoachPrompt(
            stats = stats,
            analytics = analytics,
            report = report,
            language = language,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamReportCardCoach", prompt, language, aiSettings)
    }

    fun streamAboutFeaturesSummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildAboutFeaturesSummaryPrompt(
            providerBrandEn = "Gemini",
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamAboutFeaturesSummary", prompt, language, aiSettings)
    }

    fun streamAboutChangelogSummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildAboutChangelogSummaryPrompt(
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamAboutChangelogSummary", prompt, language, aiSettings)
    }

    fun streamAboutChangelogBatchSummary(
        batch: com.example.model.ChangelogBatch,
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildAboutChangelogBatchSummaryPrompt(
            batch = batch,
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamAboutChangelogBatchSummary", prompt, language, aiSettings)
    }

    fun streamAboutNextVersionPrediction(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildAboutNextVersionPredictionPrompt(
            providerBrandEn = "Gemini",
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamAboutNextVersionPrediction", prompt, language, aiSettings)
    }

    fun streamAboutPrivacySummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildAboutPrivacySummaryPrompt(
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamAboutPrivacySummary", prompt, language, aiSettings)
    }

    fun streamGuideAssistant(
        question: String,
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildGuideAssistantPrompt(
            question = question,
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamGuideAssistant", prompt, language, aiSettings)
    }

    fun streamSettingsAdvisor(
        settings: GameSettings,
        stats: AppStats,
        question: String,
        language: AppLanguage,
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildSettingsAdvisorPrompt(
            settings = settings,
            stats = stats,
            question = question,
            language = language,
        )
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
        val prompt = AiPromptBuilder.buildSoloRoundHelperPrompt(
            providerBrandEn = "Gemini",
            targetLetter = targetLetter,
            secondaryTargetLetter = secondaryTargetLetter,
            gameVariant = gameVariant,
            emptyCategories = emptyCategories,
            language = language,
            aiSettings = aiSettings,
        )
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
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.GEMINI, language))
        }
        val nonBlankEvals = evaluations.filter { it.playerAnswer.isNotBlank() }
        if (nonBlankEvals.isEmpty()) {
            return Result.failure(
                IllegalStateException(
                    when (language) {
                        AppLanguage.PERSIAN -> "پاسخی برای داوری هوشمند ثبت نشده است."
                        AppLanguage.PERSIAN_SLANG -> "هنوز هیچی ننوشتی که داوری کنم! 😂"
                        AppLanguage.ENGLISH -> "No non-empty player answers to judge."
                    }
                )
            )
        }
        val prompt = AiPromptBuilder.buildJudgePrompt(
            gameVariant = gameVariant,
            targetLetter = targetLetter,
            secondaryTargetLetter = secondaryTargetLetter,
            evaluations = nonBlankEvals,
            language = language,
            aiSettings = aiSettings,
        )

        return try {
            val jsonString = executeJsonStreamWithFallback(
                operationName = "judgeRoundAnswers",
                aiSettings = aiSettings,
                schema = judgeSchema,
                prompt = prompt,
            )
            AiPromptBuilder.parseJudgeResponse(
                rawJson = jsonString,
                roundNumber = roundNumber,
                brandEn = "Gemini",
            )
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

    suspend fun generateUnbeatableBotAnswers(
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        categories: List<Category>,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<Map<Category, String>> {
        if (!aiSettings.aiEnabled) {
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.GEMINI, language))
        }
        val prompt = AiPromptBuilder.buildUnbeatableBotPrompt(
            targetLetter = targetLetter,
            secondaryTargetLetter = secondaryTargetLetter,
            gameVariant = gameVariant,
            categories = categories,
            language = language,
            aiSettings = aiSettings,
        )
        return try {
            val jsonString = executeJsonStreamWithFallback(
                operationName = "generateUnbeatableBotAnswers",
                aiSettings = aiSettings,
                schema = unbeatableBotSchema,
                prompt = prompt,
            )
            AiPromptBuilder.parseUnbeatableBotResponse(jsonString, "Gemini")
        } catch (e: TimeoutCancellationException) {
            Result.failure(formatFriendlyError(e, language))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini unbeatable opponent failed", e)
            Result.failure(formatFriendlyError(e, language))
        }
    }

    fun streamBilingualTranslate(
        query: String,
        toEnglish: Boolean,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildBilingualTranslatePrompt(
            query = query,
            toEnglish = toEnglish,
            language = language,
            aiSettings = aiSettings,
        )
        return streamPromptWithFallback("streamBilingualTranslate", prompt, language, aiSettings)
    }

    suspend fun localizePlayerNameToPersian(
        rawName: String,
        finglishBaseline: String,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<String> {
        if (!aiSettings.aiEnabled) {
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.GEMINI, language))
        }
        val prompt = AiPromptBuilder.buildPlayerNameLocalizationPrompt(
            rawName = rawName,
            finglishBaseline = finglishBaseline,
        )
        val primaryModel = createConfiguredTextModel(
            modelPreset = aiSettings.aiModelPreset,
            thinkingPreset = AiThinkingPreset.FAST,
            temperature = 0.25f,
        )
        return try {
            val raw = try {
                withTimeout(8_000L) {
                    primaryModel.generateContent(prompt).text.orEmpty()
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                currentCoroutineContext().ensureActive()
                val fallbackModel = createFallbackTextModel(0.25f)
                withTimeout(8_000L) {
                    fallbackModel.generateContent(prompt).text.orEmpty()
                }
            } catch (primaryErr: Exception) {
                currentCoroutineContext().ensureActive()
                if (!isTransientDemandError(primaryErr)) throw primaryErr
                val fallbackModel = createFallbackTextModel(0.25f)
                withTimeout(8_000L) {
                    fallbackModel.generateContent(prompt).text.orEmpty()
                }
            }
            Result.success(AiPromptBuilder.sanitizeLocalizedPlayerName(raw, finglishBaseline))
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Result.failure(formatFriendlyError(e, language))
            } else {
                throw e
            }
        } catch (e: Exception) {
            Log.w(TAG, "Gemini player-name localization fell back locally", e)
            Result.failure(formatFriendlyError(e, language))
        }
    }
}
