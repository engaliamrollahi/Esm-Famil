package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.model.AiSpeechTone
import com.example.model.AiTtsGender
import com.example.model.AiTtsLanguage
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.SpeechMetadata
import com.google.firebase.ai.type.TextPart
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.net.ConnectException
import java.net.UnknownHostException
import java.util.Locale
import kotlin.coroutines.resume

private const val TTS_TAG = "AiTtsController"
private const val PRIMARY_TTS_MODEL = "gemini-3.8-flash-tts"
private const val FALLBACK_TTS_MODEL = "gemini-3.8-flash-lite-tts"
private const val TTS_SAMPLE_RATE_HZ = 24_000
private const val PRIMARY_TTS_TIMEOUT_MS = 20_000L
private const val FALLBACK_TTS_TIMEOUT_MS = 25_000L
private const val MAX_CLIP_CACHE_ITEMS = 14
private const val MAX_CLIP_CACHE_BYTES = 6 * 1024 * 1024

class AiTtsController(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var activeJob: Job? = null
    private var activeAudioTrack: AudioTrack? = null
    private var deviceFallbackTts: TextToSpeech? = null
    private var deviceTtsInitialized = false
    private var isShutDown = false

    private val pcmCacheLock = Any()
    private val pcmCache = object : LinkedHashMap<String, ByteArray>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ByteArray>?): Boolean {
            return size > MAX_CLIP_CACHE_ITEMS || totalCachedBytes() > MAX_CLIP_CACHE_BYTES
        }

        private fun totalCachedBytes(): Int = values.sumOf { it.size }
    }

    /**
     * Built-in cloud Gemini TTS works immediately on every device—even phones missing local Persian TTS data.
     */
    var isReady by mutableStateOf(true)
        private set

    var isSynthesizing by mutableStateOf(false)
        private set

    var isSpeaking by mutableStateOf(false)
        private set

    var activeUtteranceId by mutableStateOf<String?>(null)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    var activeEngineLabel by mutableStateOf("Gemini 3.8 TTS")
        private set

    fun clearStatusMessage() {
        statusMessage = null
    }

    fun isSpeakingId(utteranceId: String): Boolean = isSpeaking && activeUtteranceId == utteranceId

    fun isSynthesizingId(utteranceId: String): Boolean = isSynthesizing && activeUtteranceId == utteranceId

    fun toggleSpeak(
        utteranceId: String,
        rawText: String,
        appLanguage: AppLanguage,
        ttsLanguage: AiTtsLanguage = AiTtsLanguage.AUTO,
        ttsGender: AiTtsGender = AiTtsGender.FEMALE,
        speechTone: AiSpeechTone = AiSpeechTone.FORMAL,
    ) {
        if ((isSpeaking || isSynthesizing) && activeUtteranceId == utteranceId) {
            stop()
            return
        }
        speak(
            utteranceId = utteranceId,
            rawText = rawText,
            appLanguage = appLanguage,
            ttsLanguage = ttsLanguage,
            ttsGender = ttsGender,
            speechTone = speechTone,
        )
    }

    fun speak(
        utteranceId: String,
        rawText: String,
        appLanguage: AppLanguage,
        ttsLanguage: AiTtsLanguage = AiTtsLanguage.AUTO,
        ttsGender: AiTtsGender = AiTtsGender.FEMALE,
        speechTone: AiSpeechTone = AiSpeechTone.FORMAL,
    ) {
        if (isShutDown) return
        val cleanText = sanitizeForSpeech(rawText)
        if (cleanText.isBlank()) return

        stopInternal(clearStatus = true)

        val resolvedBcp47 = resolveLanguageCode(
            selected = ttsLanguage,
            text = cleanText,
            appLanguage = appLanguage,
        )
        val voiceName = resolveVoiceName(gender = ttsGender, tone = speechTone)
        val styleDirective = buildStyleDirective(
            selectedLang = ttsLanguage,
            resolvedBcp47 = resolvedBcp47,
            gender = ttsGender,
            tone = speechTone,
        )
        val cacheKey = "$resolvedBcp47|${ttsGender.id}|${speechTone.id}|$cleanText"

        activeUtteranceId = utteranceId
        statusMessage = null

        val cachedPcm = synchronized(pcmCacheLock) { pcmCache[cacheKey] }
        if (cachedPcm != null && cachedPcm.isNotEmpty()) {
            isSynthesizing = false
            isSpeaking = true
            activeEngineLabel = "Gemini 3.8 TTS (Cache)"
            activeJob = scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        playFullPcmBuffer(cachedPcm)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TTS_TAG, "Cached PCM playback failed", e)
                    statusMessage = formatFriendlyTtsError(e, appLanguage)
                } finally {
                    if (activeUtteranceId == utteranceId) {
                        isSynthesizing = false
                        isSpeaking = false
                        activeUtteranceId = null
                    }
                }
            }
            return
        }

        isSynthesizing = true
        isSpeaking = false
        activeJob = scope.launch {
            try {
                val playedPcm = withContext(Dispatchers.IO) {
                    streamCloudAudioWithFailover(
                        cleanText = cleanText,
                        bcp47 = resolvedBcp47,
                        voiceName = voiceName,
                        styleDirective = styleDirective,
                        onAudioStarted = { usedModel ->
                            mainHandler.post {
                                if (!isShutDown && activeUtteranceId == utteranceId) {
                                    activeEngineLabel = if (usedModel == FALLBACK_TTS_MODEL) {
                                        "Gemini 3.8 Lite TTS"
                                    } else {
                                        "Gemini 3.8 TTS"
                                    }
                                    isSynthesizing = false
                                    isSpeaking = true
                                }
                            }
                        },
                    )
                }
                if (playedPcm.isNotEmpty()) {
                    synchronized(pcmCacheLock) {
                        pcmCache[cacheKey] = playedPcm
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (cloudError: Exception) {
                Log.w(TTS_TAG, "Cloud AI TTS failed, evaluating offline fallback", cloudError)
                if (isOfflineNetworkError(cloudError)) {
                    val spokeOffline = tryDeviceOfflineFallback(
                        utteranceId = utteranceId,
                        cleanText = cleanText,
                        bcp47 = resolvedBcp47,
                    )
                    if (spokeOffline) {
                        activeEngineLabel = "Device Offline TTS"
                        isSynthesizing = false
                        isSpeaking = true
                        return@launch
                    }
                }
                if (activeUtteranceId == utteranceId) {
                    statusMessage = formatFriendlyTtsError(cloudError, appLanguage)
                }
            } finally {
                val keepSpeakingForOffline = deviceFallbackTts != null && isSpeaking && activeEngineLabel == "Device Offline TTS"
                if (activeUtteranceId == utteranceId && !keepSpeakingForOffline) {
                    isSynthesizing = false
                    isSpeaking = false
                    activeUtteranceId = null
                }
            }
        }
    }

    private suspend fun streamCloudAudioWithFailover(
        cleanText: String,
        bcp47: String,
        voiceName: String,
        styleDirective: String,
        onAudioStarted: (String) -> Unit,
    ): ByteArray {
        val primaryModel = createTtsModel(
            modelName = PRIMARY_TTS_MODEL,
            voiceName = voiceName,
            bcp47 = bcp47,
        )
        return try {
            withTimeout(PRIMARY_TTS_TIMEOUT_MS) {
                streamAndPlayModel(
                    model = primaryModel,
                    modelName = PRIMARY_TTS_MODEL,
                    cleanText = cleanText,
                    styleDirective = styleDirective,
                    onAudioStarted = onAudioStarted,
                )
            }
        } catch (t: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TTS_TAG, "Primary TTS timed out; failing over to $FALLBACK_TTS_MODEL", t)
            delay(250L)
            val fallbackModel = createTtsModel(
                modelName = FALLBACK_TTS_MODEL,
                voiceName = voiceName,
                bcp47 = bcp47,
            )
            withTimeout(FALLBACK_TTS_TIMEOUT_MS) {
                streamAndPlayModel(
                    model = fallbackModel,
                    modelName = FALLBACK_TTS_MODEL,
                    cleanText = cleanText,
                    styleDirective = styleDirective,
                    onAudioStarted = onAudioStarted,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            currentCoroutineContext().ensureActive()
            if (!isTransientDemandError(primaryError)) {
                throw primaryError
            }
            Log.w(TTS_TAG, "Primary TTS hit transient demand error; failing over to $FALLBACK_TTS_MODEL", primaryError)
            delay(300L)
            val fallbackModel = createTtsModel(
                modelName = FALLBACK_TTS_MODEL,
                voiceName = voiceName,
                bcp47 = bcp47,
            )
            withTimeout(FALLBACK_TTS_TIMEOUT_MS) {
                streamAndPlayModel(
                    model = fallbackModel,
                    modelName = FALLBACK_TTS_MODEL,
                    cleanText = cleanText,
                    styleDirective = styleDirective,
                    onAudioStarted = onAudioStarted,
                )
            }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private fun createTtsModel(
        modelName: String,
        voiceName: String,
        bcp47: String,
    ): GenerativeModel {
        // Strictly omit systemInstruction, temperature, topP, topK, candidateCount, and thinkingConfig
        // as required by Gemini TTS models (otherwise API throws 400 INVALID_ARGUMENT).
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.AUDIO)
            speechConfig = SpeechConfig(
                voice = Voice(voiceName),
                languageCode = bcp47,
            )
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = config,
        )
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun streamAndPlayModel(
        model: GenerativeModel,
        modelName: String,
        cleanText: String,
        styleDirective: String,
        onAudioStarted: (String) -> Unit,
    ): ByteArray {
        val promptContent = Content(
            parts = listOf(
                TextPart(
                    cleanText,
                    SpeechMetadata(speaker = null, style = styleDirective),
                ),
            ),
        )

        val collectedPcm = ByteArrayOutputStream()
        val track = createPcmAudioTrack()
        var startedTrack = false
        var totalFramesWritten = 0L
        var leftoverOddByte: Byte? = null

        try {
            model.generateContentStream(promptContent).collect { chunk ->
                currentCoroutineContext().ensureActive()
                val audioParts = chunk.candidates
                    .firstOrNull()
                    ?.content
                    ?.parts
                    ?.filterIsInstance<InlineDataPart>()
                    .orEmpty()
                for (part in audioParts) {
                    val mime = part.mimeType
                    if (!mime.startsWith("audio/", ignoreCase = true)) continue
                    val raw = stripWavHeaderIfPresent(part.inlineData, mime)
                    if (raw.isEmpty()) continue

                    if (!startedTrack) {
                        track.play()
                        startedTrack = true
                        onAudioStarted(modelName)
                    }

                    val aligned = alignEvenPcmChunk(raw, leftoverOddByte)
                    leftoverOddByte = aligned.trailingByte
                    val pcmBytes = aligned.evenBytes
                    if (pcmBytes.isNotEmpty()) {
                        collectedPcm.write(pcmBytes)
                        writeAllPcmBytes(track, pcmBytes)
                        totalFramesWritten += (pcmBytes.size / 2).toLong()
                    }
                }
            }

            // If stream yielded zero audio parts, attempt one unary generateContent call
            if (!startedTrack) {
                currentCoroutineContext().ensureActive()
                val unaryResponse = model.generateContent(promptContent)
                val unaryParts = unaryResponse.candidates
                    .firstOrNull()
                    ?.content
                    ?.parts
                    ?.filterIsInstance<InlineDataPart>()
                    .orEmpty()
                for (part in unaryParts) {
                    val mime = part.mimeType
                    if (!mime.startsWith("audio/", ignoreCase = true)) continue
                    val pcm = stripWavHeaderIfPresent(part.inlineData, mime)
                    if (pcm.isEmpty()) continue
                    if (!startedTrack) {
                        track.play()
                        startedTrack = true
                        onAudioStarted(modelName)
                    }
                    val evenLen = pcm.size and 1.inv()
                    if (evenLen > 0) {
                        collectedPcm.write(pcm, 0, evenLen)
                        writeAllPcmBytes(track, pcm, evenLen)
                        totalFramesWritten += (evenLen / 2).toLong()
                    }
                }
            }

            if (!startedTrack || totalFramesWritten <= 0L) {
                throw IllegalStateException("Gemini TTS returned no playable audio.")
            }

            awaitAudioTrackCompletion(track, totalFramesWritten)
            return collectedPcm.toByteArray()
        } finally {
            runCatching {
                if (activeAudioTrack === track) {
                    activeAudioTrack = null
                }
                track.pause()
                track.flush()
                track.stop()
            }
            runCatching { track.release() }
        }
    }

    private suspend fun playFullPcmBuffer(pcmBytes: ByteArray) {
        val evenLen = pcmBytes.size and 1.inv()
        if (evenLen <= 0) return
        val track = createPcmAudioTrack()
        try {
            track.play()
            writeAllPcmBytes(track, pcmBytes, evenLen)
            awaitAudioTrackCompletion(track, (evenLen / 2).toLong())
        } finally {
            runCatching {
                if (activeAudioTrack === track) {
                    activeAudioTrack = null
                }
                track.pause()
                track.flush()
                track.stop()
            }
            runCatching { track.release() }
        }
    }

    private fun createPcmAudioTrack(): AudioTrack {
        val minBuf = AudioTrack.getMinBufferSize(
            TTS_SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(TTS_SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build(),
            )
            .setBufferSizeInBytes(maxOf(minBuf * 2, 16_384))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        activeAudioTrack = track
        return track
    }

    private suspend fun writeAllPcmBytes(
        track: AudioTrack,
        bytes: ByteArray,
        length: Int = bytes.size,
    ) {
        var offset = 0
        while (offset < length && currentCoroutineContext().isActive) {
            val written = track.write(bytes, offset, length - offset, AudioTrack.WRITE_BLOCKING)
            if (written <= 0) {
                break
            }
            offset += written
        }
    }

    private suspend fun awaitAudioTrackCompletion(
        track: AudioTrack,
        totalFrames: Long,
    ) {
        if (totalFrames <= 0L) return
        val expectedDurationMs = (totalFrames * 1000L) / TTS_SAMPLE_RATE_HZ
        val deadlineMs = System.currentTimeMillis() + expectedDurationMs + 2_500L
        var lastHead = -1
        var stalledTicks = 0
        while (currentCoroutineContext().isActive && System.currentTimeMillis() < deadlineMs) {
            val head = runCatching { track.playbackHeadPosition }.getOrDefault(totalFrames.toInt())
            if (head >= totalFrames) {
                break
            }
            if (head == lastHead) {
                stalledTicks++
                if (stalledTicks > 25 && System.currentTimeMillis() >= deadlineMs - 1_500L) {
                    break
                }
            } else {
                stalledTicks = 0
                lastHead = head
            }
            delay(40L)
        }
    }

    private suspend fun tryDeviceOfflineFallback(
        utteranceId: String,
        cleanText: String,
        bcp47: String,
    ): Boolean {
        val engine = ensureDeviceTtsInitialized() ?: return false
        val targetLocale = Locale.forLanguageTag(bcp47)
        val availability = engine.setLanguage(targetLocale)
        if (availability == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            return false
        }
        val result = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        return result == TextToSpeech.SUCCESS
    }

    private suspend fun ensureDeviceTtsInitialized(): TextToSpeech? {
        if (deviceTtsInitialized && deviceFallbackTts != null) {
            return deviceFallbackTts
        }
        return suspendCancellableCoroutine { cont ->
            var engineRef: TextToSpeech? = null
            engineRef = TextToSpeech(appContext) { status ->
                mainHandler.post {
                    val readyEngine = engineRef
                    if (isShutDown || status != TextToSpeech.SUCCESS || readyEngine == null) {
                        deviceTtsInitialized = false
                        if (cont.isActive) cont.resume(null)
                        return@post
                    }
                    readyEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post {
                                if (!isShutDown) {
                                    isSpeaking = true
                                    isSynthesizing = false
                                    activeUtteranceId = utteranceId
                                }
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (!isShutDown && activeUtteranceId == utteranceId) {
                                    isSpeaking = false
                                    isSynthesizing = false
                                    activeUtteranceId = null
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                if (!isShutDown) {
                                    isSpeaking = false
                                    isSynthesizing = false
                                    activeUtteranceId = null
                                }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.post {
                                if (!isShutDown) {
                                    isSpeaking = false
                                    isSynthesizing = false
                                    activeUtteranceId = null
                                }
                            }
                        }
                    })
                    deviceFallbackTts = readyEngine
                    deviceTtsInitialized = true
                    if (cont.isActive) cont.resume(readyEngine)
                }
            }
        }
    }

    fun stop() {
        stopInternal(clearStatus = false)
    }

    private fun stopInternal(clearStatus: Boolean) {
        activeJob?.cancel()
        activeJob = null
        runCatching {
            activeAudioTrack?.let { track ->
                track.pause()
                track.flush()
                track.stop()
            }
        }
        runCatching { activeAudioTrack?.release() }
        activeAudioTrack = null
        runCatching { deviceFallbackTts?.stop() }
        isSynthesizing = false
        isSpeaking = false
        activeUtteranceId = null
        if (clearStatus) {
            statusMessage = null
        }
    }

    fun shutdown() {
        isShutDown = true
        stopInternal(clearStatus = true)
        runCatching { deviceFallbackTts?.shutdown() }
        deviceFallbackTts = null
        deviceTtsInitialized = false
        isReady = false
        scope.cancel()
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
        val msg = causeChain.mapNotNull { it.message }.joinToString(" ").lowercase()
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
                "resource_exhausted" in msg
        }
        return "429" in msg || "503" in msg || "504" in msg || "high demand" in msg || "overloaded" in msg
    }

    private fun isOfflineNetworkError(error: Throwable): Boolean {
        val causeChain = generateSequence(error) { it.cause }
        if (causeChain.any { it is UnknownHostException || it is ConnectException }) {
            return true
        }
        val msg = causeChain.mapNotNull { it.message }.joinToString(" ").lowercase()
        return "unable to resolve host" in msg ||
            "failed to connect" in msg ||
            "network is unreachable" in msg ||
            "no address associated with hostname" in msg
    }

    private fun formatFriendlyTtsError(error: Throwable, appLanguage: AppLanguage): String {
        val msg = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()
        return when {
            isOfflineNetworkError(error) -> when (appLanguage) {
                AppLanguage.PERSIAN -> "گوینده ابری هوش مصنوعی نیاز به اینترنت دارد و بسته صوتی آفلاین این زبان روی گوشی نصب نیست."
                AppLanguage.PERSIAN_SLANG -> "اینترنت قطعه رفیق! واسه صدای داخلیِ بدون TTS گوشی، نت لازمه."
                AppLanguage.ENGLISH -> "Built-in AI voice needs internet access (no offline voice pack installed for this language)."
            }
            error is TimeoutCancellationException || error is RequestTimeoutException || "403" in msg || "location" in msg -> when (appLanguage) {
                AppLanguage.PERSIAN -> "ارتباط با گوینده ابری Gemini برقرار نشد. در صورت نیاز تحریم‌شکن (VPN) را بررسی کنید."
                AppLanguage.PERSIAN_SLANG -> "صدای جمنای وصل نشد! یه نگاهی به تحریم‌شکن و نتت بنداز."
                AppLanguage.ENGLISH -> "Built-in AI voice request timed out or was blocked. Check your connection / VPN."
            }
            isTransientDemandError(error) -> when (appLanguage) {
                AppLanguage.PERSIAN -> "سرور صوتی هوش مصنوعی لحظاتی شلوغ است. دوباره تلاش کنید."
                AppLanguage.PERSIAN_SLANG -> "استودیو صدای جمنای الان شلوغه، دو ثانیه دیگه بزن!"
                AppLanguage.ENGLISH -> "AI voice service is temporarily busy. Please try again."
            }
            else -> error.localizedMessage?.takeIf { it.isNotBlank() } ?: when (appLanguage) {
                AppLanguage.PERSIAN -> "خطا در تولید صدای هوشمند."
                AppLanguage.PERSIAN_SLANG -> "تو ساختن صدا یه مشکلی پیش اومد!"
                AppLanguage.ENGLISH -> "Unable to generate AI speech."
            }
        }
    }

    private data class PcmAlignmentResult(
        val evenBytes: ByteArray,
        val trailingByte: Byte?,
    )

    private fun alignEvenPcmChunk(chunk: ByteArray, previousOdd: Byte?): PcmAlignmentResult {
        val merged = if (previousOdd != null) {
            ByteArray(chunk.size + 1).apply {
                this[0] = previousOdd
                System.arraycopy(chunk, 0, this, 1, chunk.size)
            }
        } else {
            chunk
        }
        return if ((merged.size and 1) == 1) {
            PcmAlignmentResult(
                evenBytes = merged.copyOf(merged.size - 1),
                trailingByte = merged[merged.size - 1],
            )
        } else {
            PcmAlignmentResult(
                evenBytes = merged,
                trailingByte = null,
            )
        }
    }

    companion object {
        private val PERSIAN_CHAR_REGEX = Regex("[\u0600-\u06FF]")
        private val LATIN_CHAR_REGEX = Regex("[A-Za-z]")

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

        fun resolveLanguageCode(
            selected: AiTtsLanguage,
            text: String,
            appLanguage: AppLanguage,
        ): String {
            selected.bcp47Code?.let { return it }
            if (PERSIAN_CHAR_REGEX.containsMatchIn(text)) return "fa-IR"
            if (LATIN_CHAR_REGEX.containsMatchIn(text)) return "en-US"
            return if (appLanguage.isPersian) "fa-IR" else "en-US"
        }

        fun resolveVoiceName(
            gender: AiTtsGender,
            tone: AiSpeechTone,
        ): String {
            return when (gender) {
                AiTtsGender.FEMALE -> when (tone) {
                    AiSpeechTone.FORMAL -> "Kore"
                    AiSpeechTone.EDUCATIONAL -> "Erinome"
                    AiSpeechTone.CREATIVE -> "Aoede"
                    AiSpeechTone.FUNNY -> "Zephyr"
                    AiSpeechTone.LITTLE_GIRL -> "Leda"
                    AiSpeechTone.LATI -> "Pulcherrima"
                    AiSpeechTone.GEN_Z_80S -> "Laomedeia"
                }
                AiTtsGender.MALE -> when (tone) {
                    AiSpeechTone.FORMAL -> "Charon"
                    AiSpeechTone.EDUCATIONAL -> "Rasalgethi"
                    AiSpeechTone.CREATIVE -> "Iapetus"
                    AiSpeechTone.FUNNY -> "Puck"
                    AiSpeechTone.LITTLE_GIRL -> "Achird"
                    AiSpeechTone.LATI -> "Fenrir"
                    AiSpeechTone.GEN_Z_80S -> "Zubenelgenubi"
                }
            }
        }

        fun buildStyleDirective(
            selectedLang: AiTtsLanguage,
            resolvedBcp47: String,
            gender: AiTtsGender,
            tone: AiSpeechTone,
        ): String {
            val langHint = when {
                selectedLang != AiTtsLanguage.AUTO -> selectedLang.accentStyleHint
                resolvedBcp47 == "fa-IR" -> "Speak in fluent, warm, natural native Iranian Persian"
                else -> "Speak with a crisp, natural English accent"
            }
            val genderHint = when (gender) {
                AiTtsGender.FEMALE -> "clear female voice"
                AiTtsGender.MALE -> "confident male voice"
            }
            val toneHint = when (tone) {
                AiSpeechTone.FORMAL -> "polished, polite, articulate delivery"
                AiSpeechTone.CREATIVE -> "expressive, warm storytelling intonation"
                AiSpeechTone.EDUCATIONAL -> "clear, encouraging teacher pacing"
                AiSpeechTone.FUNNY -> "upbeat, cheerful comedic timing"
                AiSpeechTone.LITTLE_GIRL -> "playful, cute, cheerful youthful tone"
                AiSpeechTone.LATI -> "bold, warm-hearted chivalrous swagger"
                AiSpeechTone.GEN_Z_80S -> "relaxed, trendy modern conversational vibe"
            }
            return "$langHint; $genderHint with $toneHint"
        }

        fun stripWavHeaderIfPresent(
            bytes: ByteArray,
            mimeType: String? = null,
        ): ByteArray {
            if (bytes.size <= 44) return bytes
            val hasRiffHeader = bytes[0] == 'R'.code.toByte() &&
                bytes[1] == 'I'.code.toByte() &&
                bytes[2] == 'F'.code.toByte() &&
                bytes[3] == 'F'.code.toByte() &&
                bytes[8] == 'W'.code.toByte() &&
                bytes[9] == 'A'.code.toByte() &&
                bytes[10] == 'V'.code.toByte() &&
                bytes[11] == 'E'.code.toByte()
            val isWavMime = mimeType?.contains("wav", ignoreCase = true) == true
            return if (hasRiffHeader || isWavMime) {
                // Find 'data' chunk dynamically in case extra subchunks exist, defaulting to 44 bytes
                var offset = 12
                while (offset + 8 <= bytes.size && offset < 256) {
                    val isData = bytes[offset] == 'd'.code.toByte() &&
                        bytes[offset + 1] == 'a'.code.toByte() &&
                        bytes[offset + 2] == 't'.code.toByte() &&
                        bytes[offset + 3] == 'a'.code.toByte()
                    if (isData) {
                        return bytes.copyOfRange(offset + 8, bytes.size)
                    }
                    val subSize = (bytes[offset + 4].toInt() and 0xFF) or
                        ((bytes[offset + 5].toInt() and 0xFF) shl 8) or
                        ((bytes[offset + 6].toInt() and 0xFF) shl 16) or
                        ((bytes[offset + 7].toInt() and 0xFF) shl 24)
                    if (subSize < 0) break
                    offset += 8 + subSize
                }
                bytes.copyOfRange(44, bytes.size)
            } else {
                bytes
            }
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
