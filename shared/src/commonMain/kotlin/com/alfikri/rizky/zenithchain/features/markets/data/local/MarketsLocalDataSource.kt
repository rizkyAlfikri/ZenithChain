package com.alfikri.rizky.zenithchain.features.markets.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.alfikri.rizky.zenithchain.database.ZenithChainDatabase
import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

/**
 * Local data source for cryptocurrency market data using SQLDelight.
 *
 * Provides caching capabilities for market data with automatic timestamp tracking.
 * Interacts with the CryptoMarkets table in the local database.
 *
 * @param database SQLDelight database instance
 */
class MarketsLocalDataSource(
    private val database: ZenithChainDatabase
) {
    /**
     * Retrieves all cached market data as a Flow.
     *
     * @return Flow emitting list of CryptoMarket sorted by market cap rank
     */
    fun getAllMarkets(): Flow<List<CryptoMarket>> {
        return database.cryptoMarketsQueries
            .selectAll()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { cryptoMarkets ->
                cryptoMarkets.map { market ->
                    CryptoMarket(
                        coinId = market.coin_id,
                        symbol = market.symbol,
                        name = market.name,
                        imageUrl = market.image_url,
                        currentPrice = market.current_price,
                        marketCap = market.market_cap,
                        marketCapRank = market.market_cap_rank.toInt(),
                        totalVolume = market.total_volume,
                        high24h = market.high_24h,
                        low24h = market.low_24h,
                        priceChange24h = market.price_change_24h,
                        priceChangePercentage24h = market.price_change_percentage_24h,
                        priceChangePercentage1h = market.price_change_percentage_1h,
                        lastUpdated = market.last_updated
                    )
                }
            }
    }

    /**
     * Inserts or replaces market data in the database.
     * Automatically sets the cached_at timestamp.
     *
     * @param markets List of CryptoMarket to cache
     */
    suspend fun insertMarkets(markets: List<CryptoMarket>) {
        val currentTime = Clock.System.now().toEpochMilliseconds()
        database.transaction {
            markets.forEach { market ->
                database.cryptoMarketsQueries.insertOrReplace(
                    coin_id = market.coinId,
                    symbol = market.symbol,
                    name = market.name,
                    image_url = market.imageUrl,
                    current_price = market.currentPrice ?: 0.0,
                    market_cap = market.marketCap ?: 0.0,
                    market_cap_rank = market.marketCapRank.toLong(),
                    total_volume = market.totalVolume ?: 0.0,
                    high_24h = market.high24h ?: 0.0,
                    low_24h = market.low24h ?: 0.0,
                    price_change_24h = market.priceChange24h ?: 0.0,
                    price_change_percentage_24h = market.priceChangePercentage24h ?: 0.0,
                    price_change_percentage_1h = market.priceChangePercentage1h,
                    last_updated = market.lastUpdated ?: "",
                    cached_at = currentTime
                )
            }
        }
    }

    /**
     * Retrieves the timestamp of the oldest cached market data.
     *
     * @return Timestamp in milliseconds, or null if no data is cached
     */
    suspend fun getCachedTime(): Long? {
        return database.cryptoMarketsQueries.getCachedTime().executeAsOneOrNull()?.MIN
    }

    /**
     * Retrieves the count of cached market entries.
     *
     * @return Number of market entries in cache
     */
    suspend fun getCount(): Long {
        return database.cryptoMarketsQueries.getCount().executeAsOne()
    }

    /**
     * Clears all cached market data from the database.
     */
    suspend fun clearAllMarkets() {
        database.cryptoMarketsQueries.deleteAll()
    }
}
