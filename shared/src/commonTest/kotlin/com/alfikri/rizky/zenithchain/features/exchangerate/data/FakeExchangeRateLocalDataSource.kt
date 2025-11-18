package com.alfikri.rizky.zenithchain.features.exchangerate.data

import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

/**
 * Fake implementation of ExchangeRateLocalDataSource for testing
 */
class FakeExchangeRateLocalDataSource {
    private val exchangeRatesFlow = MutableStateFlow<List<ExchangeRate>>(emptyList())
    private var cachedTime: Long? = null

    // For testing verification
    var storedRates: MutableList<ExchangeRate> = mutableListOf()
    var insertCallCount = 0
    var clearCallCount = 0

    fun getAllExchangeRates(): Flow<List<ExchangeRate>> {
        return MutableStateFlow(storedRates.toList())
    }

    fun getExchangeRateByCurrencyId(currencyId: String): Flow<ExchangeRate?> {
        return MutableStateFlow(storedRates.find { it.currencyId == currencyId })
    }

    suspend fun insertExchangeRates(rates: List<ExchangeRate>) {
        storedRates = rates.toMutableList()
        exchangeRatesFlow.value = rates
        cachedTime = Clock.System.now().toEpochMilliseconds()
        insertCallCount++
    }

    suspend fun clearAllExchangeRates() {
        storedRates.clear()
        exchangeRatesFlow.value = emptyList()
        cachedTime = null
        clearCallCount++
    }

    suspend fun getCachedTime(): Long? {
        return cachedTime
    }

    suspend fun getCount(): Long {
        return storedRates.size.toLong()
    }

    fun setCachedTime(time: Long) {
        cachedTime = time
    }

    fun clear() {
        storedRates.clear()
        exchangeRatesFlow.value = emptyList()
        cachedTime = null
        insertCallCount = 0
        clearCallCount = 0
    }
}
