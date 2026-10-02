package com.voicenotify.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.voicenotify.services.VoiceService

class PowerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> VoiceService.start(context)
            Intent.ACTION_POWER_DISCONNECTED -> VoiceService.stop(context)
        }
    }
}
