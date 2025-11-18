package com.alfikri.rizky.zenithchain.features.markets.data

import com.alfikri.rizky.zenithchain.features.markets.domain.model.CryptoMarket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.Clock

/**
 * Fake implementation of MarketsLocalDataSource for testing
 */
class FakeMarketsLocalDataSource {
    private val marketsFlow = MutableStateFlow<List<CryptoMarket>>(emptyList())
    private var cachedTime: Long? = null

    // For testing verification
    var storedMarkets: MutableList<CryptoMarket> = mutableListOf()
    var insertCallCount = 0
    var clearCallCount = 0

    fun getAllMarkets(): Flow<List<CryptoMarket>> {
        return MutableStateFlow(storedMarkets.toList())
    }

    suspend fun insertMarkets(markets: List<CryptoMarket>) {
        storedMarkets = markets.toMutableList()
        marketsFlow.value = markets
        cachedTime = Clock.System.now().toEpochMilliseconds()
        insertCallCount++
    }

    suspend fun clearAllMarkets() {
        storedMarkets.clear()
        marketsFlow.value = emptyList()
        cachedTime = null
        clearCallCount++
    }

    suspend fun getCachedTime(): Long? {
        return cachedTime
    }

    suspend fun getCount(): Long {
        return storedMarkets.size.toLong()
    }

    fun setCachedTime(time: Long) {
        cachedTime = time
    }

    fun clear() {
        storedMarkets.clear()
        marketsFlow.value = emptyList()
        cachedTime = null
        insertCallCount = 0
        clearCallCount = 0
    }
}
