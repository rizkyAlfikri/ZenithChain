package com.alfikri.rizky.zenithchain.features.exchangerate.data

import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.dto.ExchangeRatesResponseDto

/**
 * Fake implementation of ExchangeRateApiService for testing
 */
class FakeExchangeRateApiService {
    var shouldThrowError = false
    var responseData: ExchangeRatesResponseDto? = null
    var callCount = 0

    suspend fun getExchangeRates(): ExchangeRatesResponseDto {
        callCount++
        if (shouldThrowError) {
            throw Exception("Network error")
        }
        return responseData ?: throw Exception("No response data set")
    }

    fun reset() {
        shouldThrowError = false
        responseData = null
        callCount = 0
    }
}
