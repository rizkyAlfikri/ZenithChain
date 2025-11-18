package com.alfikri.rizky.zenithchain.features.markets.domain.repository

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for cryptocurrency market data operations.
 *
 * Provides access to cryptocurrency market information including:
 * - Current prices and market capitalization
 * - Trading volume and price changes
 * - Market rankings
 *
 * Data is sourced from CoinGecko API and cached locally for offline support.
 * Cache expires after 24 hours.
 */
interface MarketsRepository {
    /**
     * Retrieves cryptocurrency market data.
     *
     * @param vsCurrency The target currency for market values (default: "usd")
     * @param order Sorting order (default: "market_cap_desc")
     * @param perPage Number of results per page (default: 100)
     * @param page Page number for pagination (default: 1)
     * @param forceRefresh If true, bypasses cache and fetches fresh data from API
     *
     * @return Flow emitting Resource with list of CryptoMarket data
     */
    suspend fun getCryptoMarkets(
        vsCurrency: String = "usd",
        order: String = "market_cap_desc",
        perPage: Int = 100,
        page: Int = 1,
        forceRefresh: Boolean = false
    ): Flow<Resource<Map<String, CryptoMarket>>>
}
