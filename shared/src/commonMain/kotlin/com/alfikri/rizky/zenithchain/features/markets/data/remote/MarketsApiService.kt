package com.alfikri.rizky.zenithchain.features.markets.data.remote

import com.alfikri.rizky.zenithchain.features.markets.data.remote.dto.CryptoMarketDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * API service for cryptocurrency market data from CoinGecko.
 *
 * Provides access to the CoinGecko /coins/markets endpoint which returns
 * comprehensive market data including prices, market cap, volume, and price changes.
 *
 * Base URL: https://api.coingecko.com/api/v3
 *
 * @param httpClient Ktor HTTP client for network requests
 * @param apiKey Optional API key for CoinGecko Pro/Premium (not required for public API)
 */
class MarketsApiService(
    private val httpClient: HttpClient,
    private val apiKey: String? = null
) {
    companion object {
        private const val BASE_URL = "https://api.coingecko.com/api/v3"
        private const val MARKETS_ENDPOINT = "$BASE_URL/coins/markets"
    }

    /**
     * Fetches cryptocurrency market data from CoinGecko.
     *
     * Endpoint: GET /coins/markets
     *
     * @param vsCurrency The target currency for market values (default: "usd")
     * @param order Sorting order (default: "market_cap_desc")
     *              Options: market_cap_desc, market_cap_asc, volume_desc, volume_asc, etc.
     * @param perPage Number of results per page (default: 100, max: 250)
     * @param page Page number for pagination (default: 1)
     * @param priceChangePercentage Include price change percentage for specific time frames
     *                              (e.g., "1h,24h,7d")
     *
     * @return List of CryptoMarketDto objects
     */
    suspend fun getCryptoMarkets(
        vsCurrency: String = "usd",
        order: String = "market_cap_desc",
        perPage: Int = 100,
        page: Int = 1,
        priceChangePercentage: String = "1h"
    ): List<CryptoMarketDto> {
        return httpClient.get {
            url(MARKETS_ENDPOINT)
            parameter("vs_currency", vsCurrency)
            parameter("order", order)
            parameter("per_page", perPage)
            parameter("page", page)
            parameter("price_change_percentage", priceChangePercentage)

            // Add API key if provided (for CoinGecko Pro/Premium)
            apiKey?.let {
                header("x-cg-pro-api-key", it)
            }

            header("Accept", "application/json")
        }.body()
    }
}
