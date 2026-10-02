package com.voicenotify.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.voicenotify.PreferenceManager
import com.voicenotify.R
import com.voicenotify.VoiceManager

class UnlockMonitorService : Service() {
    private lateinit var preferences: PreferenceManager
    private var voice: VoiceManager? = null
    private var receiverRegistered = false

    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_USER_PRESENT -> {
                    if (preferences.isUnlockWelcomeEnabled()) {
                        voice?.speak(preferences.getWelcomeMessage())
                    }
                }
                Intent.ACTION_SCREEN_OFF -> {
                    if (preferences.isLockGoodbyeEnabled()) {
                        voice?.speak(preferences.getGoodbyeMessage())
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        preferences = PreferenceManager(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        voice = VoiceManager(this)
        ContextCompat.registerReceiver(
            this,
            unlockReceiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_SCREEN_OFF)
            },
            ContextCompat.RECEIVER_EXPORTED
        )
        receiverRegistered = true
        Log.i(TAG, "Unlock welcome monitor started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int =
        if (preferences.isUnlockWelcomeEnabled() || preferences.isLockGoodbyeEnabled()) {
            START_STICKY
        } else {
            START_NOT_STICKY.also { stopSelf() }
        }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.unlock_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_voice_notify)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.unlock_monitor_notification))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    override fun onDestroy() {
        if (receiverRegistered) unregisterReceiver(unlockReceiver)
        voice?.shutdown()
        voice = null
        Log.i(TAG, "Unlock welcome monitor stopped")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "UnlockMonitorService"
        private const val CHANNEL_ID = "unlock_monitor"
        private const val NOTIFICATION_ID = 9

        fun start(context: Context) {
            val preferences = PreferenceManager(context)
            if (!preferences.isUnlockWelcomeEnabled() && !preferences.isLockGoodbyeEnabled()) return
            ContextCompat.startForegroundService(context, Intent(context, UnlockMonitorService::class.java))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, UnlockMonitorService::class.java))
        }
    }
}
