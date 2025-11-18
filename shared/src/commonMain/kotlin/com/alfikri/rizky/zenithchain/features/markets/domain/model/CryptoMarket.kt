package com.alfikri.rizky.zenithchain.features.markets.domain.model

/**
 * Domain model representing cryptocurrency market data.
 *
 * This model contains comprehensive market information including:
 * - Basic identification (coin ID, symbol, name)
 * - Current pricing data
 * - Market capitalization and volume metrics
 * - 24-hour price changes and percentage movements
 * - 1-hour price change percentage (optional)
 *
 * Data sourced from CoinGecko /coins/markets API endpoint.
 */
data class CryptoMarket(
    val coinId: String,
    val symbol: String,
    val name: String,
    val imageUrl: String,
    val currentPrice: Double?,
    val marketCap: Double?,
    val marketCapRank: Int,
    val totalVolume: Double?,
    val high24h: Double?,
    val low24h: Double?,
    val priceChange24h: Double?,
    val priceChangePercentage24h: Double?,
    val priceChangePercentage1h: Double?,
    val lastUpdated: String?
)
