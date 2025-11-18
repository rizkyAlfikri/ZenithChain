package com.alfikri.rizky.zenithchain.features.exchangerate.domain.repository

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import kotlinx.coroutines.flow.Flow

interface ExchangeRateRepository {
    suspend fun getExchangeRates(
        forceRefresh: Boolean = false
    ): Flow<Resource<List<ExchangeRate>>>
}
