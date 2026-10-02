package com.voicenotify

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.material.materialswitch.MaterialSwitch
import com.voicenotify.services.UnlockMonitorService
import com.voicenotify.services.VoiceService

class MainActivity : AppCompatActivity() {
    private lateinit var preferences: PreferenceManager
    private lateinit var welcomeMessage: EditText
    private lateinit var goodbyeMessage: EditText
    private lateinit var welcomeSwitch: MaterialSwitch
    private lateinit var unlockWelcomeSwitch: MaterialSwitch
    private lateinit var goodbyeSwitch: MaterialSwitch
    private lateinit var lockGoodbyeSwitch: MaterialSwitch
    private lateinit var chargeUpdatesSwitch: MaterialSwitch
    private lateinit var fullSwitch: MaterialSwitch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        preferences = PreferenceManager(this)

        welcomeMessage = findViewById(R.id.et_welcome_message)
        goodbyeMessage = findViewById(R.id.et_goodbye_message)
        welcomeSwitch = findViewById(R.id.switch_welcome)
        unlockWelcomeSwitch = findViewById(R.id.switch_unlock_welcome)
        goodbyeSwitch = findViewById(R.id.switch_goodbye)
        lockGoodbyeSwitch = findViewById(R.id.switch_lock_goodbye)
        chargeUpdatesSwitch = findViewById(R.id.switch_charge_updates)
        fullSwitch = findViewById(R.id.switch_full)
        loadSettings()

        findViewById<Button>(R.id.btn_save_settings).setOnClickListener { saveSettings() }
        findViewById<Button>(R.id.btn_battery_settings).setOnClickListener {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
        findViewById<Button>(R.id.btn_test_welcome).setOnClickListener {
            saveSettings()
            VoiceManager.speakOnce(this, welcomeMessage.text.toString().trim())
        }
        findViewById<Button>(R.id.btn_test_goodbye).setOnClickListener {
            saveSettings()
            VoiceManager.speakOnce(this, goodbyeMessage.text.toString().trim())
        }
        requestNotificationPermission()
        updateUnlockMonitor()
        updateChargingMonitor()
    }

    private fun loadSettings() {
        welcomeMessage.setText(preferences.getWelcomeMessage())
        goodbyeMessage.setText(preferences.getGoodbyeMessage())
        welcomeSwitch.isChecked = preferences.isWelcomeEnabled()
        unlockWelcomeSwitch.isChecked = preferences.isUnlockWelcomeEnabled()
        goodbyeSwitch.isChecked = preferences.isGoodbyeEnabled()
        lockGoodbyeSwitch.isChecked = preferences.isLockGoodbyeEnabled()
        chargeUpdatesSwitch.isChecked = preferences.areChargeUpdatesEnabled()
        fullSwitch.isChecked = preferences.isFullEnabled()
    }

    private fun saveSettings() {
        val welcome = welcomeMessage.text.toString().trim()
        val goodbye = goodbyeMessage.text.toString().trim()
        if (welcome.isBlank() || goodbye.isBlank()) {
            Toast.makeText(this, R.string.settings_required, Toast.LENGTH_SHORT).show()
            return
        }
        preferences.setWelcomeMessage(welcome)
        preferences.setGoodbyeMessage(goodbye)
        preferences.setWelcomeEnabled(welcomeSwitch.isChecked)
        preferences.setUnlockWelcomeEnabled(unlockWelcomeSwitch.isChecked)
        preferences.setGoodbyeEnabled(goodbyeSwitch.isChecked)
        preferences.setLockGoodbyeEnabled(lockGoodbyeSwitch.isChecked)
        preferences.setChargeUpdatesEnabled(chargeUpdatesSwitch.isChecked)
        preferences.setFullEnabled(fullSwitch.isChecked)
        Toast.makeText(this, R.string.toast_saved, Toast.LENGTH_SHORT).show()

        updateUnlockMonitor()
        updateChargingMonitor()
    }

    private fun updateChargingMonitor() {
        val battery = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val plugged = battery?.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        if (plugged != 0) VoiceService.start(this) else VoiceService.stop(this)
    }

    private fun updateUnlockMonitor() {
        if (preferences.isUnlockWelcomeEnabled() || preferences.isLockGoodbyeEnabled()) {
            UnlockMonitorService.start(this)
        } else {
            UnlockMonitorService.stop(this)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_NOTIFICATIONS
            )
        }
    }

    companion object {
        private const val REQUEST_NOTIFICATIONS = 12
    }
}
