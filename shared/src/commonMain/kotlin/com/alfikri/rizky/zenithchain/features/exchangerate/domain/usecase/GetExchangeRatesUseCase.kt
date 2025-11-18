package com.alfikri.rizky.zenithchain.features.exchangerate.domain.usecase

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.model.ExchangeRate
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.flow.Flow

class GetExchangeRatesUseCase(
    private val repository: ExchangeRateRepository
) {
    suspend operator fun invoke(
        forceRefresh: Boolean = false
    ): Flow<Resource<List<ExchangeRate>>> {
        return repository.getExchangeRates(forceRefresh)
    }
}
