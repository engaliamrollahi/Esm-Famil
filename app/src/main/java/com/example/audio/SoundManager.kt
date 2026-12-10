package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.media.ToneGenerator
import com.example.R
import com.example.model.MusicTrack
import com.example.model.SoundEffectPack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class SoundManager(context: Context? = null) {
    private val appContext: Context? = context?.applicationContext
    private val audioExecutor: ExecutorService? = if (appContext != null) {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "EsmFamilAudio").apply { isDaemon = true }
        }
    } else {
        null
    }
    private val audioScope: CoroutineScope = CoroutineScope(
        SupervisorJob() + (audioExecutor?.asCoroutineDispatcher() ?: Dispatchers.Default),
    )

    @Volatile
    private var isSoundEnabled: Boolean = true

    @Volatile
    private var isMusicEnabled: Boolean = true

    @Volatile
    private var isForeground: Boolean = false

    @Volatile
    private var isReleased: Boolean = false

    @Volatile
    private var currentMusicTrack: MusicTrack = MusicTrack.CALM_EVENING

    @Volatile
    private var currentSfxPack: SoundEffectPack = SoundEffectPack.CLASSIC_CHIME

    @Volatile
    private var musicVolume: Float = 0.35f

    @Volatile
    private var sfxVolume: Float = 0.85f

    @Volatile
    private var soundPoolFailed: Boolean = false

    // Fields below are mutated and accessed exclusively on audioExecutor
    private var toneGenerator: ToneGenerator? = null
    private var musicPlayer: MediaPlayer? = null
    private var loadedTrack: MusicTrack? = null
    private var pausedTrack: MusicTrack? = null
    private var pausedPositionMs: Int = 0

    private var soundPool: SoundPool? = null
    private val loadedSfxIds = ConcurrentHashMap<Int, Int>()
    private val readySoundIds = ConcurrentHashMap.newKeySet<Int>()
    @Volatile
    private var pendingSfxRequest: Pair<Int, Float>? = null
    private var loadedSfxPack: SoundEffectPack? = null
    private var toneJob: Job? = null
    private var foregroundSyncJob: Job? = null

    private enum class SfxAction {
        TAP,
        TICK,
        START,
        STOP,
        VICTORY,
        DEFEAT,
    }

    private fun sfxResIdFor(pack: SoundEffectPack, action: SfxAction): Int {
        return when (pack) {
            SoundEffectPack.CLASSIC_CHIME -> when (action) {
                SfxAction.TAP -> R.raw.sfx_classic_tap
                SfxAction.TICK -> R.raw.sfx_classic_tick
                SfxAction.START -> R.raw.sfx_classic_start
                SfxAction.STOP -> R.raw.sfx_classic_stop
                SfxAction.VICTORY -> R.raw.sfx_classic_victory
                SfxAction.DEFEAT -> R.raw.sfx_classic_defeat
            }
            SoundEffectPack.MODERN_POP -> when (action) {
                SfxAction.TAP -> R.raw.sfx_modern_tap
                SfxAction.TICK -> R.raw.sfx_modern_tick
                SfxAction.START -> R.raw.sfx_modern_start
                SfxAction.STOP -> R.raw.sfx_modern_stop
                SfxAction.VICTORY -> R.raw.sfx_modern_victory
                SfxAction.DEFEAT -> R.raw.sfx_modern_defeat
            }
            SoundEffectPack.ARCADE_SPARK -> when (action) {
                SfxAction.TAP -> R.raw.sfx_arcade_tap
                SfxAction.TICK -> R.raw.sfx_arcade_tick
                SfxAction.START -> R.raw.sfx_arcade_start
                SfxAction.STOP -> R.raw.sfx_arcade_stop
                SfxAction.VICTORY -> R.raw.sfx_arcade_victory
                SfxAction.DEFEAT -> R.raw.sfx_arcade_defeat
            }
            SoundEffectPack.WOOD_MARIMBA -> when (action) {
                SfxAction.TAP -> R.raw.sfx_wood_tap
                SfxAction.TICK -> R.raw.sfx_wood_tick
                SfxAction.START -> R.raw.sfx_wood_start
                SfxAction.STOP -> R.raw.sfx_wood_stop
                SfxAction.VICTORY -> R.raw.sfx_wood_victory
                SfxAction.DEFEAT -> R.raw.sfx_wood_defeat
            }
            SoundEffectPack.CRYSTAL_HARP -> when (action) {
                SfxAction.TAP -> R.raw.sfx_crystal_tap
                SfxAction.TICK -> R.raw.sfx_crystal_tick
                SfxAction.START -> R.raw.sfx_crystal_start
                SfxAction.STOP -> R.raw.sfx_crystal_stop
                SfxAction.VICTORY -> R.raw.sfx_crystal_victory
                SfxAction.DEFEAT -> R.raw.sfx_crystal_defeat
            }
            SoundEffectPack.PERSIAN_DAF -> when (action) {
                SfxAction.TAP -> R.raw.sfx_persian_tap
                SfxAction.TICK -> R.raw.sfx_persian_tick
                SfxAction.START -> R.raw.sfx_persian_start
                SfxAction.STOP -> R.raw.sfx_persian_stop
                SfxAction.VICTORY -> R.raw.sfx_persian_victory
                SfxAction.DEFEAT -> R.raw.sfx_persian_defeat
            }
            SoundEffectPack.RETRO_8BIT -> when (action) {
                SfxAction.TAP -> R.raw.sfx_retro_tap
                SfxAction.TICK -> R.raw.sfx_retro_tick
                SfxAction.START -> R.raw.sfx_retro_start
                SfxAction.STOP -> R.raw.sfx_retro_stop
                SfxAction.VICTORY -> R.raw.sfx_retro_victory
                SfxAction.DEFEAT -> R.raw.sfx_retro_defeat
            }
            SoundEffectPack.CINEMA_DRUM -> when (action) {
                SfxAction.TAP -> R.raw.sfx_cinema_tap
                SfxAction.TICK -> R.raw.sfx_cinema_tick
                SfxAction.START -> R.raw.sfx_cinema_start
                SfxAction.STOP -> R.raw.sfx_cinema_stop
                SfxAction.VICTORY -> R.raw.sfx_cinema_victory
                SfxAction.DEFEAT -> R.raw.sfx_cinema_defeat
            }
        }
    }

    private fun ensureSoundPoolAndPackLoaded(ctx: Context, pack: SoundEffectPack) {
        if (isReleased) return
        val pool = soundPool ?: runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build()
                .apply {
                    setOnLoadCompleteListener { poolRef, sampleId, status ->
                        if (status == 0) {
                            readySoundIds.add(sampleId)
                            val pending = pendingSfxRequest
                            if (pending != null &&
                                loadedSfxIds[pending.first] == sampleId &&
                                isSoundEnabled &&
                                isForeground &&
                                !isReleased &&
                                sfxVolume > 0.001f
                            ) {
                                pendingSfxRequest = null
                                val scaledVol = (pending.second * sfxVolume).coerceIn(0f, 1f)
                                runCatching {
                                    poolRef.play(sampleId, scaledVol, scaledVol, 1, 0, 1.0f)
                                }
                            }
                        }
                    }
                }
        }.onFailure {
            soundPoolFailed = true
        }.getOrNull()?.also {
            soundPool = it
            soundPoolFailed = false
        } ?: return

        if (!loadedSfxIds.containsKey(R.raw.sfx_achievement)) {
            runCatching {
                loadedSfxIds[R.raw.sfx_achievement] = pool.load(ctx, R.raw.sfx_achievement, 1)
            }
        }

        if (loadedSfxPack == pack) {
            val pending = pendingSfxRequest
            if (pending != null && isSoundEnabled && isForeground && sfxVolume > 0.001f) {
                val sampleId = loadedSfxIds[pending.first]
                if (sampleId != null && sampleId != 0 && readySoundIds.contains(sampleId)) {
                    pendingSfxRequest = null
                    val scaledVol = (pending.second * sfxVolume).coerceIn(0f, 1f)
                    runCatching { pool.play(sampleId, scaledVol, scaledVol, 1, 0, 1.0f) }
                }
            }
            return
        }

        // Unload previous pack's 6 effects to keep AudioFlinger / ashmem / Binder buffers minimal
        loadedSfxPack?.let { oldPack ->
            for (action in SfxAction.entries) {
                val oldResId = sfxResIdFor(oldPack, action)
                loadedSfxIds.remove(oldResId)?.let { soundId ->
                    readySoundIds.remove(soundId)
                    runCatching { pool.unload(soundId) }
                }
            }
        }

        for (action in SfxAction.entries) {
            val resId = sfxResIdFor(pack, action)
            runCatching {
                loadedSfxIds[resId] = pool.load(ctx, resId, 1)
            }
        }
        loadedSfxPack = pack
    }

    private fun getOrCreateToneGenerator(): ToneGenerator? {
        if (isReleased) return null
        if (toneGenerator == null) {
            toneGenerator = runCatching {
                ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            }.getOrNull()
        }
        return toneGenerator
    }

    private fun releaseToneGenerator() {
        toneJob?.cancel()
        toneJob = null
        runCatching {
            toneGenerator?.release()
        }
        toneGenerator = null
    }

    fun setSoundEnabled(enabled: Boolean) {
        if (isSoundEnabled == enabled) return
        isSoundEnabled = enabled
        if (!enabled) {
            pendingSfxRequest = null
        }
        val ctx = appContext ?: return
        if (isReleased) return
        audioScope.launch {
            if (isReleased) return@launch
            if (enabled) {
                if (isForeground) {
                    ensureSoundPoolAndPackLoaded(ctx, currentSfxPack)
                    runCatching { soundPool?.autoResume() }
                }
            } else {
                runCatching { soundPool?.autoPause() }
                releaseToneGenerator()
            }
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        if (isMusicEnabled == enabled) return
        isMusicEnabled = enabled
        if (!enabled) {
            pausedTrack = null
            pausedPositionMs = 0
        }
        scheduleMusicSync()
    }

    fun setMusicTrack(track: MusicTrack) {
        if (currentMusicTrack == track) return
        currentMusicTrack = track
        pausedTrack = null
        pausedPositionMs = 0
        scheduleMusicSync()
    }

    fun setSoundEffectPack(pack: SoundEffectPack) {
        if (currentSfxPack == pack && loadedSfxPack == pack) return
        currentSfxPack = pack
        val ctx = appContext ?: return
        if (!isForeground || !isSoundEnabled || isReleased) return
        audioScope.launch {
            ensureSoundPoolAndPackLoaded(ctx, pack)
        }
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        if (musicVolume == clamped) return
        musicVolume = clamped
        if (appContext == null || isReleased) return
        audioScope.launch {
            if (isReleased) return@launch
            if (musicPlayer == null && isMusicEnabled && isForeground && clamped > 0.001f) {
                syncMusicPlaybackOnAudioThread()
            } else {
                runCatching {
                    musicPlayer?.setVolume(clamped, clamped)
                }
            }
        }
    }

    fun setSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        if (sfxVolume == clamped) return
        sfxVolume = clamped
        if (clamped <= 0.001f) {
            pendingSfxRequest = null
        }
    }

    fun setAppForeground(foreground: Boolean) {
        if (isForeground == foreground) return
        isForeground = foreground
        val ctx = appContext ?: return
        foregroundSyncJob?.cancel()
        foregroundSyncJob = null
        if (isReleased) return
        if (foreground) {
            foregroundSyncJob = audioScope.launch {
                // Allow initial Window/Surface Binder transactions to settle before preparing audio
                delay(280L)
                if (isReleased || !isForeground) return@launch
                if (isSoundEnabled) {
                    ensureSoundPoolAndPackLoaded(ctx, currentSfxPack)
                    runCatching { soundPool?.autoResume() }
                }
                syncMusicPlaybackOnAudioThread()
            }
        } else {
            audioScope.launch {
                if (isReleased) return@launch
                runCatching { soundPool?.autoPause() }
                releaseToneGenerator()
                syncMusicPlaybackOnAudioThread()
            }
        }
    }

    private fun scheduleMusicSync() {
        if (appContext == null || isReleased) return
        if (!isForeground && musicPlayer == null) return
        audioScope.launch {
            syncMusicPlaybackOnAudioThread()
        }
    }

    private fun musicResIdFor(track: MusicTrack): Int {
        return when (track) {
            MusicTrack.CALM_EVENING -> R.raw.gentle_music
            MusicTrack.HAPPY_FESTIVAL -> R.raw.music_happy_festival
            MusicTrack.ROCK_ENERGY -> R.raw.music_rock_energy
            MusicTrack.SOLO_PIANO -> R.raw.music_solo_piano
            MusicTrack.PERSIAN_LUTE -> R.raw.music_persian_lute
            MusicTrack.MORNING_CAFE -> R.raw.music_morning_cafe
            MusicTrack.FOCUS_ZEN -> R.raw.music_focus_zen
            MusicTrack.LOFI_RAIN -> R.raw.music_lofi_rain
            MusicTrack.JAZZ_LOUNGE -> R.raw.music_jazz_lounge
            MusicTrack.ACOUSTIC_BREEZE -> R.raw.music_acoustic_breeze
            MusicTrack.SYNTHWAVE_NEON -> R.raw.music_synthwave_neon
            MusicTrack.FUNK_GROOVE -> R.raw.music_funk_groove
            MusicTrack.TROPICAL_SUMMER -> R.raw.music_tropical_summer
            MusicTrack.CINEMATIC_EPIC -> R.raw.music_cinematic_epic
            MusicTrack.BOSSA_NOVA -> R.raw.music_bossa_nova
            MusicTrack.CHIPTUNE_ARCADE -> R.raw.music_chiptune_arcade
            MusicTrack.CLASSICAL_WALTZ -> R.raw.music_classical_waltz
            MusicTrack.DANCE_ELECTRO -> R.raw.music_dance_electro
            MusicTrack.SUNSET_CHILL -> R.raw.music_sunset_chill
            MusicTrack.MIDNIGHT_JAZZ_PIANO -> R.raw.music_midnight_piano_jazz
        }
    }

    private fun releaseMusicPlayer(savePosition: Boolean) {
        val player = musicPlayer ?: return
        if (savePosition && loadedTrack == currentMusicTrack) {
            pausedTrack = loadedTrack
            pausedPositionMs = runCatching { player.currentPosition }.getOrDefault(0).coerceAtLeast(0)
        } else {
            pausedTrack = null
            pausedPositionMs = 0
        }
        runCatching {
            if (player.isPlaying) {
                player.stop()
            }
        }
        runCatching { player.release() }
        musicPlayer = null
        loadedTrack = null
    }

    private fun syncMusicPlaybackOnAudioThread() {
        val ctx = appContext ?: return
        if (isReleased) return
        val shouldPlay = isMusicEnabled && isForeground
        if (!shouldPlay) {
            // Release MediaPlayer completely on pause/mute so no IMediaPlayer/AudioFlinger
            // Binder session remains allocated in the background.
            releaseMusicPlayer(savePosition = isMusicEnabled && !isForeground)
            return
        }

        val desiredTrack = currentMusicTrack
        if (musicPlayer != null && loadedTrack != desiredTrack) {
            releaseMusicPlayer(savePosition = false)
        }

        val player = musicPlayer ?: runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val resId = musicResIdFor(desiredTrack)
            MediaPlayer().apply {
                setAudioAttributes(attrs)
                setOnErrorListener { failedPlayer, _, _ ->
                    runCatching { failedPlayer.release() }
                    if (musicPlayer === failedPlayer) {
                        musicPlayer = null
                        loadedTrack = null
                    }
                    true
                }
                ctx.resources.openRawResourceFd(resId).use { afd ->
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                prepare()
                isLooping = true
                val v = musicVolume.coerceIn(0f, 1f)
                setVolume(v, v)
                if (pausedTrack == desiredTrack && pausedPositionMs > 0) {
                    runCatching { seekTo(pausedPositionMs) }
                }
            }
        }.getOrNull().also { created ->
            musicPlayer = created
            if (created != null) {
                loadedTrack = desiredTrack
                pausedTrack = null
                pausedPositionMs = 0
            }
        }

        runCatching {
            if (player != null && !player.isPlaying) {
                player.start()
            }
        }
    }

    private fun playRawSfx(resId: Int, volume: Float = 0.85f): Boolean {
        if (isReleased || !isSoundEnabled || sfxVolume <= 0.001f) return false
        val pool = soundPool
        val soundId = loadedSfxIds[resId]
        if (pool == null || loadedSfxPack != currentSfxPack || soundId == null || soundId == 0 || !readySoundIds.contains(soundId)) {
            if (isForeground && !soundPoolFailed && appContext != null) {
                pendingSfxRequest = resId to volume
            }
            return false
        }
        pendingSfxRequest = null
        val scaledVol = (volume * sfxVolume).coerceIn(0f, 1f)
        return runCatching {
            pool.play(soundId, scaledVol, scaledVol, 1, 0, 1.0f) != 0
        }.getOrDefault(false)
    }

    fun playTap() {
        if (!isSoundEnabled || isReleased || sfxVolume <= 0.001f) return
        val resId = sfxResIdFor(currentSfxPack, SfxAction.TAP)
        if (!playRawSfx(resId, volume = 0.72f) && soundPoolFailed) {
            playTone(ToneGenerator.TONE_PROP_BEEP, 45)
        }
    }

    fun playLetterStart() {
        if (!isSoundEnabled || isReleased || sfxVolume <= 0.001f) return
        val resId = sfxResIdFor(currentSfxPack, SfxAction.START)
        if (!playRawSfx(resId, volume = 0.85f) && soundPoolFailed) {
            playToneSequence(
                ToneGenerator.TONE_PROP_ACK to 90,
                ToneGenerator.TONE_PROP_BEEP2 to 140,
                gapMs = 110L,
            )
        }
    }

    fun playTickWarning() {
        if (!isSoundEnabled || isReleased || sfxVolume <= 0.001f) return
        val resId = sfxResIdFor(currentSfxPack, SfxAction.TICK)
        if (!playRawSfx(resId, volume = 0.75f) && soundPoolFailed) {
            playTone(ToneGenerator.TONE_PROP_BEEP, 60)
        }
    }

    fun playRoundStop() {
        if (!isSoundEnabled || isReleased || sfxVolume <= 0.001f) return
        val resId = sfxResIdFor(currentSfxPack, SfxAction.STOP)
        if (!playRawSfx(resId, volume = 0.85f) && soundPoolFailed) {
            playToneSequence(
                ToneGenerator.TONE_PROP_PROMPT to 180,
                ToneGenerator.TONE_PROP_ACK to 200,
                gapMs = 190L,
            )
        }
    }

    fun playVictoryChime() {
        if (!isSoundEnabled || isReleased || sfxVolume <= 0.001f) return
        val resId = sfxResIdFor(currentSfxPack, SfxAction.VICTORY)
        if (!playRawSfx(resId, volume = 0.92f) && soundPoolFailed) {
            playToneSequence(
                ToneGenerator.TONE_DTMF_1 to 90,
                ToneGenerator.TONE_DTMF_5 to 90,
                ToneGenerator.TONE_DTMF_9 to 180,
                gapMs = 110L,
            )
        }
    }

    fun playDefeatTone() {
        if (!isSoundEnabled || isReleased || sfxVolume <= 0.001f) return
        val resId = sfxResIdFor(currentSfxPack, SfxAction.DEFEAT)
        if (!playRawSfx(resId, volume = 0.88f) && soundPoolFailed) {
            playToneSequence(
                ToneGenerator.TONE_DTMF_6 to 120,
                ToneGenerator.TONE_DTMF_2 to 200,
                gapMs = 130L,
            )
        }
    }

    fun playAchievementUnlock() {
        if (!isSoundEnabled || isReleased || sfxVolume <= 0.001f) return
        if (!playRawSfx(R.raw.sfx_achievement, volume = 0.90f)) {
            playVictoryChime()
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        if (appContext == null || isReleased || !isSoundEnabled || sfxVolume <= 0.001f) return
        toneJob?.cancel()
        toneJob = audioScope.launch {
            playToneImmediate(toneType, durationMs)
        }
    }

    private fun playToneSequence(vararg steps: Pair<Int, Int>, gapMs: Long) {
        if (appContext == null || isReleased || !isSoundEnabled || sfxVolume <= 0.001f) return
        toneJob?.cancel()
        toneJob = audioScope.launch {
            steps.forEachIndexed { index, (tone, duration) ->
                if (isReleased) return@launch
                playToneImmediate(tone, duration)
                if (index < steps.lastIndex) {
                    delay(gapMs)
                }
            }
        }
    }

    private fun playToneImmediate(toneType: Int, durationMs: Int) {
        runCatching {
            getOrCreateToneGenerator()?.startTone(toneType, durationMs)
        }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        foregroundSyncJob?.cancel()
        foregroundSyncJob = null
        val executor = audioExecutor
        if (executor != null && !executor.isShutdown) {
            runCatching {
                executor.execute {
                    releaseInternal()
                }
            }
            runCatching { executor.shutdown() }
        } else {
            releaseInternal()
        }
        audioScope.cancel()
    }

    private fun releaseInternal() {
        releaseMusicPlayer(savePosition = false)
        runCatching {
            soundPool?.release()
        }
        soundPool = null
        loadedSfxIds.clear()
        readySoundIds.clear()
        loadedSfxPack = null
        releaseToneGenerator()
    }
}
