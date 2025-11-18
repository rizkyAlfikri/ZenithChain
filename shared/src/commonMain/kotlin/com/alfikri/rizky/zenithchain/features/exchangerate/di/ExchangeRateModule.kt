package com.alfikri.rizky.zenithchain.features.exchangerate.di

import com.alfikri.rizky.zenithchain.features.exchangerate.data.local.ExchangeRateLocalDataSource
import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.ExchangeRateApiService
import com.alfikri.rizky.zenithchain.features.exchangerate.data.repository.ExchangeRateRepositoryImpl
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.repository.ExchangeRateRepository
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.usecase.GetExchangeRatesUseCase
import org.koin.dsl.module

val exchangeRateModule = module {
    single {
        val apiKey = get<com.alfikri.rizky.zenithchain.core.util.LocalConfig>().getApiKey() ?: ""
        ExchangeRateApiService(get(), apiKey)
    }

    single { ExchangeRateLocalDataSource(get()) }

    single<ExchangeRateRepository> {
        ExchangeRateRepositoryImpl(get(), get(), get())
    }

    factory { GetExchangeRatesUseCase(get()) }
}
