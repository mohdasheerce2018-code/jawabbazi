package com.example.audio

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Zero-asset synthesized broadcast sound engine backed by Android ToneGenerator.
 * Guaranteed never to crash from missing raw audio files or muted audio devices.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isMuted: Boolean = false

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 82)
    } catch (_: Throwable) {
        null
    }

    fun playTileReveal() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_PROP_ACK, 130)
    }

    fun playCorrect() {
        if (isMuted) return
        scope.launch {
            playTone(ToneGenerator.TONE_DTMF_5, 95)
            delay(100)
            playTone(ToneGenerator.TONE_DTMF_9, 160)
        }
    }

    fun playStrike() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_SUP_ERROR, 320)
    }

    fun playPassSteal() {
        if (isMuted) return
        scope.launch {
            playTone(ToneGenerator.TONE_PROP_BEEP2, 110)
            delay(120)
            playTone(ToneGenerator.TONE_PROP_PROMPT, 140)
        }
    }

    fun playTimerTick() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_PROP_BEEP, 55)
    }

    fun playTimerEnd() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 450)
    }

    fun playSpinTick() {
        if (isMuted) return
        playTone(ToneGenerator.TONE_DTMF_2, 40)
    }

    fun playFanfare() {
        if (isMuted) return
        scope.launch {
            val sequence = listOf(
                ToneGenerator.TONE_DTMF_1 to 110,
                ToneGenerator.TONE_DTMF_5 to 110,
                ToneGenerator.TONE_DTMF_8 to 120,
                ToneGenerator.TONE_DTMF_9 to 280
            )
            for ((tone, duration) in sequence) {
                if (isMuted) break
                playTone(tone, duration)
                delay(duration + 45L)
            }
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        try {
            toneGenerator?.startTone(toneType, durationMs)
        } catch (_: Throwable) {
            // Safe no-op if audio device is unavailable
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
            // Ignore release errors
        }
    }
}
