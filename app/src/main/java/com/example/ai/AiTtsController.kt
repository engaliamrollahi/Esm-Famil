package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.PlaybackParams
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
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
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
import kotlin.math.roundToLong

private const val TTS_TAG = "AiTtsController"
private const val PRIMARY_TTS_MODEL = "gemini-3.8-flash-tts"
private const val FALLBACK_TTS_MODEL = "gemini-3.8-flash-lite-tts"
private const val TTS_SAMPLE_RATE_HZ = 24_000
private const val CHUNK_SYNTHESIS_TIMEOUT_MS = 25_000L
private const val FALLBACK_CHUNK_SYNTHESIS_TIMEOUT_MS = 30_000L
private const val MAX_CLIP_CACHE_ITEMS = 12
private const val MAX_CLIP_CACHE_BYTES = 10 * 1024 * 1024
private const val MAX_TTS_CHUNK_CHARS = 340
private const val LINE_PAUSE_DURATION_MS = 480L
const val MIN_AI_TTS_SPEED = 0.6f
const val MAX_AI_TTS_SPEED = 1.75f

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
        speed: Float = 1.0f,
        pauseBetweenLines: Boolean = true,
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
            speed = speed,
            pauseBetweenLines = pauseBetweenLines,
        )
    }

    fun speak(
        utteranceId: String,
        rawText: String,
        appLanguage: AppLanguage,
        ttsLanguage: AiTtsLanguage = AiTtsLanguage.AUTO,
        ttsGender: AiTtsGender = AiTtsGender.FEMALE,
        speechTone: AiSpeechTone = AiSpeechTone.FORMAL,
        speed: Float = 1.0f,
        pauseBetweenLines: Boolean = true,
        suppressErrors: Boolean = false,
    ) {
        if (isShutDown) return
        val chunks = splitIntoSpeechChunks(rawText = rawText, pauseBetweenLines = pauseBetweenLines)
        if (chunks.isEmpty()) return

        val safeSpeed = clampTtsSpeed(speed)
        val flatText = chunks.joinToString("\n") { it.text }

        stopInternal(clearStatus = true)

        val resolvedBcp47 = resolveLanguageCode(
            selected = ttsLanguage,
            text = flatText,
            appLanguage = appLanguage,
        )
        val voiceName = resolveVoiceName(gender = ttsGender, tone = speechTone)
        val styleDirective = buildStyleDirective(
            selectedLang = ttsLanguage,
            resolvedBcp47 = resolvedBcp47,
            gender = ttsGender,
            tone = speechTone,
            pauseBetweenLines = pauseBetweenLines,
        )
        val cacheKey = "$resolvedBcp47|${ttsGender.id}|${speechTone.id}|${if (pauseBetweenLines) "pause" else "flow"}|$flatText"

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
                        playFullPcmBuffer(cachedPcm, speed = safeSpeed)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TTS_TAG, "Cached PCM playback failed", e)
                    if (!suppressErrors) {
                        statusMessage = formatFriendlyTtsError(e, appLanguage)
                    }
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
                    synthesizeAndPlayAllChunks(
                        chunks = chunks,
                        bcp47 = resolvedBcp47,
                        voiceName = voiceName,
                        styleDirective = styleDirective,
                        speed = safeSpeed,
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
                        chunks = chunks,
                        bcp47 = resolvedBcp47,
                        ttsGender = ttsGender,
                        speed = safeSpeed,
                    )
                    if (spokeOffline) {
                        activeEngineLabel = "Device Offline TTS"
                        isSynthesizing = false
                        isSpeaking = true
                        return@launch
                    }
                }
                if (activeUtteranceId == utteranceId && !suppressErrors) {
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

    /**
     * Synthesizes and plays EVERY chunk/line sequentially in a single persistent AudioTrack,
     * prefetching the next chunk concurrently so long multi-line AI responses never time out
     * or stop after the first few lines.
     */
    private suspend fun synthesizeAndPlayAllChunks(
        chunks: List<SpeechChunk>,
        bcp47: String,
        voiceName: String,
        styleDirective: String,
        speed: Float,
        onAudioStarted: (String) -> Unit,
    ): ByteArray = coroutineScope {
        val collectedPcm = ByteArrayOutputStream()
        val track = createPcmAudioTrack(speed)
        var startedTrack = false
        var totalFramesWritten = 0L

        try {
            var nextChunkDeferred = async(Dispatchers.IO) {
                synthesizeChunkPcmWithFailover(
                    chunkText = chunks.first().text,
                    bcp47 = bcp47,
                    voiceName = voiceName,
                    styleDirective = styleDirective,
                )
            }

            for (index in chunks.indices) {
                currentCoroutineContext().ensureActive()
                val synthResult = nextChunkDeferred.await()

                // Prefetch the next chunk immediately while the current chunk is written/playing.
                val upcomingDeferred = if (index + 1 < chunks.size) {
                    val upcomingText = chunks[index + 1].text
                    async(Dispatchers.IO) {
                        synthesizeChunkPcmWithFailover(
                            chunkText = upcomingText,
                            bcp47 = bcp47,
                            voiceName = voiceName,
                            styleDirective = styleDirective,
                        )
                    }
                } else {
                    null
                }

                val chunkPcm = synthResult.pcmBytes
                val evenLen = chunkPcm.size and 1.inv()
                if (evenLen > 0) {
                    if (!startedTrack) {
                        track.play()
                        applySpeedSafely(track, speed)
                        startedTrack = true
                        onAudioStarted(synthResult.modelUsed)
                    }
                    collectedPcm.write(chunkPcm, 0, evenLen)
                    writeAllPcmBytes(track, chunkPcm, evenLen)
                    totalFramesWritten += (evenLen / 2).toLong()
                }

                val pauseMs = chunks[index].pauseAfterMs
                if (pauseMs > 0L && index + 1 < chunks.size && startedTrack) {
                    val silenceBytes = buildSilencePcm(durationMs = pauseMs, speed = speed)
                    if (silenceBytes.isNotEmpty()) {
                        collectedPcm.write(silenceBytes)
                        writeAllPcmBytes(track, silenceBytes)
                        totalFramesWritten += (silenceBytes.size / 2).toLong()
                    }
                }

                if (upcomingDeferred != null) {
                    nextChunkDeferred = upcomingDeferred
                }
            }

            if (!startedTrack || totalFramesWritten <= 0L) {
                throw IllegalStateException("Gemini TTS returned no playable audio.")
            }

            awaitAudioTrackCompletion(track, totalFramesWritten, speed = speed)
            collectedPcm.toByteArray()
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

    private data class ChunkSynthResult(
        val pcmBytes: ByteArray,
        val modelUsed: String,
    )

    private suspend fun synthesizeChunkPcmWithFailover(
        chunkText: String,
        bcp47: String,
        voiceName: String,
        styleDirective: String,
    ): ChunkSynthResult {
        val primaryModel = createTtsModel(
            modelName = PRIMARY_TTS_MODEL,
            voiceName = voiceName,
            bcp47 = bcp47,
        )
        return try {
            val bytes = withTimeout(CHUNK_SYNTHESIS_TIMEOUT_MS) {
                fetchChunkPcmBytes(
                    model = primaryModel,
                    chunkText = chunkText,
                    styleDirective = styleDirective,
                )
            }
            ChunkSynthResult(bytes, PRIMARY_TTS_MODEL)
        } catch (t: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TTS_TAG, "Chunk synthesis timed out on $PRIMARY_TTS_MODEL; failing over to $FALLBACK_TTS_MODEL", t)
            delay(200L)
            val fallbackModel = createTtsModel(
                modelName = FALLBACK_TTS_MODEL,
                voiceName = voiceName,
                bcp47 = bcp47,
            )
            val bytes = withTimeout(FALLBACK_CHUNK_SYNTHESIS_TIMEOUT_MS) {
                fetchChunkPcmBytes(
                    model = fallbackModel,
                    chunkText = chunkText,
                    styleDirective = styleDirective,
                )
            }
            ChunkSynthResult(bytes, FALLBACK_TTS_MODEL)
        } catch (e: CancellationException) {
            throw e
        } catch (primaryError: Exception) {
            currentCoroutineContext().ensureActive()
            if (!isTransientDemandError(primaryError)) {
                throw primaryError
            }
            Log.w(TTS_TAG, "Primary TTS hit transient demand error; failing over to $FALLBACK_TTS_MODEL", primaryError)
            delay(250L)
            val fallbackModel = createTtsModel(
                modelName = FALLBACK_TTS_MODEL,
                voiceName = voiceName,
                bcp47 = bcp47,
            )
            val bytes = withTimeout(FALLBACK_CHUNK_SYNTHESIS_TIMEOUT_MS) {
                fetchChunkPcmBytes(
                    model = fallbackModel,
                    chunkText = chunkText,
                    styleDirective = styleDirective,
                )
            }
            ChunkSynthResult(bytes, FALLBACK_TTS_MODEL)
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
    private suspend fun fetchChunkPcmBytes(
        model: GenerativeModel,
        chunkText: String,
        styleDirective: String,
    ): ByteArray {
        val promptContent = Content(
            parts = listOf(
                TextPart(
                    chunkText,
                    SpeechMetadata(speaker = null, style = styleDirective),
                ),
            ),
        )

        val collectedPcm = ByteArrayOutputStream()
        var leftoverOddByte: Byte? = null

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
                val aligned = alignEvenPcmChunk(raw, leftoverOddByte)
                leftoverOddByte = aligned.trailingByte
                if (aligned.evenBytes.isNotEmpty()) {
                    collectedPcm.write(aligned.evenBytes)
                }
            }
        }

        if (collectedPcm.size() == 0) {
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
                val evenLen = pcm.size and 1.inv()
                if (evenLen > 0) {
                    collectedPcm.write(pcm, 0, evenLen)
                }
            }
        }

        val result = collectedPcm.toByteArray()
        if (result.isEmpty()) {
            throw IllegalStateException("Gemini TTS returned no playable audio for chunk.")
        }
        return result
    }

    private suspend fun playFullPcmBuffer(
        pcmBytes: ByteArray,
        speed: Float,
    ) {
        val evenLen = pcmBytes.size and 1.inv()
        if (evenLen <= 0) return
        val track = createPcmAudioTrack(speed)
        try {
            track.play()
            applySpeedSafely(track, speed)
            writeAllPcmBytes(track, pcmBytes, evenLen)
            awaitAudioTrackCompletion(track, (evenLen / 2).toLong(), speed = speed)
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

    private fun createPcmAudioTrack(speed: Float): AudioTrack {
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
        applySpeedSafely(track, speed)
        activeAudioTrack = track
        return track
    }

    private fun applySpeedSafely(track: AudioTrack, speed: Float) {
        val safeSpeed = clampTtsSpeed(speed)
        runCatching {
            val params = PlaybackParams().apply {
                setSpeed(safeSpeed)
                setPitch(1.0f)
            }
            track.playbackParams = params
        }
    }

    private fun buildSilencePcm(durationMs: Long, speed: Float): ByteArray {
        if (durationMs <= 0L) return ByteArray(0)
        // Compensate for AudioTrack playback speed so the user always hears ~durationMs of real-time pause.
        val safeSpeed = clampTtsSpeed(speed)
        val frames = ((TTS_SAMPLE_RATE_HZ * durationMs * safeSpeed) / 1000.0).roundToLong()
            .coerceIn(0L, TTS_SAMPLE_RATE_HZ * 2L)
            .toInt()
        return ByteArray(frames * 2)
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
        speed: Float,
    ) {
        if (totalFrames <= 0L) return
        val safeSpeed = clampTtsSpeed(speed)
        val expectedDurationMs = ((totalFrames * 1000.0) / (TTS_SAMPLE_RATE_HZ * safeSpeed)).roundToLong()
        val deadlineMs = System.currentTimeMillis() + expectedDurationMs + 3_000L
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
        chunks: List<SpeechChunk>,
        bcp47: String,
        ttsGender: AiTtsGender,
        speed: Float,
    ): Boolean {
        val engine = ensureDeviceTtsInitialized() ?: return false
        val targetLocale = Locale.forLanguageTag(bcp47)
        val availability = engine.setLanguage(targetLocale)
        if (availability == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            return false
        }
        runCatching {
            val matchingVoice = engine.voices
                ?.filter { it.locale?.language.equals(targetLocale.language, ignoreCase = true) }
                ?.firstOrNull { voice ->
                    val nameLower = voice.name.lowercase()
                    when (ttsGender) {
                        AiTtsGender.FEMALE -> "female" in nameLower || "-f-" in nameLower || "sfg" in nameLower || "fam" in nameLower
                        AiTtsGender.MALE -> "male" in nameLower && "female" !in nameLower
                    }
                }
            if (matchingVoice != null) {
                engine.voice = matchingVoice
            }
            engine.setPitch(1.0f)
            engine.setSpeechRate(clampTtsSpeed(speed))
        }

        var queuedAny = false
        chunks.forEachIndexed { idx, chunk ->
            val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val chunkUtteranceId = if (idx == chunks.lastIndex) utteranceId else "${utteranceId}_part_$idx"
            val result = engine.speak(chunk.text, queueMode, null, chunkUtteranceId)
            if (result == TextToSpeech.SUCCESS) {
                queuedAny = true
            }
            if (chunk.pauseAfterMs > 0L && idx < chunks.lastIndex) {
                engine.playSilentUtterance(chunk.pauseAfterMs, TextToSpeech.QUEUE_ADD, "${utteranceId}_pause_$idx")
            }
        }
        return queuedAny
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
                                if (!isShutDown && activeUtteranceId != null) {
                                    isSpeaking = true
                                    isSynthesizing = false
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

    data class SpeechChunk(
        val text: String,
        val pauseAfterMs: Long,
    )

    companion object {
        private val PERSIAN_CHAR_REGEX = Regex("[\u0600-\u06FF]")
        private val LATIN_CHAR_REGEX = Regex("[A-Za-z]")
        private val SENTENCE_SPLIT_REGEX = Regex("(?<=[.!?؟؛])\\s+")

        fun clampTtsSpeed(speed: Float): Float {
            if (!speed.isFinite()) return 1.0f
            return speed.coerceIn(MIN_AI_TTS_SPEED, MAX_AI_TTS_SPEED)
        }

        fun sanitizeLineForSpeech(rawLine: String): String {
            return rawLine
                .replace(Regex("^\\s*[-•▪◦*]+\\s+"), "")
                .replace(Regex("[*#`~_]+"), " ")
                .replace("•", "، ")
                .replace("—", "، ")
                .replace("→", " ")
                .replace("←", " ")
                .replace(Regex("[ \\t\\r]+"), " ")
                .trim()
        }

        fun sanitizeForSpeech(rawText: String): String {
            return rawText
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .split("\n")
                .mapNotNull { line -> sanitizeLineForSpeech(line).takeIf { it.isNotEmpty() } }
                .joinToString("\n")
                .trim()
        }

        fun splitIntoSpeechChunks(
            rawText: String,
            pauseBetweenLines: Boolean,
            maxChunkChars: Int = MAX_TTS_CHUNK_CHARS,
        ): List<SpeechChunk> {
            val cleanLines = rawText
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .split("\n")
                .mapNotNull { sanitizeLineForSpeech(it).takeIf { clean -> clean.isNotEmpty() } }

            if (cleanLines.isEmpty()) return emptyList()

            val perLineChunks = mutableListOf<SpeechChunk>()
            cleanLines.forEachIndexed { lineIdx, line ->
                val isLastLine = lineIdx == cleanLines.lastIndex
                val linePause = if (pauseBetweenLines && !isLastLine) LINE_PAUSE_DURATION_MS else 0L
                val segments = splitLongLineCleanly(line, maxChunkChars)
                segments.forEachIndexed { segIdx, segment ->
                    val isLastSegmentOfLine = segIdx == segments.lastIndex
                    perLineChunks += SpeechChunk(
                        text = segment,
                        pauseAfterMs = if (isLastSegmentOfLine) linePause else 0L,
                    )
                }
            }

            if (pauseBetweenLines) {
                return perLineChunks
            }

            // Continuous mode: merge consecutive lines cleanly up to maxChunkChars so it reads seamlessly without line pauses.
            val merged = mutableListOf<SpeechChunk>()
            val current = StringBuilder()
            for (item in perLineChunks) {
                val piece = item.text
                if (current.isEmpty()) {
                    current.append(piece)
                } else if (current.length + piece.length + 2 <= maxChunkChars) {
                    val lastChar = current[current.length - 1]
                    if (lastChar !in charArrayOf('.', '!', '?', '؟', '؛', '،', ':')) {
                        current.append('،')
                    }
                    current.append(' ').append(piece)
                } else {
                    merged += SpeechChunk(text = current.toString(), pauseAfterMs = 0L)
                    current.clear()
                    current.append(piece)
                }
            }
            if (current.isNotEmpty()) {
                merged += SpeechChunk(text = current.toString(), pauseAfterMs = 0L)
            }
            return merged
        }

        private fun splitLongLineCleanly(line: String, maxChunkChars: Int): List<String> {
            if (line.length <= maxChunkChars) return listOf(line)
            val result = mutableListOf<String>()
            val sentences = line.split(SENTENCE_SPLIT_REGEX).map { it.trim() }.filter { it.isNotEmpty() }
            val current = StringBuilder()
            for (sentence in sentences) {
                if (sentence.length > maxChunkChars) {
                    if (current.isNotEmpty()) {
                        result += current.toString()
                        current.clear()
                    }
                    // Sub-split oversized single sentence by words
                    val words = sentence.split(" ").filter { it.isNotEmpty() }
                    val wordBuf = StringBuilder()
                    for (word in words) {
                        if (wordBuf.isNotEmpty() && wordBuf.length + word.length + 1 > maxChunkChars) {
                            result += wordBuf.toString()
                            wordBuf.clear()
                        }
                        if (wordBuf.isNotEmpty()) wordBuf.append(' ')
                        wordBuf.append(word)
                    }
                    if (wordBuf.isNotEmpty()) result += wordBuf.toString()
                } else if (current.isEmpty()) {
                    current.append(sentence)
                } else if (current.length + sentence.length + 1 <= maxChunkChars) {
                    current.append(' ').append(sentence)
                } else {
                    result += current.toString()
                    current.clear()
                    current.append(sentence)
                }
            }
            if (current.isNotEmpty()) {
                result += current.toString()
            }
            return result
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
                // Distinctly warm, authentic adult female Gemini prebuilt voices (avoiding Firm/masculine-leaning voices).
                AiTtsGender.FEMALE -> when (tone) {
                    AiSpeechTone.FORMAL -> "Aoede"
                    AiSpeechTone.EDUCATIONAL -> "Sulafat"
                    AiSpeechTone.CREATIVE -> "Vindemiatrix"
                    AiSpeechTone.FUNNY -> "Callirrhoe"
                    AiSpeechTone.LITTLE_GIRL -> "Leda"
                    AiSpeechTone.LATI -> "Gacrux"
                    AiSpeechTone.GEN_Z_80S -> "Despina"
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
            pauseBetweenLines: Boolean = true,
        ): String {
            val langHint = when {
                selectedLang != AiTtsLanguage.AUTO -> selectedLang.accentStyleHint
                resolvedBcp47 == "fa-IR" -> "Speak in fluent, warm, natural native Iranian Persian"
                else -> "Speak with a crisp, natural English accent"
            }
            val genderHint = when (gender) {
                AiTtsGender.FEMALE -> if (tone == AiSpeechTone.LITTLE_GIRL) {
                    "sweet youthful female voice with natural feminine vocal timbre"
                } else {
                    "warm, natural adult woman female narrator voice with strictly feminine vocal timbre"
                }
                AiTtsGender.MALE -> "deep, confident adult male narrator voice"
            }
            val toneHint = when (tone) {
                AiSpeechTone.FORMAL -> "polished, polite, articulate delivery"
                AiSpeechTone.CREATIVE -> "expressive, warm storytelling intonation"
                AiSpeechTone.EDUCATIONAL -> "clear, encouraging teacher pacing"
                AiSpeechTone.FUNNY -> "upbeat, cheerful comedic timing"
                AiSpeechTone.LITTLE_GIRL -> "playful, cute, cheerful youthful tone"
                AiSpeechTone.LATI -> if (gender == AiTtsGender.FEMALE) {
                    "confident, witty, warm-hearted feminine streetwise flair"
                } else {
                    "bold, warm-hearted chivalrous swagger"
                }
                AiSpeechTone.GEN_Z_80S -> "relaxed, trendy modern conversational vibe"
            }
            val flowHint = if (pauseBetweenLines) {
                "clear phrasing with natural sentence completion"
            } else {
                "smooth continuous narration without extra pauses"
            }
            return "$langHint; $genderHint with $toneHint; $flowHint"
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
