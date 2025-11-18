package com.alfikri.rizky.zenithchain.features.markets.data

import com.alfikri.rizky.zenithchain.features.markets.data.remote.dto.CryptoMarketDto

/**
 * Fake implementation of MarketsApiService for testing
 */
class FakeMarketsApiService {
    var shouldThrowError = false
    var responseData: List<CryptoMarketDto> = emptyList()
    var callCount = 0

    // Track last call parameters for verification
    var lastVsCurrency: String? = null
    var lastOrder: String? = null
    var lastPerPage: Int? = null
    var lastPage: Int? = null
    var lastPriceChangePercentage: String? = null

    suspend fun getCryptoMarkets(
        vsCurrency: String,
        order: String,
        perPage: Int,
        page: Int,
        priceChangePercentage: String
    ): List<CryptoMarketDto> {
        callCount++
        lastVsCurrency = vsCurrency
        lastOrder = order
        lastPerPage = perPage
        lastPage = page
        lastPriceChangePercentage = priceChangePercentage

        if (shouldThrowError) {
            throw Exception("Network error")
        }
        return responseData
    }

    fun reset() {
        shouldThrowError = false
        responseData = emptyList()
        callCount = 0
        lastVsCurrency = null
        lastOrder = null
        lastPerPage = null
        lastPage = null
        lastPriceChangePercentage = null
    }
}
