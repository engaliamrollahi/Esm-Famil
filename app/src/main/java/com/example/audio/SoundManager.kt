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
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SoundManager(context: Context? = null) {
    private val appContext: Context? = context?.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isSoundEnabled: Boolean = true

    @Volatile
    private var isMusicEnabled: Boolean = true

    @Volatile
    private var isForeground: Boolean = false

    @Volatile
    private var currentMusicTrack: MusicTrack = MusicTrack.CALM_EVENING

    @Volatile
    private var currentSfxPack: SoundEffectPack = SoundEffectPack.CLASSIC_CHIME

    private var toneGenerator: ToneGenerator? = null
    private var musicPlayer: MediaPlayer? = null
    private var loadedTrack: MusicTrack? = null

    private var soundPool: SoundPool? = null
    private val loadedSfxIds = mutableMapOf<Int, Int>()

    init {
        if (appContext != null) {
            scope.launch {
                initSoundPool(appContext)
            }
        }
    }

    @Synchronized
    private fun initSoundPool(ctx: Context) {
        if (soundPool != null) return
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build()
            soundPool = pool

            val rawIds = listOf(
                R.raw.sfx_classic_tap,
                R.raw.sfx_classic_tick,
                R.raw.sfx_classic_start,
                R.raw.sfx_classic_stop,
                R.raw.sfx_classic_victory,
                R.raw.sfx_classic_defeat,
                R.raw.sfx_modern_tap,
                R.raw.sfx_modern_tick,
                R.raw.sfx_modern_start,
                R.raw.sfx_modern_stop,
                R.raw.sfx_modern_victory,
                R.raw.sfx_modern_defeat,
                R.raw.sfx_arcade_tap,
                R.raw.sfx_arcade_tick,
                R.raw.sfx_arcade_start,
                R.raw.sfx_arcade_stop,
                R.raw.sfx_arcade_victory,
                R.raw.sfx_arcade_defeat,
                R.raw.sfx_achievement,
            )
            rawIds.forEach { resId ->
                runCatching {
                    loadedSfxIds[resId] = pool.load(ctx, resId, 1)
                }
            }
        }
    }

    private fun getOrCreateToneGenerator(): ToneGenerator? {
        if (toneGenerator == null) {
            toneGenerator = runCatching {
                ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            }.getOrNull()
        }
        return toneGenerator
    }

    @Synchronized
    fun setMusicEnabled(enabled: Boolean) {
        isMusicEnabled = enabled
        updateMusicPlayback()
    }

    @Synchronized
    fun setMusicTrack(track: MusicTrack) {
        if (currentMusicTrack == track) return
        currentMusicTrack = track
        // Release existing player so the newly selected track loads cleanly
        runCatching {
            musicPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        musicPlayer = null
        loadedTrack = null
        updateMusicPlayback()
    }

    @Synchronized
    fun setSoundEffectPack(pack: SoundEffectPack) {
        currentSfxPack = pack
    }

    @Synchronized
    fun setAppForeground(foreground: Boolean) {
        isForeground = foreground
        updateMusicPlayback()
    }

    private fun musicResIdFor(track: MusicTrack): Int {
        return when (track) {
            MusicTrack.CALM_EVENING -> R.raw.gentle_music
            MusicTrack.PERSIAN_LUTE -> R.raw.music_persian_lute
            MusicTrack.MORNING_CAFE -> R.raw.music_morning_cafe
            MusicTrack.FOCUS_ZEN -> R.raw.music_focus_zen
        }
    }

    @Synchronized
    private fun updateMusicPlayback() {
        val ctx = appContext ?: return
        if (isMusicEnabled && isForeground) {
            if (musicPlayer != null && loadedTrack != currentMusicTrack) {
                runCatching {
                    if (musicPlayer?.isPlaying == true) musicPlayer?.stop()
                    musicPlayer?.release()
                }
                musicPlayer = null
                loadedTrack = null
            }

            val player = musicPlayer ?: runCatching {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val resId = musicResIdFor(currentMusicTrack)
                MediaPlayer().apply {
                    setAudioAttributes(attrs)
                    ctx.resources.openRawResourceFd(resId).use { afd ->
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                    prepare()
                    isLooping = true
                    setVolume(0.32f, 0.32f)
                }
            }.getOrNull().also {
                musicPlayer = it
                if (it != null) loadedTrack = currentMusicTrack
            }

            runCatching {
                if (player != null && !player.isPlaying) {
                    player.start()
                }
            }
        } else {
            runCatching {
                musicPlayer?.let { player ->
                    if (player.isPlaying) {
                        player.pause()
                    }
                }
            }
        }
    }

    private fun playRawSfx(resId: Int, volume: Float = 0.85f): Boolean {
        val pool = soundPool ?: return false
        val soundId = loadedSfxIds[resId] ?: return false
        if (soundId == 0) return false
        return runCatching {
            pool.play(soundId, volume, volume, 1, 0, 1.0f) != 0
        }.getOrDefault(false)
    }

    fun playTap() {
        if (!isSoundEnabled) return
        val resId = when (currentSfxPack) {
            SoundEffectPack.CLASSIC_CHIME -> R.raw.sfx_classic_tap
            SoundEffectPack.MODERN_POP -> R.raw.sfx_modern_tap
            SoundEffectPack.ARCADE_SPARK -> R.raw.sfx_arcade_tap
        }
        if (!playRawSfx(resId, volume = 0.72f)) {
            playTone(ToneGenerator.TONE_PROP_BEEP, 45)
        }
    }

    fun playLetterStart() {
        if (!isSoundEnabled) return
        val resId = when (currentSfxPack) {
            SoundEffectPack.CLASSIC_CHIME -> R.raw.sfx_classic_start
            SoundEffectPack.MODERN_POP -> R.raw.sfx_modern_start
            SoundEffectPack.ARCADE_SPARK -> R.raw.sfx_arcade_start
        }
        if (!playRawSfx(resId, volume = 0.85f)) {
            scope.launch {
                playToneImmediate(ToneGenerator.TONE_PROP_ACK, 90)
                delay(110)
                playToneImmediate(ToneGenerator.TONE_PROP_BEEP2, 140)
            }
        }
    }

    fun playTickWarning() {
        if (!isSoundEnabled) return
        val resId = when (currentSfxPack) {
            SoundEffectPack.CLASSIC_CHIME -> R.raw.sfx_classic_tick
            SoundEffectPack.MODERN_POP -> R.raw.sfx_modern_tick
            SoundEffectPack.ARCADE_SPARK -> R.raw.sfx_arcade_tick
        }
        if (!playRawSfx(resId, volume = 0.75f)) {
            playTone(ToneGenerator.TONE_PROP_BEEP, 60)
        }
    }

    fun playRoundStop() {
        if (!isSoundEnabled) return
        val resId = when (currentSfxPack) {
            SoundEffectPack.CLASSIC_CHIME -> R.raw.sfx_classic_stop
            SoundEffectPack.MODERN_POP -> R.raw.sfx_modern_stop
            SoundEffectPack.ARCADE_SPARK -> R.raw.sfx_arcade_stop
        }
        if (!playRawSfx(resId, volume = 0.85f)) {
            scope.launch {
                playToneImmediate(ToneGenerator.TONE_PROP_PROMPT, 180)
                delay(190)
                playToneImmediate(ToneGenerator.TONE_PROP_ACK, 200)
            }
        }
    }

    fun playVictoryChime() {
        if (!isSoundEnabled) return
        val resId = when (currentSfxPack) {
            SoundEffectPack.CLASSIC_CHIME -> R.raw.sfx_classic_victory
            SoundEffectPack.MODERN_POP -> R.raw.sfx_modern_victory
            SoundEffectPack.ARCADE_SPARK -> R.raw.sfx_arcade_victory
        }
        if (!playRawSfx(resId, volume = 0.92f)) {
            scope.launch {
                playToneImmediate(ToneGenerator.TONE_DTMF_1, 90)
                delay(110)
                playToneImmediate(ToneGenerator.TONE_DTMF_5, 90)
                delay(110)
                playToneImmediate(ToneGenerator.TONE_DTMF_9, 180)
            }
        }
    }

    fun playDefeatTone() {
        if (!isSoundEnabled) return
        val resId = when (currentSfxPack) {
            SoundEffectPack.CLASSIC_CHIME -> R.raw.sfx_classic_defeat
            SoundEffectPack.MODERN_POP -> R.raw.sfx_modern_defeat
            SoundEffectPack.ARCADE_SPARK -> R.raw.sfx_arcade_defeat
        }
        if (!playRawSfx(resId, volume = 0.88f)) {
            scope.launch {
                playToneImmediate(ToneGenerator.TONE_DTMF_6, 120)
                delay(130)
                playToneImmediate(ToneGenerator.TONE_DTMF_2, 200)
            }
        }
    }

    fun playAchievementUnlock() {
        if (!isSoundEnabled) return
        if (!playRawSfx(R.raw.sfx_achievement, volume = 0.90f)) {
            playVictoryChime()
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        scope.launch {
            playToneImmediate(toneType, durationMs)
        }
    }

    private fun playToneImmediate(toneType: Int, durationMs: Int) {
        runCatching {
            getOrCreateToneGenerator()?.startTone(toneType, durationMs)
        }
    }

    @Synchronized
    fun release() {
        runCatching {
            musicPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
            musicPlayer = null
            loadedTrack = null
        }
        runCatching {
            soundPool?.release()
            soundPool = null
            loadedSfxIds.clear()
        }
        runCatching {
            toneGenerator?.release()
            toneGenerator = null
        }
    }
}
