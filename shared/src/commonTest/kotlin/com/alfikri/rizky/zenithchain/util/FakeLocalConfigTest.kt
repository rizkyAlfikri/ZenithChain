package com.alfikri.rizky.zenithchain.util

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for FakeLocalConfig
 */
class FakeLocalConfigTest {

    private lateinit var config: FakeLocalConfig

    @BeforeTest
    fun setup() {
        config = FakeLocalConfig()
    }

    @Test
    fun `saveApiKey and getApiKey work correctly`() {
        // When
        config.saveApiKey("test-api-key")

        // Then
        assertEquals("test-api-key", config.getApiKey())
    }

    @Test
    fun `clearApiKey removes api key`() {
        // Given
        config.saveApiKey("test-api-key")

        // When
        config.clearApiKey()

        // Then
        assertNull(config.getApiKey())
    }

    @Test
    fun `saveTimestamp and getTimestamp work correctly`() {
        // Given
        val timestamp = 1234567890L

        // When
        config.saveTimestamp("test_key", timestamp)

        // Then
        assertEquals(timestamp, config.getTimestamp("test_key"))
    }

    @Test
    fun `getTimestamp returns 0 for non-existent key`() {
        // When
        val result = config.getTimestamp("non_existent_key")

        // Then
        assertEquals(0L, result)
    }

    @Test
    fun `clearTimestamp removes timestamp`() {
        // Given
        config.saveTimestamp("test_key", 12345L)

        // When
        config.clearTimestamp("test_key")

        // Then
        assertEquals(0L, config.getTimestamp("test_key"))
    }

    @Test
    fun `saveThemeMode and getThemeMode work correctly`() {
        // When
        config.saveThemeMode("dark")

        // Then
        assertEquals("dark", config.getThemeMode())
    }

    @Test
    fun `saveLocale and getLocale work correctly`() {
        // When
        config.saveLocale("en_US")

        // Then
        assertEquals("en_US", config.getLocale())
    }

    @Test
    fun `clear removes all data`() {
        // Given
        config.saveApiKey("api-key")
        config.saveTimestamp("timestamp1", 100L)
        config.saveTimestamp("timestamp2", 200L)
        config.saveThemeMode("dark")
        config.saveLocale("en_US")

        // When
        config.clear()

        // Then
        assertNull(config.getApiKey())
        assertEquals(0L, config.getTimestamp("timestamp1"))
        assertEquals(0L, config.getTimestamp("timestamp2"))
        assertNull(config.getThemeMode())
        assertNull(config.getLocale())
    }

    @Test
    fun `multiple timestamps can be stored independently`() {
        // When
        config.saveTimestamp("key1", 100L)
        config.saveTimestamp("key2", 200L)
        config.saveTimestamp("key3", 300L)

        // Then
        assertEquals(100L, config.getTimestamp("key1"))
        assertEquals(200L, config.getTimestamp("key2"))
        assertEquals(300L, config.getTimestamp("key3"))
    }

    @Test
    fun `getAllTimestamps returns all saved timestamps`() {
        // Given
        config.saveTimestamp("key1", 100L)
        config.saveTimestamp("key2", 200L)

        // When
        val allTimestamps = config.getAllTimestamps()

        // Then
        assertEquals(2, allTimestamps.size)
        assertEquals(100L, allTimestamps["key1"])
        assertEquals(200L, allTimestamps["key2"])
    }

    @Test
    fun `overwriting values works correctly`() {
        // Given
        config.saveApiKey("old-key")
        config.saveTimestamp("test", 100L)
        config.saveThemeMode("light")

        // When
        config.saveApiKey("new-key")
        config.saveTimestamp("test", 200L)
        config.saveThemeMode("dark")

        // Then
        assertEquals("new-key", config.getApiKey())
        assertEquals(200L, config.getTimestamp("test"))
        assertEquals("dark", config.getThemeMode())
    }

    @Test
    fun `empty values work correctly`() {
        // When
        config.saveApiKey("")
        config.saveThemeMode("")
        config.saveLocale("")

        // Then
        assertEquals("", config.getApiKey())
        assertEquals("", config.getThemeMode())
        assertEquals("", config.getLocale())
    }

    @Test
    fun `getAllTimestamps returns empty map when no timestamps saved`() {
        // When
        val allTimestamps = config.getAllTimestamps()

        // Then
        assertTrue(allTimestamps.isEmpty())
    }

    @Test
    fun `timestamp keys with special characters work correctly`() {
        // When
        config.saveTimestamp("last_fetch_timestamp", 100L)
        config.saveTimestamp("cache.timestamp.markets", 200L)
        config.saveTimestamp("timestamp-with-dashes", 300L)

        // Then
        assertEquals(100L, config.getTimestamp("last_fetch_timestamp"))
        assertEquals(200L, config.getTimestamp("cache.timestamp.markets"))
        assertEquals(300L, config.getTimestamp("timestamp-with-dashes"))
    }
}
