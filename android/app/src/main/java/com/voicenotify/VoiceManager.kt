package com.voicenotify

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

class VoiceManager(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)
    private var ready = false
    private val pending = mutableListOf<Pair<String, String>>()

    override fun onInit(status: Int) {
        val engine = tts ?: return
        if (status != TextToSpeech.SUCCESS) {
            Log.e(TAG, "TTS initialization failed with status $status")
            callbacks.values.toList().forEach { it?.invoke() }
            callbacks.clear()
            shutdown()
            return
        }
        ready = true
        val preferredLocale = Locale.getDefault()
        val preferredStatus = engine.setLanguage(preferredLocale)
        if (preferredStatus < TextToSpeech.LANG_AVAILABLE) {
            Log.w(TAG, "TTS locale $preferredLocale unavailable ($preferredStatus); trying English (US)")
            val fallbackStatus = engine.setLanguage(Locale.US)
            if (fallbackStatus < TextToSpeech.LANG_AVAILABLE) {
                Log.e(TAG, "TTS fallback locale unavailable: $fallbackStatus")
            } else {
                Log.i(TAG, "Using TTS fallback locale ${Locale.US}: $fallbackStatus")
            }
        } else {
            Log.i(TAG, "TTS initialized with locale $preferredLocale: $preferredStatus")
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                Log.d(TAG, "TTS started utterance $utteranceId")
            }

            override fun onError(utteranceId: String?) {
                Log.e(TAG, "TTS failed utterance $utteranceId")
                finishUtterance(utteranceId)
            }

            override fun onDone(utteranceId: String?) {
                Log.d(TAG, "TTS completed utterance $utteranceId")
                finishUtterance(utteranceId)
            }
        })
        pending.toList().forEach { (text, id) -> speakNow(text, id) }
        pending.clear()
    }

    private val callbacks = mutableMapOf<String, (() -> Unit)?>()

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        val id = "voice-notify-${System.nanoTime()}"
        Log.i(TAG, "Queueing TTS utterance $id")
        callbacks[id] = onDone
        if (ready) speakNow(text, id) else pending.add(text to id)
    }

    private fun speakNow(text: String, id: String) {
        val params = Bundle()
        val result = tts?.speak(text, TextToSpeech.QUEUE_ADD, params, id)
        Log.i(TAG, "TTS speak returned $result for utterance $id")
        if (result != TextToSpeech.SUCCESS) {
            finishUtterance(id)
        }
    }

    private fun finishUtterance(id: String?) {
        val callback = id?.let { callbacks.remove(it) }
        callback?.invoke()
    }

    fun shutdown() {
        pending.clear()
        callbacks.clear()
        ready = false
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        private const val TAG = "VoiceNotifyTTS"
        const val BOOT_BROADCAST_TIMEOUT_MS = 1500L
        const val SHUTDOWN_BROADCAST_TIMEOUT_MS = 1500L

        fun speakOnce(context: Context, text: String, onDone: () -> Unit = {}) {
            val speaker = VoiceManager(context)
            speaker.speak(text) {
                speaker.shutdown()
                onDone()
            }
        }
    }
}
