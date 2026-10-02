package com.voicenotify

import android.content.Context
import android.content.SharedPreferences

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("voice_notify_prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_WELCOME_MESSAGE = "welcome_message"
        const val KEY_GOODBYE_MESSAGE = "goodbye_message"
        const val KEY_WELCOME_ENABLED = "welcome_enabled"
        const val KEY_UNLOCK_WELCOME_ENABLED = "unlock_welcome_enabled"
        const val KEY_GOODBYE_ENABLED = "goodbye_enabled"
        const val KEY_LOCK_GOODBYE_ENABLED = "lock_goodbye_enabled"
        const val KEY_CHARGE_UPDATES_ENABLED = "charge_updates_enabled"
        const val KEY_FULL_ENABLED = "full_enabled"
        const val DEFAULT_WELCOME = "Welcome to your device"
        const val DEFAULT_GOODBYE = "Goodbye, see you later"
    }

    fun getWelcomeMessage(): String {
        return prefs.getString(KEY_WELCOME_MESSAGE, DEFAULT_WELCOME) ?: DEFAULT_WELCOME
    }

    fun setWelcomeMessage(message: String) {
        prefs.edit().putString(KEY_WELCOME_MESSAGE, message).apply()
    }

    fun getGoodbyeMessage(): String {
        return prefs.getString(KEY_GOODBYE_MESSAGE, DEFAULT_GOODBYE) ?: DEFAULT_GOODBYE
    }

    fun setGoodbyeMessage(message: String) {
        prefs.edit().putString(KEY_GOODBYE_MESSAGE, message).apply()
    }

    fun isWelcomeEnabled() = prefs.getBoolean(KEY_WELCOME_ENABLED, true)
    fun setWelcomeEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_WELCOME_ENABLED, enabled).apply()
    fun isUnlockWelcomeEnabled() = prefs.getBoolean(KEY_UNLOCK_WELCOME_ENABLED, true)
    fun setUnlockWelcomeEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_UNLOCK_WELCOME_ENABLED, enabled).apply()
    fun isGoodbyeEnabled() = prefs.getBoolean(KEY_GOODBYE_ENABLED, true)
    fun setGoodbyeEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_GOODBYE_ENABLED, enabled).apply()
    fun isLockGoodbyeEnabled() = prefs.getBoolean(KEY_LOCK_GOODBYE_ENABLED, true)
    fun setLockGoodbyeEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_LOCK_GOODBYE_ENABLED, enabled).apply()
    fun areChargeUpdatesEnabled() = prefs.getBoolean(KEY_CHARGE_UPDATES_ENABLED, true)
    fun setChargeUpdatesEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_CHARGE_UPDATES_ENABLED, enabled).apply()
    fun isFullEnabled() = prefs.getBoolean(KEY_FULL_ENABLED, true)
    fun setFullEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_FULL_ENABLED, enabled).apply()
}
