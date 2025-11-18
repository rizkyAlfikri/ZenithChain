package com.alfikri.rizky.zenithchain.features.markets.data

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import com.alfikri.rizky.zenithchain.features.markets.domain.repository.MarketsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Fake implementation of MarketsRepository for testing use cases
 */
class FakeMarketsRepository : MarketsRepository {
    var shouldReturnError = false
    var responseData: Map<String, CryptoMarket> = emptyMap()
    var callCount = 0
    var lastParameters: Parameters? = null

    data class Parameters(
        val vsCurrency: String,
        val order: String,
        val perPage: Int,
        val page: Int,
        val forceRefresh: Boolean
    )

    override suspend fun getCryptoMarkets(
        vsCurrency: String,
        order: String,
        perPage: Int,
        page: Int,
        forceRefresh: Boolean
    ): Flow<Resource<Map<String, CryptoMarket>>> = flow {
        callCount++
        lastParameters = Parameters(vsCurrency, order, perPage, page, forceRefresh)

        emit(Resource.Loading)

        if (shouldReturnError) {
            emit(Resource.Error("Test error", Exception("Test error")))
        } else {
            emit(Resource.Success(responseData))
        }
    }

    fun reset() {
        shouldReturnError = false
        responseData = emptyMap()
        callCount = 0
        lastParameters = null
    }
}
