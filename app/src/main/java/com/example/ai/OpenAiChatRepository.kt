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
private const val OPENAI_PRIMARY_TIMEOUT_MS = 35_000L
private const val OPENAI_FALLBACK_TIMEOUT_MS = 40_000L
private const val OPENAI_CONNECT_TIMEOUT_MS = 20_000
private const val OPENAI_READ_TIMEOUT_MS = 35_000

enum class OpenAiStructuredSchema {
    WORD_FINDER,
    ROUND_JUDGE,
    UNBEATABLE_BOT,
}

class OpenAiHttpException(
    val statusCode: Int,
    val apiMessage: String,
    val errorCode: String = "",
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

        fun sanitizeApiKey(apiKey: String): String {
            var clean = apiKey.trim()
            if ((clean.startsWith("\"") && clean.endsWith("\"") && clean.length >= 2) ||
                (clean.startsWith("'") && clean.endsWith("'") && clean.length >= 2)
            ) {
                clean = clean.substring(1, clean.length - 1).trim()
            }
            if (clean.startsWith("Bearer ", ignoreCase = true)) {
                clean = clean.substring(7).trim()
            }
            return clean
        }

        fun isApiKeyConfigured(apiKey: String = BuildConfig.OPENAI_API_KEY): Boolean {
            val clean = sanitizeApiKey(apiKey)
            if (clean.isEmpty() || clean == DEFAULT_PLACEHOLDER) return false
            if (clean.startsWith("<") && clean.endsWith(">")) return false
            return true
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
            useSimpleJsonObjectFormat: Boolean = false,
        ): String {
            val resolvedModelName = modelNameOverride ?: modelPreset.modelName
            val supportsTemp = supportsTemperatureOverride ?: modelPreset.supportsTemperature

            val systemMessage = mapOf(
                "role" to "system",
                "content" to "You are the official AI assistant and referee inside an Iranian Esm Famil (اسم فامیل) Android game. Follow all formatting, script, and language instructions strictly."
            )
            val userContent = if (useSimpleJsonObjectFormat && schema != null) {
                "$prompt\nRespond ONLY with a valid JSON object matching the requested fields."
            } else {
                prompt
            }
            val userMessage = mapOf(
                "role" to "user",
                "content" to userContent,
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
                root["response_format"] = if (useSimpleJsonObjectFormat) {
                    mapOf("type" to "json_object")
                } else {
                    buildStructuredResponseFormat(schema)
                }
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
            val errObj = obj.obj("error")
            if (errObj != null) {
                val msg = errObj.optString("message").ifBlank { "OpenAI streaming error" }
                val errCode = errObj.optString("code")
                throw OpenAiHttpException(400, msg, errCode)
            }
            val choices = obj.arr("choices") ?: return null
            val firstChoice = choices.firstOrNull() as? Map<String, Any?> ?: return null
            val delta = firstChoice.obj("delta") ?: return null
            val piece = extractMessageText(delta["content"]) ?: return null
            return piece.takeIf { it.isNotEmpty() }
        }

        @Suppress("UNCHECKED_CAST")
        fun extractCompletionContent(rawBody: String): String {
            val obj = AiJsonCodec.parseObject(rawBody)
            val errObj = obj.obj("error")
            if (errObj != null) {
                throw OpenAiHttpException(
                    statusCode = 400,
                    apiMessage = errObj.optString("message"),
                    errorCode = errObj.optString("code"),
                )
            }
            val choices = obj.arr("choices")
                ?: throw IllegalStateException("ChatGPT response contained no choices.")
            val firstChoice = choices.firstOrNull() as? Map<String, Any?>
                ?: throw IllegalStateException("ChatGPT returned an empty choices array.")
            val message = firstChoice.obj("message")
                ?: throw IllegalStateException("ChatGPT response contained no message.")
            val content = extractMessageText(message["content"])?.trim()
                ?: throw IllegalStateException("ChatGPT message content was null.")
            if (content.isEmpty()) {
                throw IllegalStateException("ChatGPT returned empty content.")
            }
            return content
        }

        private fun extractMessageText(rawContent: Any?): String? {
            return when (rawContent) {
                is String -> rawContent
                is List<*> -> rawContent.mapNotNull { item ->
                    @Suppress("UNCHECKED_CAST")
                    val part = item as? Map<String, Any?> ?: return@mapNotNull null
                    part.optNullableString("text") ?: part.optNullableString("content")
                }.joinToString("")
                else -> null
            }
        }
    }

    private fun requireConfiguredKey(language: AppLanguage): String {
        val key = sanitizeApiKey(apiKeyProvider())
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

    private fun isFailoverEligible(error: Throwable): Boolean {
        val chain = generateSequence(error) { it.cause }
        if (chain.any { it is OpenAiMissingKeyException }) return false
        val httpError = chain.filterIsInstance<OpenAiHttpException>().firstOrNull()
        if (httpError != null) {
            if (httpError.statusCode == 401 || httpError.statusCode == 403) return false
            if (httpError.errorCode.equals("insufficient_quota", ignoreCase = true)) return false
            return true
        }
        return true
    }

    private fun formatFriendlyError(error: Throwable, language: AppLanguage): IllegalStateException {
        if (error is OpenAiMissingKeyException) {
            return error
        }
        val httpError = generateSequence(error) { it.cause }
            .filterIsInstance<OpenAiHttpException>()
            .firstOrNull()
        if (httpError != null) {
            val isQuotaEmpty = httpError.errorCode.equals("insufficient_quota", ignoreCase = true) ||
                httpError.apiMessage.contains("exceeded your current quota", ignoreCase = true)
            if (isQuotaEmpty) {
                return IllegalStateException(
                    if (language.isPersian) {
                        "اعتبار حساب OpenAI (شارژ یا سقف رایگان API Key) به پایان رسیده است. لطفاً صورتحساب OpenAI را بررسی کنید یا به جمنای سوئیچ کنید."
                    } else {
                        "Your OpenAI API key has insufficient quota/credits. Check OpenAI billing or switch to Gemini in Settings."
                    },
                    error,
                )
            }
            return when (httpError.statusCode) {
                401, 403 -> IllegalStateException(
                    if (language.isPersian) {
                        "کلید OPENAI_API_KEY نامعتبر است یا دسترسی مسدود شده است (${httpError.statusCode}). کلید Secrets و VPN را بررسی کنید."
                    } else {
                        "OpenAI rejected OPENAI_API_KEY (HTTP ${httpError.statusCode}). Verify your key in AI Studio Secrets or check VPN."
                    },
                    error,
                )
                429 -> IllegalStateException(
                    if (language.isPersian) {
                        "سقف درخواست لحظه‌ای ChatGPT موقتاً پر شده است (429). چند ثانیه صبر کرده و دوباره تلاش کنید."
                    } else {
                        "OpenAI rate limit reached (HTTP 429). Please retry shortly."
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
        val networkHint = error is java.net.UnknownHostException || error is java.net.ConnectException
        if (networkHint) {
            return IllegalStateException(
                if (language.isPersian) {
                    "اتصال به سرور OpenAI برقرار نشد. اینترنت و ابزار تحریم‌شکن (VPN) خود را بررسی کنید."
                } else {
                    "Could not reach OpenAI servers. Please check your internet or VPN."
                },
                error,
            )
        }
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
            instanceFollowRedirects = true
            connectTimeout = OPENAI_CONNECT_TIMEOUT_MS
            readTimeout = OPENAI_READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("Accept", acceptHeader)
            setRequestProperty("Connection", "close")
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

    private fun parseApiErrorDetails(rawError: String): Pair<String, String> {
        if (rawError.isBlank()) return "" to ""
        return runCatching {
            val errObj = AiJsonCodec.parseObject(rawError).obj("error")
            val msg = errObj?.optString("message")?.trim().orEmpty()
            val code = errObj?.optString("code")?.trim().orEmpty()
            msg to code
        }.getOrDefault(rawError.take(180) to "")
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
                val (errMsg, errCode) = parseApiErrorDetails(readErrorBody(conn))
                throw OpenAiHttpException(code, errMsg, errCode)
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
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            currentCoroutineContext().ensureActive()
            if (primaryPreset.modelName == FALLBACK_MODEL_NAME) throw e
            Log.w(TAG, "$operationName timed out on ${primaryPreset.modelName}; failing over to $FALLBACK_MODEL_NAME", e)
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
        } catch (primaryError: Exception) {
            currentCoroutineContext().ensureActive()
            if (!isFailoverEligible(primaryError)) {
                throw primaryError
            }
            Log.w(TAG, "$operationName failure on ${primaryPreset.modelName}; falling back to $FALLBACK_MODEL_NAME", primaryError)
            delay(350L)
            val fallbackStrictPayload = buildChatRequestJson(
                modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                thinkingPreset = aiSettings.aiThinkingPreset,
                creativity = aiSettings.aiCreativity,
                prompt = prompt,
                stream = false,
                schema = schema,
                modelNameOverride = FALLBACK_MODEL_NAME,
                supportsTemperatureOverride = true,
                useSimpleJsonObjectFormat = false,
            )
            try {
                withTimeout(OPENAI_FALLBACK_TIMEOUT_MS) {
                    executeJsonCompletion(apiKey, fallbackStrictPayload)
                }
            } catch (strictErr: Exception) {
                currentCoroutineContext().ensureActive()
                if (strictErr is CancellationException && strictErr !is TimeoutCancellationException) throw strictErr
                if (!isFailoverEligible(strictErr)) throw strictErr
                val fallbackJsonObjPayload = buildChatRequestJson(
                    modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                    thinkingPreset = aiSettings.aiThinkingPreset,
                    creativity = aiSettings.aiCreativity,
                    prompt = prompt,
                    stream = false,
                    schema = schema,
                    modelNameOverride = FALLBACK_MODEL_NAME,
                    supportsTemperatureOverride = true,
                    useSimpleJsonObjectFormat = true,
                )
                withTimeout(OPENAI_FALLBACK_TIMEOUT_MS) {
                    executeJsonCompletion(apiKey, fallbackJsonObjPayload)
                }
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
                    val (errMsg, errCode) = parseApiErrorDetails(readErrorBody(conn))
                    throw OpenAiHttpException(code, errMsg, errCode)
                }
                BufferedReader(InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)).use { reader ->
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val line = reader.readLine() ?: break
                        if (!line.startsWith("data:")) continue
                        val data = line.removePrefix("data:").trim()
                        if (data == "[DONE]") break
                        val piece = extractSseDelta(data)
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

        suspend fun runNonStreamingCompletion(preset: OpenAiModelPreset, timeoutMs: Long): String {
            val jsonPayload = buildChatRequestJson(
                modelPreset = preset,
                thinkingPreset = aiSettings.aiThinkingPreset,
                creativity = aiSettings.aiCreativity,
                prompt = prompt,
                stream = false,
            )
            return withTimeout(timeoutMs) {
                executeJsonCompletion(apiKey, jsonPayload)
            }
        }

        if (!primaryPreset.supportsTemperature) {
            // Reasoning models like o4-mini frequently reject SSE streaming on standard tiers;
            // execute directly in non-streaming mode with fallback to gpt-4o-mini.
            try {
                val text = runNonStreamingCompletion(primaryPreset, OPENAI_PRIMARY_TIMEOUT_MS)
                accumulated.append(text)
                emit(text)
                return@flow
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                currentCoroutineContext().ensureActive()
                val text = runNonStreamingCompletion(OpenAiModelPreset.GPT_4O_MINI, OPENAI_FALLBACK_TIMEOUT_MS)
                accumulated.append(text)
                emit(text)
                return@flow
            } catch (primaryErr: Exception) {
                currentCoroutineContext().ensureActive()
                if (!isFailoverEligible(primaryErr)) throw primaryErr
                Log.w(TAG, "$operationName non-stream on ${primaryPreset.modelName} failed; failing over to $FALLBACK_MODEL_NAME", primaryErr)
                delay(350L)
                val text = runNonStreamingCompletion(OpenAiModelPreset.GPT_4O_MINI, OPENAI_FALLBACK_TIMEOUT_MS)
                accumulated.append(text)
                emit(text)
                return@flow
            }
        }

        val primaryPayload = buildChatRequestJson(
            modelPreset = primaryPreset,
            thinkingPreset = aiSettings.aiThinkingPreset,
            creativity = aiSettings.aiCreativity,
            prompt = prompt,
            stream = true,
        )

        var needsFallback = false
        var lastError: Throwable? = null

        try {
            withTimeout(OPENAI_PRIMARY_TIMEOUT_MS) {
                runSseStream(primaryPayload)
            }
            if (accumulated.isBlank()) {
                needsFallback = true
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            currentCoroutineContext().ensureActive()
            if (accumulated.isNotEmpty()) return@flow
            needsFallback = true
            lastError = e
        } catch (primaryError: Exception) {
            currentCoroutineContext().ensureActive()
            if (accumulated.isNotEmpty()) return@flow
            if (!isFailoverEligible(primaryError)) {
                throw primaryError
            }
            needsFallback = true
            lastError = primaryError
        }

        if (needsFallback) {
            Log.w(TAG, "$operationName SSE fallback triggered (${primaryPreset.modelName} -> non-stream / $FALLBACK_MODEL_NAME)", lastError)
            delay(300L)
            // First try non-streaming on primary model if it failed streaming, else directly gpt-4o-mini
            val fallbackModel = if (lastError is OpenAiHttpException && primaryPreset.modelName != FALLBACK_MODEL_NAME) {
                OpenAiModelPreset.GPT_4O_MINI
            } else {
                primaryPreset
            }
            try {
                val text = runNonStreamingCompletion(fallbackModel, OPENAI_FALLBACK_TIMEOUT_MS)
                accumulated.append(text)
                emit(text)
            } catch (secondError: Exception) {
                currentCoroutineContext().ensureActive()
                if (secondError is CancellationException && secondError !is TimeoutCancellationException) throw secondError
                if (!isFailoverEligible(secondError) || fallbackModel == OpenAiModelPreset.GPT_4O_MINI) {
                    throw secondError
                }
                val text = runNonStreamingCompletion(OpenAiModelPreset.GPT_4O_MINI, OPENAI_FALLBACK_TIMEOUT_MS)
                accumulated.append(text)
                emit(text)
            }
        }

        if (accumulated.isBlank()) {
            throw IllegalStateException("ChatGPT returned an empty response.")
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
        return streamChatCompletion("streamAboutChangelogBatchSummary", prompt, language, aiSettings)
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

    suspend fun localizePlayerNameToPersian(
        rawName: String,
        finglishBaseline: String,
        language: AppLanguage,
        aiSettings: GameSettings = GameSettings(),
    ): Result<String> {
        if (!aiSettings.aiEnabled) {
            return Result.failure(AiPromptBuilder.disabledErrorResult(AiProvider.CHATGPT, language))
        }
        val prompt = AiPromptBuilder.buildPlayerNameLocalizationPrompt(
            rawName = rawName,
            finglishBaseline = finglishBaseline,
        )
        return try {
            val apiKey = requireConfiguredKey(language)
            val primaryPreset = aiSettings.openAiModelPreset
            val primaryPayload = buildChatRequestJson(
                modelPreset = primaryPreset,
                thinkingPreset = AiThinkingPreset.FAST,
                creativity = 0.25f,
                prompt = prompt,
                stream = false,
            )
            val raw = try {
                withTimeout(8_000L) {
                    executeJsonCompletion(apiKey, primaryPayload)
                }
            } catch (e: CancellationException) {
                if (e !is TimeoutCancellationException) throw e
                currentCoroutineContext().ensureActive()
                val fallbackPayload = buildChatRequestJson(
                    modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                    thinkingPreset = AiThinkingPreset.FAST,
                    creativity = 0.25f,
                    prompt = prompt,
                    stream = false,
                    modelNameOverride = FALLBACK_MODEL_NAME,
                    supportsTemperatureOverride = true,
                )
                withTimeout(8_000L) {
                    executeJsonCompletion(apiKey, fallbackPayload)
                }
            } catch (primaryErr: Exception) {
                currentCoroutineContext().ensureActive()
                if (!isFailoverEligible(primaryErr) || primaryPreset.modelName == FALLBACK_MODEL_NAME) {
                    throw primaryErr
                }
                val fallbackPayload = buildChatRequestJson(
                    modelPreset = OpenAiModelPreset.GPT_4O_MINI,
                    thinkingPreset = AiThinkingPreset.FAST,
                    creativity = 0.25f,
                    prompt = prompt,
                    stream = false,
                    modelNameOverride = FALLBACK_MODEL_NAME,
                    supportsTemperatureOverride = true,
                )
                withTimeout(8_000L) {
                    executeJsonCompletion(apiKey, fallbackPayload)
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
            Log.w(TAG, "ChatGPT player-name localization fell back locally", e)
            Result.failure(formatFriendlyError(e, language))
        }
    }
}
