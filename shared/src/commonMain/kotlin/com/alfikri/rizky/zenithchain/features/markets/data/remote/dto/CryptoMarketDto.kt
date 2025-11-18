package com.alfikri.rizky.zenithchain.features.markets.data.remote.dto

import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for cryptocurrency market data from CoinGecko API.
 *
 * Maps to response from: GET /coins/markets
 * Example: https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&order=market_cap_desc
 *
 * This DTO matches the exact JSON structure returned by CoinGecko API.
 */
@Serializable
data class CryptoMarketDto(
    @SerialName("id")
    val id: String,

    @SerialName("symbol")
    val symbol: String,

    @SerialName("name")
    val name: String,

    @SerialName("image")
    val image: String,

    @SerialName("current_price")
    val currentPrice: Double?,

    @SerialName("market_cap")
    val marketCap: Double?,

    @SerialName("market_cap_rank")
    val marketCapRank: Int?,

    @SerialName("total_volume")
    val totalVolume: Double?,

    @SerialName("high_24h")
    val high24h: Double?,

    @SerialName("low_24h")
    val low24h: Double?,

    @SerialName("price_change_24h")
    val priceChange24h: Double?,

    @SerialName("price_change_percentage_24h")
    val priceChangePercentage24h: Double?,

    @SerialName("price_change_percentage_1h_in_currency")
    val priceChangePercentage1h: Double? = null,

    @SerialName("last_updated")
    val lastUpdated: String
)

/**
 * Extension function to convert DTO to domain model.
 *
 * @return CryptoMarket domain model
 */
fun CryptoMarketDto.toDomain(): CryptoMarket {
    return CryptoMarket(
        coinId = id,
        symbol = symbol,
        name = name,
        imageUrl = image,
        currentPrice = currentPrice,
        marketCap = marketCap,
        marketCapRank = marketCapRank ?: 0,
        totalVolume = totalVolume,
        high24h = high24h,
        low24h = low24h,
        priceChange24h = priceChange24h,
        priceChangePercentage24h = priceChangePercentage24h,
        priceChangePercentage1h = priceChangePercentage1h,
        lastUpdated = lastUpdated
    )
}
