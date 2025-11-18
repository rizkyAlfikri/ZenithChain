package com.alfikri.rizky.zenithchain.features.markets.data.repository

import com.alfikri.rizky.zenithchain.core.util.LocalConfig
import com.alfikri.rizky.zenithchain.core.util.NetworkError
import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.core.util.RetryPolicy
import com.alfikri.rizky.zenithchain.core.util.retryWithExponentialBackoff
import com.alfikri.rizky.zenithchain.features.markets.data.local.MarketsLocalDataSource
import com.alfikri.rizky.zenithchain.features.markets.data.remote.MarketsApiService
import com.alfikri.rizky.zenithchain.features.markets.data.remote.dto.toDomain
import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import com.alfikri.rizky.zenithchain.features.markets.domain.repository.MarketsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock

/**
 * Implementation of MarketsRepository for cryptocurrency market data.
 *
 * Implements offline-first architecture with 24-hour caching:
 * 1. Check cache validity (24 hours)
 * 2. Return cached data if valid
 * 3. Fetch from API if cache is stale or force refresh is requested
 * 4. Update local cache with fresh data
 * 5. On API error, fallback to cached data if available
 *
 * @param apiService CoinGecko API service
 * @param localDataSource Local database data source
 * @param localConfig Shared preferences wrapper for configuration
 */
class MarketsRepositoryImpl(
    private val apiService: MarketsApiService,
    private val localDataSource: MarketsLocalDataSource,
    private val localConfig: LocalConfig
) : MarketsRepository {

    override suspend fun getCryptoMarkets(
        vsCurrency: String,
        order: String,
        perPage: Int,
        page: Int,
        forceRefresh: Boolean
    ): Flow<Resource<Map<String, CryptoMarket>>> = flow {
        emit(Resource.Loading)

        try {
            // Check if cache is valid
            val cachedTime = localConfig.getTimestamp(KEY_LAST_FETCH)
            val currentTime = Clock.System.now().toEpochMilliseconds()
            val cacheAge = currentTime - cachedTime
            val isCacheValid = cachedTime > 0 && cacheAge < CACHE_DURATION && !forceRefresh

            if (isCacheValid) {
                // Emit cached data
                localDataSource.getAllMarkets().collect { markets ->
                    if (markets.isNotEmpty()) {
                        emit(Resource.Success(markets.associateBy { it.symbol }))
                    }
                }
            } else {
                // Fetch from API with retry mechanism
                val marketsDto = retryWithExponentialBackoff(RetryPolicy.Default) {
                    apiService.getCryptoMarkets(
                        vsCurrency = vsCurrency,
                        order = order,
                        perPage = perPage,
                        page = page,
                        priceChangePercentage = "1h" // Include 1-hour price change
                    )
                }

                val markets = marketsDto.map { it.toDomain() }

                // Save to local storage
                localDataSource.clearAllMarkets() // Clear old data before inserting new
                localDataSource.insertMarkets(markets)
                localConfig.saveTimestamp(KEY_LAST_FETCH, currentTime)

                // Emit fresh data
                emit(Resource.Success(markets.associateBy { it.symbol }))
            }
        } catch (e: Exception) {
            // Map to user-friendly error
            val networkError = NetworkError.fromException(e)

            // On error, try to emit cached data
            localDataSource.getAllMarkets().collect { markets ->
                if (markets.isNotEmpty()) {
                    // Return cached data with informative message
                    emit(Resource.Success(markets.associateBy { it.symbol }))
                } else {
                    // No cache available, return error
                    emit(Resource.Error(networkError.userMessage, e))
                }
            }
        }
    }

    companion object {
        private const val KEY_LAST_FETCH = "last_markets_fetch_timestamp"
        private const val CACHE_DURATION = 24 * 60 * 60 * 1000L // 24 hours in milliseconds
    }
}
