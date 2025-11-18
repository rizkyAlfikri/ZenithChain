package com.alfikri.rizky.zenithchain.features.exchangerate.data

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Fake implementation of ExchangeRateRepository for testing use cases
 */
class FakeExchangeRateRepository : ExchangeRateRepository {
    var shouldReturnError = false
    var responseData: List<ExchangeRate> = emptyList()
    var callCount = 0
    var lastForceRefresh: Boolean? = null

    override suspend fun getExchangeRates(forceRefresh: Boolean): Flow<Resource<List<ExchangeRate>>> = flow {
        callCount++
        lastForceRefresh = forceRefresh

        emit(Resource.Loading)

        if (shouldReturnError) {
            emit(Resource.Error("Test error", Exception("Test error")))
        } else {
            emit(Resource.Success(responseData))
        }
    }

    fun reset() {
        shouldReturnError = false
        responseData = emptyList()
        callCount = 0
        lastForceRefresh = null
    }
}
