package com.alfikri.rizky.zenithchain.util

/**
 * Fake implementation of LocalConfig for testing
 */
class FakeLocalConfig {
    private val timestamps = mutableMapOf<String, Long>()
    private var apiKey: String? = null
    private var themeMode: String? = null
    private var locale: String? = null

    fun saveApiKey(key: String) {
        apiKey = key
    }

    fun getApiKey(): String? {
        return apiKey
    }

    fun clearApiKey() {
        apiKey = null
    }

    fun saveTimestamp(key: String, timestamp: Long) {
        timestamps[key] = timestamp
    }

    fun getTimestamp(key: String): Long {
        return timestamps[key] ?: 0L
    }

    fun clearTimestamp(key: String) {
        timestamps.remove(key)
    }

    fun saveThemeMode(mode: String) {
        themeMode = mode
    }

    fun getThemeMode(): String? {
        return themeMode
    }

    fun saveLocale(localeValue: String) {
        locale = localeValue
    }

    fun getLocale(): String? {
        return locale
    }

    fun clear() {
        timestamps.clear()
        apiKey = null
        themeMode = null
        locale = null
    }

    fun getAllTimestamps(): Map<String, Long> = timestamps.toMap()
}
