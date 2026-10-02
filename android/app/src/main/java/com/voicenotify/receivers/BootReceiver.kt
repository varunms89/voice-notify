package com.voicenotify.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import com.voicenotify.PreferenceManager
import com.voicenotify.VoiceManager
import com.voicenotify.services.UnlockMonitorService
import com.voicenotify.services.VoiceService
import java.util.concurrent.atomic.AtomicBoolean

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val preferences = PreferenceManager(context)
        if (preferences.isUnlockWelcomeEnabled() || preferences.isLockGoodbyeEnabled()) {
            UnlockMonitorService.start(context)
        }
        if (preferences.isWelcomeEnabled()) {
            val pendingResult = goAsync()
            val handler = Handler(Looper.getMainLooper())
            val finished = AtomicBoolean(false)
            val timeout = Runnable {
                if (finished.compareAndSet(false, true)) pendingResult.finish()
            }
            handler.postDelayed(timeout, VoiceManager.BOOT_BROADCAST_TIMEOUT_MS)
            VoiceManager.speakOnce(context, preferences.getWelcomeMessage()) {
                handler.removeCallbacks(timeout)
                if (finished.compareAndSet(false, true)) pendingResult.finish()
            }
        }

        val battery = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val plugged = battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        if (plugged != 0) {
            VoiceService.start(context)
        }
    }
}
