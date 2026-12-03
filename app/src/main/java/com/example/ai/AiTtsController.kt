package com.example.ai

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.model.AppLanguage
import java.util.Locale

class AiTtsController(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isShutDown = false

    var isReady by mutableStateOf(false)
        private set

    var isSpeaking by mutableStateOf(false)
        private set

    var activeUtteranceId by mutableStateOf<String?>(null)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    init {
        tts = TextToSpeech(appContext) { status ->
            mainHandler.post {
                if (!isShutDown) {
                    isReady = (status == TextToSpeech.SUCCESS)
                }
            }
        }.also { engine ->
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    mainHandler.post {
                        if (!isShutDown) {
                            isSpeaking = true
                            activeUtteranceId = utteranceId
                            statusMessage = null
                        }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        if (!isShutDown && activeUtteranceId == utteranceId) {
                            isSpeaking = false
                            activeUtteranceId = null
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        if (!isShutDown) {
                            isSpeaking = false
                            activeUtteranceId = null
                        }
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post {
                        if (!isShutDown) {
                            isSpeaking = false
                            activeUtteranceId = null
                        }
                    }
                }
            })
        }
    }

    fun clearStatusMessage() {
        statusMessage = null
    }

    fun isSpeakingId(utteranceId: String): Boolean = isSpeaking && activeUtteranceId == utteranceId

    fun toggleSpeak(
        utteranceId: String,
        rawText: String,
        appLanguage: AppLanguage,
    ) {
        if (isSpeakingId(utteranceId)) {
            stop()
            return
        }
        speak(utteranceId = utteranceId, rawText = rawText, appLanguage = appLanguage)
    }

    fun speak(
        utteranceId: String,
        rawText: String,
        appLanguage: AppLanguage,
    ) {
        val engine = tts
        val cleanText = sanitizeForSpeech(rawText)
        if (cleanText.isBlank()) return
        if (engine == null || !isReady) {
            statusMessage = if (appLanguage == AppLanguage.PERSIAN) {
                "موتور خواندن متن (TTS) هنوز آماده نیست."
            } else {
                "Text-to-Speech engine is still initializing."
            }
            return
        }

        val hasPersianChars = PERSIAN_CHAR_REGEX.containsMatchIn(cleanText)
        val wantsPersian = hasPersianChars || appLanguage == AppLanguage.PERSIAN
        val localeApplied = configureLanguage(engine, wantsPersian)
        if (!localeApplied) {
            statusMessage = if (appLanguage == AppLanguage.PERSIAN) {
                "بسته صوتی فارسی (TTS) روی دستگاه نصب نیست. می‌توانید در تنظیمات گوگل زبان فارسی را دانلود کنید."
            } else {
                "Persian TTS voice data is not installed on this device."
            }
            if (wantsPersian) {
                return
            }
        } else {
            statusMessage = null
        }

        activeUtteranceId = utteranceId
        isSpeaking = true
        val res = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (res != TextToSpeech.SUCCESS) {
            isSpeaking = false
            activeUtteranceId = null
            statusMessage = if (appLanguage == AppLanguage.PERSIAN) {
                "امکان پخش صوتی این متن وجود ندارد."
            } else {
                "Unable to play speech for this text."
            }
        }
    }

    fun stop() {
        tts?.stop()
        isSpeaking = false
        activeUtteranceId = null
    }

    fun shutdown() {
        isShutDown = true
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        isSpeaking = false
        activeUtteranceId = null
    }

    private fun configureLanguage(engine: TextToSpeech, wantsPersian: Boolean): Boolean {
        val candidates = if (wantsPersian) {
            listOf(Locale.forLanguageTag("fa-IR"), Locale.forLanguageTag("fa"))
        } else {
            listOf(Locale.US, Locale.ENGLISH)
        }
        for (locale in candidates) {
            val availability = engine.setLanguage(locale)
            if (availability != TextToSpeech.LANG_MISSING_DATA &&
                availability != TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                return true
            }
        }
        return false
    }

    companion object {
        private val PERSIAN_CHAR_REGEX = Regex("[\u0600-\u06FF]")

        fun sanitizeForSpeech(rawText: String): String {
            return rawText
                .replace(Regex("[*#`~_]+"), " ")
                .replace("•", "، ")
                .replace("—", "، ")
                .replace("→", " ")
                .replace("←", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}

@Composable
fun rememberAiTtsController(): AiTtsController {
    val context = LocalContext.current
    val controller = remember(context) { AiTtsController(context) }
    DisposableEffect(controller) {
        onDispose {
            controller.shutdown()
        }
    }
    return controller
}
