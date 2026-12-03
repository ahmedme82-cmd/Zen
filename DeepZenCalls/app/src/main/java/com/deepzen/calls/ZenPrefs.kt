package com.deepzen.calls

import android.content.Context
import android.content.SharedPreferences

object ZenPrefs {
    private const val PREF_NAME = "deep_zen_prefs"
    private const val KEY_IS_LOCKED = "is_locked"
    private const val KEY_END_TIME_MS = "end_time_ms"

    private fun prefs(context: Context): SharedPreferences {
        val deviceContext = context.createDeviceProtectedStorageContext()
        return deviceContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun startSession(context: Context, durationMinutes: Int): Long {
        val endTime = System.currentTimeMillis() + durationMinutes * 60_000L
        prefs(context).edit()
            .putBoolean(KEY_IS_LOCKED, true)
            .putLong(KEY_END_TIME_MS, endTime)
            .apply()
        return endTime
    }

    fun clearSession(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_IS_LOCKED, false)
            .putLong(KEY_END_TIME_MS, 0L)
            .apply()
    }

    fun getEndTimeMs(context: Context): Long {
        return prefs(context).getLong(KEY_END_TIME_MS, 0L)
    }

    fun isSessionActive(context: Context): Boolean {
        val p = prefs(context)
        val locked = p.getBoolean(KEY_IS_LOCKED, false)
        if (!locked) return false
        val remaining = p.getLong(KEY_END_TIME_MS, 0L) - System.currentTimeMillis()
        return remaining > 0L
    }
}
