package com.alfikri.rizky.zenithchain.util

import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.dto.ExchangeRatesResponseDto
import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.dto.RateInfoDto
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import com.alfikri.rizky.zenithchain.features.markets.data.remote.dto.CryptoMarketDto
import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket

/**
 * Test data factory for creating sample domain models and DTOs
 */
object TestData {

    // Crypto Markets Test Data
    fun createCryptoMarket(
        coinId: String = "bitcoin",
        symbol: String = "btc",
        name: String = "Bitcoin",
        imageUrl: String = "https://example.com/btc.png",
        currentPrice: Double = 50000.0,
        marketCap: Double = 1000000000.0,
        marketCapRank: Int = 1,
        totalVolume: Double = 50000000.0,
        high24h: Double = 51000.0,
        low24h: Double = 49000.0,
        priceChange24h: Double = 1000.0,
        priceChangePercentage24h: Double = 2.0,
        priceChangePercentage1h: Double? = 0.5,
        lastUpdated: String = "2024-01-01T00:00:00.000Z"
    ) = CryptoMarket(
        coinId = coinId,
        symbol = symbol,
        name = name,
        imageUrl = imageUrl,
        currentPrice = currentPrice,
        marketCap = marketCap,
        marketCapRank = marketCapRank,
        totalVolume = totalVolume,
        high24h = high24h,
        low24h = low24h,
        priceChange24h = priceChange24h,
        priceChangePercentage24h = priceChangePercentage24h,
        priceChangePercentage1h = priceChangePercentage1h,
        lastUpdated = lastUpdated
    )

    fun createCryptoMarketDto(
        id: String = "bitcoin",
        symbol: String = "btc",
        name: String = "Bitcoin",
        image: String = "https://example.com/btc.png",
        currentPrice: Double? = 50000.0,
        marketCap: Double? = 1000000000.0,
        marketCapRank: Int? = 1,
        totalVolume: Double? = 50000000.0,
        high24h: Double? = 51000.0,
        low24h: Double? = 49000.0,
        priceChange24h: Double? = 1000.0,
        priceChangePercentage24h: Double? = 2.0,
        priceChangePercentage1hInCurrency: Double? = 0.5,
        lastUpdated: String = "2024-01-01T00:00:00.000Z"
    ) = CryptoMarketDto(
        id = id,
        symbol = symbol,
        name = name,
        image = image,
        currentPrice = currentPrice,
        marketCap = marketCap,
        marketCapRank = marketCapRank,
        totalVolume = totalVolume,
        high24h = high24h,
        low24h = low24h,
        priceChange24h = priceChange24h,
        priceChangePercentage24h = priceChangePercentage24h,
        priceChangePercentage1h = priceChangePercentage1hInCurrency,
        lastUpdated = lastUpdated
    )

    // Exchange Rate Test Data
    fun createExchangeRate(
        currencyId: String = "ethereum",
        name: String = "Ethereum",
        unit: String = "ETH",
        value: Double = 0.05,
        type: String = "crypto"
    ) = ExchangeRate(
        currencyId = currencyId,
        name = name,
        unit = unit,
        value = value,
        type = type
    )

    fun createRateInfoDto(
        name: String = "Ethereum",
        unit: String = "ETH",
        value: Double = 0.05,
        type: String = "crypto"
    ) = RateInfoDto(
        name = name,
        unit = unit,
        value = value,
        type = type
    )

    fun createExchangeRatesResponseDto(
        rates: Map<String, RateInfoDto> = mapOf(
            "eth" to createRateInfoDto(name = "Ethereum", unit = "ETH", value = 0.05, type = "crypto"),
            "ltc" to createRateInfoDto(name = "Litecoin", unit = "LTC", value = 0.002, type = "crypto"),
            "usd" to createRateInfoDto(name = "US Dollar", unit = "$", value = 50000.0, type = "fiat")
        )
    ) = ExchangeRatesResponseDto(rates = rates)

    // Sample lists for testing
    fun createCryptoMarketList() = listOf(
        createCryptoMarket(coinId = "bitcoin", symbol = "btc", name = "Bitcoin", marketCapRank = 1),
        createCryptoMarket(coinId = "ethereum", symbol = "eth", name = "Ethereum", currentPrice = 3000.0, marketCapRank = 2),
        createCryptoMarket(coinId = "cardano", symbol = "ada", name = "Cardano", currentPrice = 1.5, marketCapRank = 3)
    )

    fun createExchangeRateList() = listOf(
        createExchangeRate(currencyId = "ethereum", name = "Ethereum", unit = "ETH", value = 0.05),
        createExchangeRate(currencyId = "litecoin", name = "Litecoin", unit = "LTC", value = 0.002),
        createExchangeRate(currencyId = "cardano", name = "Cardano", unit = "ADA", value = 0.00003)
    )
}
