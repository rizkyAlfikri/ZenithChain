package com.alfikri.rizky.zenithchain.features.exchangerate.data.remote

import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.dto.ExchangeRatesResponseDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

/**
 * API service for cryptocurrency exchange rates from CoinGecko.
 *
 * Provides access to the CoinGecko /exchange_rates endpoint which returns
 * exchange rates for various currencies (both crypto and fiat) relative to Bitcoin (BTC = 1).
 *
 * Base URL: https://api.coingecko.com/api/v3
 *
 * @param httpClient Ktor HTTP client for network requests
 * @param apiKey Optional API key for CoinGecko Pro/Premium (not required for public API)
 */
class ExchangeRateApiService(
    private val httpClient: HttpClient,
    private val apiKey: String? = null
) {
    companion object {
        private const val BASE_URL = "https://api.coingecko.com/api/v3"
        private const val EXCHANGE_RATES_ENDPOINT = "$BASE_URL/exchange_rates"
    }

    /**
     * Fetches exchange rates from CoinGecko.
     *
     * Endpoint: GET /exchange_rates
     *
     * Returns exchange rates for various currencies relative to Bitcoin (BTC = 1).
     * The response includes both cryptocurrency and fiat currency rates.
     * Filtering for crypto-only happens at the repository/DTO conversion layer.
     *
     * @return ExchangeRatesResponseDto containing all exchange rates
     */
    suspend fun getExchangeRates(): ExchangeRatesResponseDto {
        return httpClient.get {
            url(EXCHANGE_RATES_ENDPOINT)

            // Add API key if provided (for CoinGecko Pro/Premium)
            apiKey?.let {
                header("x-cg-pro-api-key", it)
            }

            header("Accept", "application/json")
        }.body()
    }
}
