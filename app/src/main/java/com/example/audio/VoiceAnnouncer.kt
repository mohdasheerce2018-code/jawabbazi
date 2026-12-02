package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.data.local.AppLanguage
import java.util.Locale

/**
 * 100% offline broadcast Voice Announcer powered by Android's built-in TextToSpeech.
 * Prefers Indian English (en-IN) / Hindi (hi-IN) with safe fallback to device default.
 */
class VoiceAnnouncer(context: Context) {
    private val appContext = context.applicationContext

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    private var isReady: Boolean = false

    private var tts: TextToSpeech? = null

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isReady = true
                    applyPreferredLocale(AppLanguage.HINGLISH)
                    tts?.setSpeechRate(1.02f)
                    tts?.setPitch(1.0f)
                } else {
                    isReady = false
                }
            }
        } catch (_: Throwable) {
            isReady = false
            tts = null
        }
    }

    private fun applyPreferredLocale(language: AppLanguage) {
        val engine = tts ?: return
        val candidates = if (language == AppLanguage.HINGLISH) {
            listOf(
                Locale.Builder().setLanguage("en").setRegion("IN").build(),
                Locale.Builder().setLanguage("hi").setRegion("IN").build(),
                Locale.getDefault()
            )
        } else {
            listOf(
                Locale.Builder().setLanguage("en").setRegion("IN").build(),
                Locale.US,
                Locale.getDefault()
            )
        }
        for (locale in candidates) {
            val res = runCatching { engine.setLanguage(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                return
            }
        }
    }

    fun speak(text: String, language: AppLanguage = AppLanguage.HINGLISH, force: Boolean = false) {
        if (!force && !isEnabled) return
        if (!isReady || text.isBlank()) return
        try {
            applyPreferredLocale(language)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jb_${System.currentTimeMillis()}")
        } catch (_: Throwable) {
            // Safe no-op if TTS is unavailable on device
        }
    }

    fun announceTurn(playerName: String, isSteal: Boolean, language: AppLanguage) {
        if (!isEnabled) return
        val line = when {
            isSteal && language == AppLanguage.HINGLISH -> "Steal ka mauka! Ab baari hai $playerName ki."
            isSteal -> "Steal opportunity! Over to $playerName."
            language == AppLanguage.HINGLISH -> "Ab baari hai $playerName ki."
            else -> "Next up: $playerName."
        }
        speak(line, language)
    }

    fun announceRoundComplete(roundNumber: Int, leaderName: String?, leaderScore: Int, language: AppLanguage) {
        if (!isEnabled) return
        val line = if (leaderName != null) {
            if (language == AppLanguage.HINGLISH) {
                "Round $roundNumber complete! Abhi sabse aage hain $leaderName, $leaderScore points ke saath."
            } else {
                "Round $roundNumber complete! Top scorer is $leaderName with $leaderScore points."
            }
        } else {
            "Round $roundNumber complete!"
        }
        speak(line, language)
    }

    fun announcePodiumWinner(winnerName: String, winnerScore: Int, isSolo: Boolean, language: AppLanguage) {
        if (!isEnabled) return
        val line = when {
            isSolo && language == AppLanguage.HINGLISH ->
                "Shandar khel $winnerName! Aapne total $winnerScore points score kiye."
            isSolo ->
                "Stage complete, $winnerName! Your final score is $winnerScore points."
            language == AppLanguage.HINGLISH ->
                "Aaj ke JawabBaazi Champion hain $winnerName, $winnerScore points ke saath! Zordaar taaliyan!"
            else ->
                "Tonight's JawabBaazi Champion is $winnerName with $winnerScore points! What a finale!"
        }
        speak(line, language)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Ignore
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
            // Ignore
        } finally {
            tts = null
            isReady = false
        }
    }
}
