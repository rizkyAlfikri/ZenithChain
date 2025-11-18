package com.alfikri.rizky.zenithchain.features.exchangerate.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.alfikri.rizky.zenithchain.database.ZenithChainDatabase
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

/**
 * Local data source for cryptocurrency exchange rates using SQLDelight.
 *
 * Provides caching capabilities for exchange rate data with automatic timestamp tracking.
 * Interacts with the ExchangeRates table in the local database.
 *
 * Only stores cryptocurrency exchange rates (type == "crypto"), fiat currencies are filtered out.
 *
 * @param database SQLDelight database instance
 */
class ExchangeRateLocalDataSource(
    private val database: ZenithChainDatabase
) {
    /**
     * Retrieves all cached exchange rates (crypto only).
     *
     * @return Flow emitting list of ExchangeRate
     */
    fun getAllExchangeRates(): Flow<List<ExchangeRate>> {
        return database.exchangeRatesQueries
            .selectCryptoOnly()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rates ->
                rates.map { rate ->
                    ExchangeRate(
                        currencyId = rate.currency_id,
                        name = rate.name,
                        unit = rate.unit,
                        value = rate.value_,
                        type = rate.type
                    )
                }
            }
    }

    /**
     * Retrieves exchange rate for a specific currency.
     *
     * @param currencyId The currency identifier (e.g., "btc", "eth")
     * @return Flow emitting ExchangeRate or null if not found
     */
    fun getExchangeRateByCurrencyId(currencyId: String): Flow<ExchangeRate?> {
        return database.exchangeRatesQueries
            .selectByCurrencyId(currencyId)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rates ->
                rates.firstOrNull()?.let { rate ->
                    ExchangeRate(
                        currencyId = rate.currency_id,
                        name = rate.name,
                        unit = rate.unit,
                        value = rate.value_,
                        type = rate.type
                    )
                }
            }
    }

    /**
     * Inserts or replaces exchange rates in the database.
     * Automatically sets the cached_at timestamp.
     *
     * Only crypto rates should be passed to this method (filtering happens at repository layer).
     *
     * @param rates List of ExchangeRate to cache (crypto only)
     */
    suspend fun insertExchangeRates(rates: List<ExchangeRate>) {
        val currentTime = Clock.System.now().toEpochMilliseconds()
        database.transaction {
            rates.forEach { rate ->
                database.exchangeRatesQueries.insertOrReplace(
                    currency_id = rate.currencyId,
                    name = rate.name,
                    unit = rate.unit,
                    value_ = rate.value,
                    type = rate.type,
                    cached_at = currentTime
                )
            }
        }
    }

    /**
     * Retrieves the timestamp of the oldest cached exchange rate.
     *
     * @return Timestamp in milliseconds, or null if no data is cached
     */
    suspend fun getCachedTime(): Long? {
        return database.exchangeRatesQueries.getCachedTime().executeAsOneOrNull()?.MIN
    }

    /**
     * Retrieves the count of cached exchange rate entries.
     *
     * @return Number of exchange rate entries in cache
     */
    suspend fun getCount(): Long {
        return database.exchangeRatesQueries.getCount().executeAsOne()
    }

    /**
     * Clears all cached exchange rates from the database.
     */
    suspend fun clearAllExchangeRates() {
        database.exchangeRatesQueries.deleteAll()
    }
}
