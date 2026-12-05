package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.model.AiProvider
import com.example.model.AiThinkingPreset
import com.example.model.AppLanguage
import com.example.model.AppStats
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.GameSettings
import com.example.model.GameVariant
import com.example.model.OpenAiModelPreset
import com.example.model.PlayerAnalyticsState
import com.example.model.PlayerReportSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import com.example.ai.AiJsonCodec.arr
import com.example.ai.AiJsonCodec.obj
import com.example.ai.AiJsonCodec.optNullableString
import com.example.ai.AiJsonCodec.optString
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.nio.charset.StandardCharsets

private const val TAG = "OpenAiChatRepository"
private const val OPENAI_PRIMARY_TIMEOUT_MS = 28_000L
private const val OPENAI_FALLBACK_TIMEOUT_MS = 35_000L
private const val OPENAI_CONNECT_TIMEOUT_MS = 18_000
private const val OPENAI_READ_TIMEOUT_MS = 30_000

enum class OpenAiStructuredSchema {
    WORD_FINDER,
    ROUND_JUDGE,
    UNBEATABLE_BOT,
}

class OpenAiHttpException(
    val statusCode: Int,
    val apiMessage: String,
) : IllegalStateException("OpenAI HTTP $statusCode: $apiMessage")

class OpenAiMissingKeyException(
    message: String,
) : IllegalStateException(message)

class OpenAiChatRepository(
    private val apiKeyProvider: () -> String = { BuildConfig.OPENAI_API_KEY },
) {

    companion object {
        const val CHAT_COMPLETIONS_URL = "https://api.openai.com/v1/chat/completions"
        const val FALLBACK_MODEL_NAME = "gpt-4o-mini"
        private const val DEFAULT_PLACEHOLDER = "OPENAI_API_KEY_DEFAULT_VALUE"

        fun isApiKeyConfigured(apiKey: String = BuildConfig.OPENAI_API_KEY): Boolean {
            val clean = apiKey.trim()
            return clean.isNotEmpty() && clean != DEFAULT_PLACEHOLDER
        }

        fun resolveReasoningEffort(preset: AiThinkingPreset): String {
            return when (preset) {
                AiThinkingPreset.FAST -> "low"
                AiThinkingPreset.BALANCED -> "medium"
                AiThinkingPreset.DEEP -> "high"
            }
        }

        fun buildChatRequestJson(
            modelPreset: OpenAiModelPreset,
            thinkingPreset: AiThinkingPreset,
            creativity: Float,
            prompt: String,
            stream: Boolean,
            schema: OpenAiStructuredSchema? = null,
            modelNameOverride: String? = null,
            supportsTemperatureOverride: Boolean? = null,
        ): String {
            val resolvedModelName = modelNameOverride ?: modelPreset.modelName
            val supportsTemp = supportsTemperatureOverride ?: modelPreset.supportsTemperature

            val systemMessage = mapOf(
                "role" to "system",
                "content" to "You are the official AI assistant and referee inside an Iranian Esm Famil (اسم فامیل) Android game. Follow all formatting, script, and language instructions strictly."
            )
            val userMessage = mapOf(
                "role" to "user",
                "content" to prompt,
            )

            val root = linkedMapOf<String, Any?>(
                "model" to resolvedModelName,
                "stream" to stream,
                "messages" to listOf(systemMessage, userMessage),
            )

            if (supportsTemp) {
                root["temperature"] = creativity.coerceIn(0.2f, 1.2f).toDouble()
                root["max_tokens"] = if (schema != null) 4096 else 2048
            } else {
                root["reasoning_effort"] = resolveReasoningEffort(thinkingPreset)
                root["max_completion_tokens"] = 4096
            }

            if (schema != null) {
                root["response_format"] = buildStructuredResponseFormat(schema)
            }

            return AiJsonCodec.encode(root)
        }

        private fun buildStructuredResponseFormat(schema: OpenAiStructuredSchema): Map<String, Any?> {
            val schemaDef = when (schema) {
                OpenAiStructuredSchema.WORD_FINDER -> {
                    val itemProps = linkedMapOf(
                        "categoryId" to mapOf("type" to "string"),
                        "categoryTitle" to mapOf("type" to "string"),
                        "word" to mapOf("type" to "string"),
                        "note" to mapOf("type" to "string"),
                    )
                    val itemSchema = linkedMapOf<String, Any?>(
                        "type" to "object",
                        "properties" to itemProps,
                        "required" to listOf("categoryId", "categoryTitle", "word", "note"),
                        "additionalProperties" to false,
                    )

                    val rootProps = linkedMapOf<String, Any?>(
                        "strategyTip" to mapOf("type" to "string"),
                        "suggestions" to linkedMapOf(
                            "type" to "array",
                            "items" to itemSchema,
                        ),
                    )
                    linkedMapOf<String, Any?>(
                        "type" to "object",
                        "properties" to rootProps,
                        "required" to listOf("strategyTip", "suggestions"),
                        "additionalProperties" to false,
                    )
                }

                OpenAiStructuredSchema.ROUND_JUDGE -> {
                    val verdictProps = linkedMapOf(
                        "categoryId" to mapOf("type" to "string"),
                        "isValid" to mapOf("type" to "boolean"),
                        "reason" to mapOf("type" to "string"),
                    )
                    val verdictSchema = linkedMapOf<String, Any?>(
                        "type" to "object",
                        "properties" to verdictProps,
                        "required" to listOf("categoryId", "isValid", "reason"),
                        "additionalProperties" to false,
                    )

                    val rootProps = linkedMapOf<String, Any?>(
                        "summary" to mapOf("type" to "string"),
                        "verdicts" to linkedMapOf(
                            "type" to "array",
                            "items" to verdictSchema,
                        ),
                    )
                    linkedMapOf<String, Any?>(
                        "type" to "object",
                        "properties" to rootProps,
                        "required" to listOf("summary", "verdicts"),
                        "additionalProperties" to false,
                    )
                }

                OpenAiStructuredSchema.UNBEATABLE_BOT -> {
                    val itemProps = linkedMapOf(
                        "categoryId" to mapOf("type" to "string"),
                        "word" to mapOf("type" to "string"),
                    )
                    val itemSchema = linkedMapOf<String, Any?>(
                        "type" to "object",
                        "properties" to itemProps,
                        "required" to listOf("categoryId", "word"),
                        "additionalProperties" to false,
                    )
                    val rootProps = linkedMapOf<String, Any?>(
                        "answers" to linkedMapOf(
                            "type" to "array",
                            "items" to itemSchema,
                        ),
                    )
                    linkedMapOf<String, Any?>(
                        "type" to "object",
                        "properties" to rootProps,
                        "required" to listOf("answers"),
                        "additionalProperties" to false,
                    )
                }
            }

            val schemaName = when (schema) {
                OpenAiStructuredSchema.WORD_FINDER -> "word_finder_response"
                OpenAiStructuredSchema.ROUND_JUDGE -> "round_judge_response"
                OpenAiStructuredSchema.UNBEATABLE_BOT -> "unbeatable_bot_response"
            }

            return linkedMapOf(
                "type" to "json_schema",
                "json_schema" to linkedMapOf(
                    "name" to schemaName,
                    "strict" to true,
                    "schema" to schemaDef,
                ),
            )
        }

        @Suppress("UNCHECKED_CAST")
        fun extractSseDelta(dataPayload: String): String? {
            val trimmed = dataPayload.trim()
            if (trimmed.isEmpty() || trimmed == "[DONE]") return null
            val obj = AiJsonCodec.parseObject(trimmed)
            val choices = obj.arr("choices") ?: return null
            val firstChoice = choices.firstOrNull() as? Map<String, Any?> ?: return null
            val delta = firstChoice.obj("delta") ?: return null
            val piece = delta.optNullableString("content") ?: return null
            return piece.takeIf { it.isNotEmpty() }
        }

        @Suppress("UNCHECKED_CAST")
        fun extractCompletionContent(rawBody: String): String {
            val obj = AiJsonCodec.parseObject(rawBody)
            val choices = obj.arr("choices")
                ?: throw IllegalStateException("ChatGPT response contained no choices.")
            val firstChoice = choices.firstOrNull() as? Map<String, Any?>
                ?: throw IllegalStateException("ChatGPT returned an empty choices array.")
            val message = firstChoice.obj("message")
                ?: throw IllegalStateException("ChatGPT response contained no message.")
            val content = message.optNullableString("content")?.trim()
                ?: throw IllegalStateException("ChatGPT message content was null.")
            if (content.isEmpty()) {
                throw IllegalStateException("ChatGPT returned empty content.")
            }
            return content
        }
    }

    private fun requireConfiguredKey(language: AppLanguage): String {
        val key = apiKeyProvider().trim()
        if (!isApiKeyConfigured(key)) {
            throw OpenAiMissingKeyException(
                if (language.isPersian) {
                    "کلید OpenAI (OPENAI_API_KEY) در بخش Secrets پنل AI Studio تنظیم نشده است. برای استفاده از ChatGPT، کلید را در Secrets وارد کنید یا در تنظیمات به جمنای برگردید."
                } else {
                    "OPENAI_API_KEY is not configured in the AI Studio Secrets panel. Add it to Secrets or switch AI provider to Gemini in Settings."
                }
            )
        }
        return key
    }

    private fun isTransientError(error: Throwable): Boolean {
        val chain = generateSequence(error) { it.cause }
        if (chain.any { it is TimeoutCancellationException || it is SocketTimeoutException }) {
            return true
        }
        val httpError = chain.filterIsInstance<OpenAiHttpException>().firstOrNull()
        if (httpError != null) {
            return httpError.statusCode == 429 || httpError.statusCode in 500..599
        }
        val msg = chain.mapNotNull { it.message }.joinToString(" ").lowercase()
        if ("400" in msg || "401" in msg || "403" in msg || "404" in msg) {
            return false
        }
        return "rate limit" in msg ||
            "overloaded" in msg ||
            "temporarily" in msg ||
            "timeout" in msg ||
            "429" in msg ||
            "503" in msg ||
            "504" in msg
    }

    private fun formatFriendlyError(error: Throwable, language: AppLanguage): IllegalStateException {
        if (error is OpenAiMissingKeyException) {
            return error
        }
        val httpError = generateSequence(error) { it.cause }
            .filterIsInstance<OpenAiHttpException>()
            .firstOrNull()
        if (httpError != null) {
            return when (httpError.statusCode) {
                401, 403 -> IllegalStateException(
                    if (language.isPersian) {
                        "کلید OPENAI_API_KEY نامعتبر است یا مجوز دسترسی به مدل را ندارد. کلید Secrets و VPN را بررسی کنید."
                    } else {
                        "OpenAI rejected OPENAI_API_KEY (HTTP ${httpError.statusCode}). Verify your key in AI Studio Secrets."
                    },
                    error,
                )
                429 -> IllegalStateException(
                    if (language.isPersian) {
                        "سقف درخواست یا اعتبار ChatGPT موقتاً پر شده است (429). چند لحظه صبر کرده و دوباره تلاش کنید."
                    } else {
                        "OpenAI rate limit or quota reached (HTTP 429). Please retry shortly or check usage."
                    },
                    error,
                )
                else -> IllegalStateException(
                    if (language.isPersian) {
                        "خطای سرویس ChatGPT (${httpError.statusCode}): ${httpError.apiMessage.ifBlank { "ارتباط برقرار نشد" }}"
                    } else {
                        "ChatGPT error (HTTP ${httpError.statusCode}): ${httpError.apiMessage}"
                    },
                    error,
                )
            }
        }

        if (error is TimeoutCancellationException || error is SocketTimeoutException) {
            return IllegalStateException(
                if (language.isPersian) {
                    "زمان پاسخ‌دهی ChatGPT تمام شد. وضعیت اینترنت و تحریم‌شکن (VPN) را بررسی کنید."
                } else {
                    "ChatGPT request timed out. Please check your connection or VPN and retry."
                },
                error,
            )
        }

        val raw = error.localizedMessage?.takeIf { it.isNotBlank() }
        return IllegalStateException(
            raw ?: if (language.isPersian) {
                "خطا در برقراری ارتباط با ChatGPT. اتصال اینترنت یا VPN را بررسی کنید."
            } else {
                "Failed to connect to ChatGPT. Please check your internet or VPN."
            },
            error,
        )
    }

    private fun openPostConnection(
        apiKey: String,
        payloadJson: String,
        acceptHeader: String,
    ): HttpURLConnection {
        val conn = (URL(CHAT_COMPLETIONS_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            doInput = true
            useCaches = false
            connectTimeout = OPENAI_CONNECT_TIMEOUT_MS
            readTimeout = OPENAI_READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", acceptHeader)
        }
        OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
            writer.write(payloadJson)
            writer.flush()
        }
        return conn
    }

    private fun readErrorBody(conn: HttpURLConnection): String {
        val stream = conn.errorStream ?: return ""
        return runCatching {
            BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { it.readText() }
        }.getOrDefault("")
    }

    private fun parseApiErrorMessage(rawError: String): String {
        if (rawError.isBlank()) return ""
        return runCatching {
            AiJsonCodec.parseObject(rawError).obj("error")?.optString("message")?.trim().orEmpty()
        }.getOrDefault(rawError.take(180))
    }

    private suspend fun executeJsonCompletion(
        apiKey: String,
        payloadJson: String,
    ): String = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = openPostConnection(apiKey, payloadJson, "application/json")
            currentCoroutineContext().ensureActive()
            val code = conn.responseCode
            if (code !in 200..299) {
                val errMsg = parseApiErrorMessage(readErrorBody(conn))
                throw OpenAiHttpException(code, errMsg)
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use {
                it.readText()
            }
            extractCompletionContent(body)
        } finally {
            conn?.disconnect()
        }
    }

    private suspend fun executeJsonWithFallback(
        operationName: String,
        aiSettings: GameSettings,
        schema: OpenAiStructuredSchema,
        prompt: String,
        language: AppLanguage,
    ): String {
        val apiKey = requireConfiguredKey(language)
        val primaryPreset = aiSettings.openAiModelPreset
        val primaryPayload = buildChatRequestJson(
            modelPreset = primaryPreset,
            thinkingPreset = aiSettings.aiThinkingPreset,
            creativity = aiSettings.aiCreativity,
            prompt = prompt,
            stream = false,
            schema = schema,
        )

        return try {
            withTimeout(OPENAI_PRIMARY_TIMEOUT_MS) {
                executeJsonCompletion(apiKey, primaryPayload)
            }
        } catch (t: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (primaryPreset.modelName == FALLBACK_MODEL_NAME) throw t
            Log.w(TAG, "$operationName timed out on ${primaryPreset.modelName}; failing over to $FALLBACK_MODEL_NAME", t)
            delay(350L)
            val fallbackPayload = buildChatRequestJson(
                modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                thinkingPreset = aiSettings.aiThinkingPreset,
                creativity = aiSettings.aiCreativity,
                prompt = prompt,
                stream = false,
                schema = schema,
                modelNameOverride = FALLBACK_MODEL_NAME,
                supportsTemperatureOverride = true,
            )
            withTimeout(OPENAI_FALLBACK_TIMEOUT_MS) {
                executeJsonCompletion(apiKey, fallbackPayload)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            currentCoroutineContext().ensureActive()
            if (!isTransientError(primaryError) || primaryPreset.modelName == FALLBACK_MODEL_NAME) {
                throw primaryError
            }
            Log.w(TAG, "$operationName transient failure on ${primaryPreset.modelName}; failing over to $FALLBACK_MODEL_NAME", primaryError)
            delay(450L)
            val fallbackPayload = buildChatRequestJson(
                modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                thinkingPreset = aiSettings.aiThinkingPreset,
                creativity = aiSettings.aiCreativity,
                prompt = prompt,
                stream = false,
                schema = schema,
                modelNameOverride = FALLBACK_MODEL_NAME,
                supportsTemperatureOverride = true,
            )
            withTimeout(OPENAI_FALLBACK_TIMEOUT_MS) {
                executeJsonCompletion(apiKey, fallbackPayload)
            }
        }
    }

    private fun streamChatCompletion(
        operationName: String,
        prompt: String,
        language: AppLanguage,
        aiSettings: GameSettings,
    ): Flow<String> = flow {
        if (!aiSettings.aiEnabled) {
            throw AiPromptBuilder.disabledErrorResult(AiProvider.CHATGPT, language)
        }
        val apiKey = requireConfiguredKey(language)
        val primaryPreset = aiSettings.openAiModelPreset
        val accumulated = StringBuilder()

        suspend fun runSseStream(payloadJson: String) {
            var conn: HttpURLConnection? = null
            try {
                conn = openPostConnection(apiKey, payloadJson, "text/event-stream")
                currentCoroutineContext().ensureActive()
                val code = conn.responseCode
                if (code !in 200..299) {
                    val errMsg = parseApiErrorMessage(readErrorBody(conn))
                    throw OpenAiHttpException(code, errMsg)
                }
                BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { reader ->
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val line = reader.readLine() ?: break
                        if (!line.startsWith("data:")) continue
                        val data = line.removePrefix("data:").trim()
                        if (data == "[DONE]") break
                        val piece = runCatching { extractSseDelta(data) }.getOrNull()
                        if (!piece.isNullOrEmpty()) {
                            accumulated.append(piece)
                            emit(accumulated.toString())
                        }
                    }
                }
            } finally {
                conn?.disconnect()
            }
        }

        val primaryPayload = buildChatRequestJson(
            modelPreset = primaryPreset,
            thinkingPreset = aiSettings.aiThinkingPreset,
            creativity = aiSettings.aiCreativity,
            prompt = prompt,
            stream = true,
        )

        try {
            withTimeout(OPENAI_PRIMARY_TIMEOUT_MS) {
                runSseStream(primaryPayload)
            }
        } catch (t: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (accumulated.isNotEmpty() || primaryPreset.modelName == FALLBACK_MODEL_NAME) {
                throw t
            }
            Log.w(TAG, "$operationName SSE timed out on ${primaryPreset.modelName}; falling back to $FALLBACK_MODEL_NAME", t)
            delay(350L)
            val fallbackPayload = buildChatRequestJson(
                modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                thinkingPreset = aiSettings.aiThinkingPreset,
                creativity = aiSettings.aiCreativity,
                prompt = prompt,
                stream = true,
                modelNameOverride = FALLBACK_MODEL_NAME,
                supportsTemperatureOverride = true,
            )
            withTimeout(OPENAI_FALLBACK_TIMEOUT_MS) {
                runSseStream(fallbackPayload)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            currentCoroutineContext().ensureActive()
            if (accumulated.isNotEmpty() || !isTransientError(primaryError) || primaryPreset.modelName == FALLBACK_MODEL_NAME) {
                throw primaryError
            }
            Log.w(TAG, "$operationName SSE transient error on ${primaryPreset.modelName}; falling back to $FALLBACK_MODEL_NAME", primaryError)
            delay(450L)
            val fallbackPayload = buildChatRequestJson(
                modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                thinkingPreset = aiSettings.aiThinkingPreset,
                creativity = aiSettings.aiCreativity,
                prompt = prompt,
                stream = true,
                modelNameOverride = FALLBACK_MODEL_NAME,
                supportsTemperatureOverride = true,
            )
            withTimeout(OPENAI_FALLBACK_TIMEOUT_MS) {
                runSseStream(fallbackPayload)
            }
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("ChatGPT returned an empty stream.")
        }
    }.flowOn(Dispatchers.IO).catch { err ->
        if (err is CancellationException && err !is TimeoutCancellationException) {
            throw err
        }
        Log.e(TAG, "$operationName ChatGPT streaming failed", err)
        throw formatFriendlyError(err, language)
    }

    suspend fun suggestWords(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<GeminiWordFinderUiState.Success> {
        if (!aiSettings.aiEnabled) {
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.CHATGPT, language))
        }
        val prompt = AiPromptBuilder.buildWordFinderPrompt(
            targetLetter = targetLetter,
            scriptModeLabel = scriptModeLabel,
            categoryFilter = categoryFilter,
            language = language,
            aiSettings = aiSettings,
        )
        return try {
            val rawJson = executeJsonWithFallback(
                operationName = "suggestWords",
                aiSettings = aiSettings,
                schema = OpenAiStructuredSchema.WORD_FINDER,
                prompt = prompt,
                language = language,
            )
            AiPromptBuilder.parseWordFinderResponse(
                rawJson = rawJson,
                targetLetter = targetLetter,
                scriptModeLabel = scriptModeLabel,
                categoryFilter = categoryFilter,
                brandEn = "ChatGPT",
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(formatFriendlyError(e, language))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "ChatGPT word suggestion failed", e)
            Result.failure(formatFriendlyError(e, language))
        }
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
        return streamChatCompletion("streamLetterCoach", prompt, language, aiSettings)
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
        return streamChatCompletion("streamReportCardCoach", prompt, language, aiSettings)
    }

    fun streamAboutFeaturesSummary(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildAboutFeaturesSummaryPrompt(
            providerBrandEn = "ChatGPT",
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamChatCompletion("streamAboutFeaturesSummary", prompt, language, aiSettings)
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
        return streamChatCompletion("streamAboutChangelogSummary", prompt, language, aiSettings)
    }

    fun streamAboutNextVersionPrediction(
        language: AppLanguage,
        stats: AppStats = AppStats(),
        aiSettings: GameSettings = GameSettings(),
    ): Flow<String> {
        val prompt = AiPromptBuilder.buildAboutNextVersionPredictionPrompt(
            providerBrandEn = "ChatGPT",
            language = language,
            stats = stats,
            aiSettings = aiSettings,
        )
        return streamChatCompletion("streamAboutNextVersionPrediction", prompt, language, aiSettings)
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
        return streamChatCompletion("streamAboutPrivacySummary", prompt, language, aiSettings)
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
        return streamChatCompletion("streamGuideAssistant", prompt, language, aiSettings)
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
        return streamChatCompletion("streamSettingsAdvisor", prompt, language, settings)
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
            providerBrandEn = "ChatGPT",
            targetLetter = targetLetter,
            secondaryTargetLetter = secondaryTargetLetter,
            gameVariant = gameVariant,
            emptyCategories = emptyCategories,
            language = language,
            aiSettings = aiSettings,
        )
        return streamChatCompletion("streamSoloRoundHelper", prompt, language, aiSettings)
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
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.CHATGPT, language))
        }
        val nonBlankEvals = evaluations.filter { it.playerAnswer.isNotBlank() }
        if (nonBlankEvals.isEmpty()) {
            return Result.failure(
                IllegalStateException(
                    when (language) {
                        AppLanguage.PERSIAN -> "پاسخی برای داوری هوشمند ثبت نشده است."
                        AppLanguage.PERSIAN_SLANG -> "هنوز چیزی ننوشتی که داور نظر بده! 😂"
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
            val rawJson = executeJsonWithFallback(
                operationName = "judgeRoundAnswers",
                aiSettings = aiSettings,
                schema = OpenAiStructuredSchema.ROUND_JUDGE,
                prompt = prompt,
                language = language,
            )
            AiPromptBuilder.parseJudgeResponse(
                rawJson = rawJson,
                roundNumber = roundNumber,
                brandEn = "ChatGPT",
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(formatFriendlyError(e, language))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "ChatGPT judging failed", e)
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
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.CHATGPT, language))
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
            val rawJson = executeJsonWithFallback(
                operationName = "generateUnbeatableBotAnswers",
                aiSettings = aiSettings,
                schema = OpenAiStructuredSchema.UNBEATABLE_BOT,
                prompt = prompt,
                language = language,
            )
            AiPromptBuilder.parseUnbeatableBotResponse(rawJson, "ChatGPT")
        } catch (e: TimeoutCancellationException) {
            Result.failure(formatFriendlyError(e, language))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "ChatGPT unbeatable opponent failed", e)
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
        return streamChatCompletion("streamBilingualTranslate", prompt, language, aiSettings)
    }
}
