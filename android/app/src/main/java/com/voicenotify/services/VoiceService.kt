package com.voicenotify.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.voicenotify.PreferenceManager
import com.voicenotify.R
import com.voicenotify.VoiceManager

class VoiceService : Service() {
    private lateinit var preferences: PreferenceManager
    private lateinit var voice: VoiceManager
    private var batteryReceiverRegistered = false
    private var lastAnnouncedStep = -1
    private var announcedFull = false
    private var chargingStartedAtMs = 0L
    private var chargingStartPercent = -1

    private val batteryReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != Intent.ACTION_BATTERY_CHANGED) return
            handleBattery(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        preferences = PreferenceManager(this)
        voice = VoiceManager(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val stickyBattery = registerReceiver(batteryReceiver, filter)
        batteryReceiverRegistered = true
        stickyBattery?.let(::handleBattery)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!preferences.areChargeUpdatesEnabled() && !preferences.isFullEnabled()) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun handleBattery(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (level < 0) return
        val percent = (level * 100 / scale).coerceIn(0, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        if (plugged == 0) {
            stopSelf()
            return
        }
        if (!charging) return

        if (chargingStartedAtMs == 0L) {
            chargingStartedAtMs = SystemClock.elapsedRealtime()
            chargingStartPercent = percent
        }

        val full = status == BatteryManager.BATTERY_STATUS_FULL || percent >= 100
        if (full) {
            if (!announcedFull && preferences.isFullEnabled()) {
                voice.speak(getString(R.string.battery_full))
            }
            announcedFull = true
            lastAnnouncedStep = 10
            return
        }

        announcedFull = false
        val step = percent / 10
        if (preferences.areChargeUpdatesEnabled() && (lastAnnouncedStep < 0 || step > lastAnnouncedStep)) {
            lastAnnouncedStep = step
            val estimateMs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                getSystemService(BatteryManager::class.java).computeChargeTimeRemaining()
            } else {
                -1L
            }
            val remainingMs = estimateMs.takeIf { it > 0 } ?: estimateFromObservedRate(percent)
            val message = if (remainingMs != null) {
                val minutes = ((remainingMs + 59_999) / 60_000).toInt().coerceAtLeast(1)
                resources.getQuantityString(R.plurals.battery_charging_with_time, minutes, percent, minutes)
            } else {
                getString(R.string.battery_charging_calculating, percent)
            }
            voice.speak(message)
        }
    }

    private fun estimateFromObservedRate(percent: Int): Long? {
        val elapsedMs = SystemClock.elapsedRealtime() - chargingStartedAtMs
        val percentageGained = percent - chargingStartPercent
        if (percentageGained < 2 || elapsedMs <= 0) return null
        val remainingPercent = 100 - percent
        return (elapsedMs.toDouble() / percentageGained * remainingPercent).toLong()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.charging_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.charging_notification))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    override fun onDestroy() {
        if (batteryReceiverRegistered) unregisterReceiver(batteryReceiver)
        voice.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "charging_voice"
        private const val NOTIFICATION_ID = 7
        fun start(context: Context) {
            val preferences = PreferenceManager(context)
            if (!preferences.areChargeUpdatesEnabled() && !preferences.isFullEnabled()) {
                context.stopService(Intent(context, VoiceService::class.java))
                return
            }
            val intent = Intent(context, VoiceService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, VoiceService::class.java))
        }
    }
}
