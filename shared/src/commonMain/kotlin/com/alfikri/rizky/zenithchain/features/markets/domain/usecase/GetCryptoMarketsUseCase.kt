package com.alfikri.rizky.zenithchain.features.markets.domain.usecase

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import com.alfikri.rizky.zenithchain.features.markets.domain.repository.MarketsRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for retrieving cryptocurrency market data.
 *
 * This use case encapsulates the business logic for fetching market information
 * including prices, market cap, volume, and price changes. It delegates to the
 * repository layer which handles caching and API communication.
 *
 * @param repository The markets repository for data access
 */
class GetCryptoMarketsUseCase(
    private val repository: MarketsRepository
) {
    /**
     * Retrieves cryptocurrency market data with caching support.
     *
     * @param vsCurrency The target currency for market values (default: "usd")
     * @param order Sorting order (default: "market_cap_desc")
     * @param perPage Number of results per page (default: 100)
     * @param page Page number for pagination (default: 1)
     * @param forceRefresh If true, bypasses cache and fetches fresh data
     *
     * @return Flow emitting Resource with list of CryptoMarket data
     */
    suspend operator fun invoke(
        vsCurrency: String = "usd",
        order: String = "market_cap_desc",
        perPage: Int = 100,
        page: Int = 1,
        forceRefresh: Boolean = false
    ): Flow<Resource<Map<String, CryptoMarket>>> {
        return repository.getCryptoMarkets(vsCurrency, order, perPage, page, forceRefresh)
    }
}
