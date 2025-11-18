package com.alfikri.rizky.zenithchain.core.util

import platform.Foundation.NSUserDefaults

actual class LocalConfig {
    private val userDefaults = NSUserDefaults.standardUserDefaults

    actual fun saveApiKey(key: String) {
        userDefaults.setObject(key, KEY_API_KEY)
        userDefaults.synchronize()
    }

    actual fun getApiKey(): String? {
        return userDefaults.stringForKey(KEY_API_KEY)
    }

    actual fun clearApiKey() {
        userDefaults.removeObjectForKey(KEY_API_KEY)
        userDefaults.synchronize()
    }

    actual fun saveTimestamp(key: String, timestamp: Long) {
        userDefaults.setObject(timestamp, key)
        userDefaults.synchronize()
    }

    actual fun getTimestamp(key: String): Long {
        return userDefaults.objectForKey(key)?.toString()?.toLongOrNull() ?: 0L
    }

    actual fun clearTimestamp(key: String) {
        userDefaults.removeObjectForKey(key)
        userDefaults.synchronize()
    }

    actual fun saveThemeMode(mode: String) {
        userDefaults.setObject(mode, KEY_THEME_MODE)
        userDefaults.synchronize()
    }

    actual fun getThemeMode(): String? {
        return userDefaults.stringForKey(KEY_THEME_MODE)
    }

    actual fun saveLocale(locale: String) {
        userDefaults.setObject(locale, KEY_LOCALE)
        userDefaults.synchronize()
    }

    actual fun getLocale(): String? {
        return userDefaults.stringForKey(KEY_LOCALE)
    }

    companion object {
        private const val KEY_API_KEY = "api_key"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LOCALE = "locale"
    }
}
