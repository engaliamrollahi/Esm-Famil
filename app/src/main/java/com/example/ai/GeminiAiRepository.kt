package com.example.ai

import android.util.Log
import com.example.data.VariantTextHelper
import com.example.model.AppLanguage
import com.example.model.Category
import com.example.model.CategoryEvaluation
import com.example.model.GameVariant
import com.example.ui.localization.title
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiRepository"
private const val GEMINI_PRIMARY_MODEL = "gemini-3.8-flash"
private const val GEMINI_FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val GEMINI_TIMEOUT_MS = 60_000L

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

class GeminiAiRepository {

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

    private val wordFinderPrimaryModel by lazy {
        createJsonModel(GEMINI_PRIMARY_MODEL, wordFinderSchema)
    }

    private val wordFinderFallbackModel by lazy {
        createJsonModel(GEMINI_FALLBACK_MODEL, wordFinderSchema)
    }

    private val judgePrimaryModel by lazy {
        createJsonModel(GEMINI_PRIMARY_MODEL, judgeSchema)
    }

    private val judgeFallbackModel by lazy {
        createJsonModel(GEMINI_FALLBACK_MODEL, judgeSchema)
    }

    private val coachStreamPrimaryModel by lazy {
        Firebase.ai.generativeModel(modelName = GEMINI_PRIMARY_MODEL)
    }

    private val coachStreamFallbackModel by lazy {
        Firebase.ai.generativeModel(modelName = GEMINI_FALLBACK_MODEL)
    }

    private fun createJsonModel(modelName: String, schema: Schema): GenerativeModel {
        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = config,
        )
    }

    private fun isTransientDemandError(error: Throwable): Boolean {
        val msg = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()
        val typeName = error::class.java.simpleName.lowercase()
        return "high demand" in msg ||
            "overloaded" in msg ||
            "unavailable" in msg ||
            "resource_exhausted" in msg ||
            "try again later" in msg ||
            "spikes in demand" in msg ||
            "503" in msg ||
            "429" in msg ||
            "serviceunavailable" in typeName ||
            "quotaexceeded" in typeName
    }

    private suspend fun <T> executeWithHighDemandFallback(
        operationName: String,
        primaryCall: suspend () -> T,
        fallbackCall: suspend () -> T,
    ): T {
        return try {
            primaryCall()
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            if (!isTransientDemandError(primaryError)) {
                throw primaryError
            }
            Log.w(TAG, "$operationName hit demand spike on $GEMINI_PRIMARY_MODEL; failing over to $GEMINI_FALLBACK_MODEL", primaryError)
            delay(450L)
            try {
                fallbackCall()
            } catch (e: CancellationException) {
                throw e
            } catch (fallbackError: Exception) {
                if (!isTransientDemandError(fallbackError)) {
                    throw fallbackError
                }
                Log.w(TAG, "$operationName retrying $GEMINI_FALLBACK_MODEL after transient error", fallbackError)
                delay(1_200L)
                fallbackCall()
            }
        }
    }

    private fun formatFriendlyError(error: Throwable, language: AppLanguage): IllegalStateException {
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
                "خطا در برقراری ارتباط با Gemini. اتصال اینترنت را بررسی کنید."
            } else {
                "Failed to connect to Gemini. Please check your connection."
            },
            error,
        )
    }

    suspend fun suggestWords(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
    ): Result<GeminiWordFinderUiState.Success> {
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
            Only return real, verifiable names/nouns/places.
            Categories:
            $categoriesPrompt
        """.trimIndent()

        return try {
            val response = withTimeout(GEMINI_TIMEOUT_MS) {
                executeWithHighDemandFallback(
                    operationName = "suggestWords",
                    primaryCall = { wordFinderPrimaryModel.generateContent(prompt) },
                    fallbackCall = { wordFinderFallbackModel.generateContent(prompt) },
                )
            }
            val jsonString = response.text
            if (jsonString.isNullOrBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty response."))
            }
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
            Result.failure(
                IllegalStateException(
                    if (language == AppLanguage.PERSIAN) {
                        "درخواست به Gemini بیش از حد طول کشید (۶۰ ثانیه). لطفاً دوباره تلاش کنید."
                    } else {
                        "Gemini request timed out after 60 seconds. Please try again."
                    }
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini word suggestion failed", e)
            Result.failure(formatFriendlyError(e, language))
        }
    }

    fun streamLetterCoach(
        targetLetter: String,
        scriptModeLabel: String,
        categoryFilter: Category?,
        language: AppLanguage,
    ): Flow<String> = flow {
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
            Keep the entire response under 90 words as clean short bullet lines without markdown headings.
        """.trimIndent()

        val accumulated = StringBuilder()
        withTimeout(GEMINI_TIMEOUT_MS) {
            try {
                coachStreamPrimaryModel.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text.orEmpty()
                    if (text.isNotEmpty()) {
                        accumulated.append(text)
                        emit(accumulated.toString())
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (primaryErr: Exception) {
                if (accumulated.isNotEmpty() || !isTransientDemandError(primaryErr)) {
                    throw primaryErr
                }
                Log.w(TAG, "streamLetterCoach hit demand spike on $GEMINI_PRIMARY_MODEL; falling back to $GEMINI_FALLBACK_MODEL", primaryErr)
                delay(450L)
                coachStreamFallbackModel.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text.orEmpty()
                    if (text.isNotEmpty()) {
                        accumulated.append(text)
                        emit(accumulated.toString())
                    }
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("Gemini returned an empty stream.")
        }
    }.catch { err ->
        if (err is CancellationException && err !is TimeoutCancellationException) {
            throw err
        }
        Log.e(TAG, "Gemini streaming failed", err)
        throw formatFriendlyError(err, language)
    }

    suspend fun judgeRoundAnswers(
        roundNumber: Int,
        targetLetter: String,
        secondaryTargetLetter: String?,
        gameVariant: GameVariant,
        evaluations: List<CategoryEvaluation>,
        language: AppLanguage,
    ): Result<GeminiJudgeUiState.Success> {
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
            Response language for summary and reason: $langLabel.
            Evaluate each player answer below strictly yet fairly (accept real Persian/English proper nouns, dishes, movies, cities, animals, etc., even if uncommon, and reject gibberish, non-matching categories, or wrong starting letters):
            $answersBlock
        """.trimIndent()

        return try {
            val response = withTimeout(GEMINI_TIMEOUT_MS) {
                executeWithHighDemandFallback(
                    operationName = "judgeRoundAnswers",
                    primaryCall = { judgePrimaryModel.generateContent(prompt) },
                    fallbackCall = { judgeFallbackModel.generateContent(prompt) },
                )
            }
            val jsonString = response.text
            if (jsonString.isNullOrBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty judgement."))
            }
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
            Result.failure(
                IllegalStateException(
                    if (language == AppLanguage.PERSIAN) {
                        "زمان داوری Gemini به پایان رسید (۶۰ ثانیه). لطفاً دوباره تلاش کنید."
                    } else {
                        "Gemini judgement timed out after 60 seconds. Please try again."
                    }
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini judging failed", e)
            Result.failure(formatFriendlyError(e, language))
        }
    }
}
