package com.tertiaryinfotech.daodejing.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Reads Chinese text aloud with Android's on-device speech synthesizer (Mandarin, zh-CN).
 * Fully offline once a Chinese voice is installed — mirrors the iOS SpeechManager.
 */
class SpeechManager(context: Context) {

    /** The chapter id currently being spoken, or null when idle. */
    var speakingChapter by mutableStateOf<Int?>(null)
        private set

    /** Speech rate, 0.6 (slow) ... 1.4 (fast); 1.0 is the engine default. */
    var rate by mutableFloatStateOf(0.95f)

    private var ready = false
    private val mainHandler = Handler(Looper.getMainLooper())

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
            applyMandarinVoice()
        }
    }

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                mainHandler.post { speakingChapter = null }
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { speakingChapter = null }
            }
            override fun onError(utteranceId: String?, errorCode: Int) {
                mainHandler.post { speakingChapter = null }
            }
        })
    }

    fun isSpeaking(chapterId: Int): Boolean = speakingChapter == chapterId

    /** Toggle playback for a chapter: speak it, or stop if it is already speaking. */
    fun toggle(text: String, chapterId: Int) {
        if (speakingChapter == chapterId) stop() else speak(text, chapterId)
    }

    fun speak(text: String, chapterId: Int) {
        if (!ready) return
        tts.stop()
        tts.setSpeechRate(rate)
        tts.setPitch(1.0f)
        speakingChapter = chapterId
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chapter-$chapterId")
    }

    fun stop() {
        tts.stop()
        speakingChapter = null
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }

    /** Prefer a Simplified-Chinese Mandarin voice. */
    private fun applyMandarinVoice() {
        tts.language = Locale.SIMPLIFIED_CHINESE
        val zhVoice = runCatching {
            tts.voices?.filter { v ->
                v.locale.language == "zh" && !v.isNetworkConnectionRequired
            }?.minByOrNull { it.latency }
        }.getOrNull()
        if (zhVoice != null) tts.voice = zhVoice
    }
}
