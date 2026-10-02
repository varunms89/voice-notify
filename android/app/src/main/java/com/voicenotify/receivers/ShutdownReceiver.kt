package com.voicenotify.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean
import com.voicenotify.PreferenceManager
import com.voicenotify.VoiceManager

class ShutdownReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_SHUTDOWN) {
            val preferences = PreferenceManager(context)
            if (preferences.isGoodbyeEnabled()) {
                val pendingResult = goAsync()
                val handler = Handler(Looper.getMainLooper())
                val finished = AtomicBoolean(false)
                val timeout = Runnable {
                    if (finished.compareAndSet(false, true)) pendingResult.finish()
                }
                handler.postDelayed(timeout, VoiceManager.SHUTDOWN_BROADCAST_TIMEOUT_MS)
                VoiceManager.speakOnce(context, preferences.getGoodbyeMessage()) {
                    handler.removeCallbacks(timeout)
                    if (finished.compareAndSet(false, true)) pendingResult.finish()
                }
            }
        }
    }
}
