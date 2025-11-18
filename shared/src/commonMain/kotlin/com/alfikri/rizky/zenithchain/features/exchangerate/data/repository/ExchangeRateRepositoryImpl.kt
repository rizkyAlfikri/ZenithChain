package com.alfikri.rizky.zenithchain.features.exchangerate.data.repository

import com.alfikri.rizky.zenithchain.core.util.LocalConfig
import com.alfikri.rizky.zenithchain.core.util.NetworkError
import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.core.util.RetryPolicy
import com.alfikri.rizky.zenithchain.core.util.retryWithExponentialBackoff
import com.alfikri.rizky.zenithchain.features.exchangerate.data.local.ExchangeRateLocalDataSource
import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.ExchangeRateApiService
import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.dto.toDomain
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock

/**
 * Implementation of ExchangeRateRepository for cryptocurrency exchange rates.
 *
 * Implements offline-first architecture with 24-hour caching:
 * 1. Check cache validity (24 hours)
 * 2. Return cached data if valid
 * 3. Fetch from API if cache is stale or force refresh is requested
 * 4. Filter for crypto-only currencies (type == "crypto")
 * 5. Update local cache with fresh data
 * 6. On API error, fallback to cached data if available
 *
 * @param apiService CoinGecko API service
 * @param localDataSource Local database data source
 * @param localConfig Shared preferences wrapper for configuration
 */
class ExchangeRateRepositoryImpl(
    private val apiService: ExchangeRateApiService,
    private val localDataSource: ExchangeRateLocalDataSource,
    private val localConfig: LocalConfig
) : ExchangeRateRepository {

    override suspend fun getExchangeRates(
        forceRefresh: Boolean
    ): Flow<Resource<List<ExchangeRate>>> = flow {
        emit(Resource.Loading)

        try {
            // Check if cache is valid
            val cachedTime = localConfig.getTimestamp(KEY_LAST_FETCH)
            val currentTime = Clock.System.now().toEpochMilliseconds()
            val cacheAge = currentTime - cachedTime
            val isCacheValid = cachedTime > 0 && cacheAge < CACHE_DURATION && !forceRefresh

            if (isCacheValid) {
                // Emit cached data (crypto only)
                localDataSource.getAllExchangeRates().collect { rates ->
                    if (rates.isNotEmpty()) {
                        emit(Resource.Success(rates))
                    }
                }
            } else {
                // Fetch from API with retry mechanism
                val responseDto = retryWithExponentialBackoff(RetryPolicy.Default) {
                    apiService.getExchangeRates()
                }

                // Convert to domain and filter for crypto only
                // The toDomain() extension function automatically filters crypto-only
                val cryptoRates = responseDto.toDomain()

                // Save to local storage (crypto only)
                localDataSource.clearAllExchangeRates() // Clear old data before inserting new
                localDataSource.insertExchangeRates(cryptoRates)
                localConfig.saveTimestamp(KEY_LAST_FETCH, currentTime)

                // Emit fresh data
                emit(Resource.Success(cryptoRates))
            }
        } catch (e: Exception) {
            // Map to user-friendly error
            val networkError = NetworkError.fromException(e)

            // On error, try to emit cached data
            localDataSource.getAllExchangeRates().collect { rates ->
                if (rates.isNotEmpty()) {
                    // Return cached data with informative message
                    emit(Resource.Success(rates))
                } else {
                    // No cache available, return error
                    emit(Resource.Error(networkError.userMessage, e))
                }
            }
        }
    }

    companion object {
        private const val KEY_LAST_FETCH = "last_exchange_rates_fetch_timestamp"
        private const val CACHE_DURATION = 24 * 60 * 60 * 1000L // 24 hours in milliseconds
    }
}
