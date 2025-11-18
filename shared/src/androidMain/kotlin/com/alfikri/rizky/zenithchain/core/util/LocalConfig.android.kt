package com.alfikri.rizky.zenithchain.core.util

import android.content.Context
import android.content.SharedPreferences

actual class LocalConfig(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("zenith_chain_prefs", Context.MODE_PRIVATE)

    actual fun saveApiKey(key: String) {
        prefs.edit().putString(KEY_API_KEY, key).apply()
    }

    actual fun getApiKey(): String? {
        return prefs.getString(KEY_API_KEY, null)
    }

    actual fun clearApiKey() {
        prefs.edit().remove(KEY_API_KEY).apply()
    }

    actual fun saveTimestamp(key: String, timestamp: Long) {
        prefs.edit().putLong(key, timestamp).apply()
    }

    actual fun getTimestamp(key: String): Long {
        return prefs.getLong(key, 0L)
    }

    actual fun clearTimestamp(key: String) {
        prefs.edit().remove(key).apply()
    }

    actual fun saveThemeMode(mode: String) {
        prefs.edit().putString(KEY_THEME_MODE, mode).apply()
    }

    actual fun getThemeMode(): String? {
        return prefs.getString(KEY_THEME_MODE, null)
    }

    actual fun saveLocale(locale: String) {
        prefs.edit().putString(KEY_LOCALE, locale).apply()
    }

    actual fun getLocale(): String? {
        return prefs.getString(KEY_LOCALE, null)
    }

    companion object {
        private const val KEY_API_KEY = "api_key"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LOCALE = "locale"
    }
}
