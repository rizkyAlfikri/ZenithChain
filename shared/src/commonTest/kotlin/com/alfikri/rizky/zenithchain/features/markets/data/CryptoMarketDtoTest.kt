package com.alfikri.rizky.zenithchain.features.markets.data

import com.alfikri.rizky.zenithchain.features.markets.data.remote.dto.toDomain
import com.alfikri.rizky.zenithchain.util.TestData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Unit tests for CryptoMarketDto extension functions
 */
class CryptoMarketDtoTest {

    @Test
    fun `toDomain converts DTO to domain model correctly`() {
        // Given
        val dto = TestData.createCryptoMarketDto(
            id = "bitcoin",
            symbol = "btc",
            name = "Bitcoin",
            image = "https://example.com/btc.png",
            currentPrice = 50000.0,
            marketCap = 1000000000.0,
            marketCapRank = 1,
            totalVolume = 50000000.0,
            high24h = 51000.0,
            low24h = 49000.0,
            priceChange24h = 1000.0,
            priceChangePercentage24h = 2.0,
            priceChangePercentage1hInCurrency = 0.5,
            lastUpdated = "2024-01-01T00:00:00.000Z"
        )

        // When
        val domain = dto.toDomain()

        // Then
        assertEquals("bitcoin", domain.coinId)
        assertEquals("btc", domain.symbol)
        assertEquals("Bitcoin", domain.name)
        assertEquals("https://example.com/btc.png", domain.imageUrl)
        assertEquals(50000.0, domain.currentPrice)
        assertEquals(1000000000.0, domain.marketCap)
        assertEquals(1, domain.marketCapRank)
        assertEquals(50000000.0, domain.totalVolume)
        assertEquals(51000.0, domain.high24h)
        assertEquals(49000.0, domain.low24h)
        assertEquals(1000.0, domain.priceChange24h)
        assertEquals(2.0, domain.priceChangePercentage24h)
        assertEquals(0.5, domain.priceChangePercentage1h)
        assertEquals("2024-01-01T00:00:00.000Z", domain.lastUpdated)
    }

    @Test
    fun `toDomain handles null values correctly`() {
        // Given
        val dto = TestData.createCryptoMarketDto(
            currentPrice = null,
            marketCap = null,
            marketCapRank = null,
            totalVolume = null,
            high24h = null,
            low24h = null,
            priceChange24h = null,
            priceChangePercentage24h = null,
            priceChangePercentage1hInCurrency = null
        )

        // When
        val domain = dto.toDomain()

        // Then
        assertNull(domain.currentPrice)
        assertNull(domain.marketCap)
        assertEquals(0, domain.marketCapRank) // Defaults to 0
        assertNull(domain.totalVolume)
        assertNull(domain.high24h)
        assertNull(domain.low24h)
        assertNull(domain.priceChange24h)
        assertNull(domain.priceChangePercentage24h)
        assertNull(domain.priceChangePercentage1h)
    }

    @Test
    fun `toDomain preserves all non-null values`() {
        // Given
        val dto = TestData.createCryptoMarketDto(
            id = "ethereum",
            symbol = "eth",
            name = "Ethereum",
            currentPrice = 3000.0,
            marketCapRank = 2
        )

        // When
        val domain = dto.toDomain()

        // Then
        assertEquals("ethereum", domain.coinId)
        assertEquals("eth", domain.symbol)
        assertEquals("Ethereum", domain.name)
        assertEquals(3000.0, domain.currentPrice)
        assertEquals(2, domain.marketCapRank)
    }
}
