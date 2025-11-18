package com.alfikri.rizky.zenithchain.core.util

expect class LocalConfig {
    fun saveApiKey(key: String)
    fun getApiKey(): String?
    fun clearApiKey()

    fun saveTimestamp(key: String, timestamp: Long)
    fun getTimestamp(key: String): Long
    fun clearTimestamp(key: String)

    // Theme preferences
    fun saveThemeMode(mode: String)
    fun getThemeMode(): String?

    // Locale preferences
    fun saveLocale(locale: String)
    fun getLocale(): String?
}
