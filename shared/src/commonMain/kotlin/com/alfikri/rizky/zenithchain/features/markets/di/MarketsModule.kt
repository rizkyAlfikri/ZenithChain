package com.alfikri.rizky.zenithchain.features.markets.di

import com.alfikri.rizky.zenithchain.features.markets.data.local.MarketsLocalDataSource
import com.alfikri.rizky.zenithchain.features.markets.data.remote.MarketsApiService
import com.alfikri.rizky.zenithchain.features.markets.data.repository.MarketsRepositoryImpl
import com.alfikri.rizky.zenithchain.features.markets.domain.repository.MarketsRepository
import com.alfikri.rizky.zenithchain.features.markets.domain.usecase.GetCryptoMarketsUseCase
import org.koin.dsl.module

/**
 * Koin dependency injection module for the Markets feature.
 *
 * Provides:
 * - MarketsApiService (singleton) - CoinGecko API client
 * - MarketsLocalDataSource (singleton) - SQLDelight database access
 * - MarketsRepository (singleton) - Repository implementation
 * - GetCryptoMarketsUseCase (factory) - Use case for fetching market data
 */
val marketsModule = module {
    // API Service - Optional API key for CoinGecko Pro
    single {
        val apiKey = get<com.alfikri.rizky.zenithchain.core.util.LocalConfig>().getApiKey()
        MarketsApiService(get(), apiKey)
    }

    // Local Data Source
    single { MarketsLocalDataSource(get()) }

    // Repository
    single<MarketsRepository> {
        MarketsRepositoryImpl(get(), get(), get())
    }

    // Use Case
    factory { GetCryptoMarketsUseCase(get()) }
}
