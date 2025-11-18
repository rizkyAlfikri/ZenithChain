package com.alfikri.rizky.zenithchain.features.home.di

import com.alfikri.rizky.zenithchain.features.home.presentation.MainViewModel
import org.koin.dsl.module

/**
 * Koin dependency injection module for the Home feature.
 *
 * Provides:
 * - MainViewModel (factory) - Main screen ViewModel combining markets and exchange rates
 */
val homeModule = module {
    // ViewModel - Using factory scope for fresh instance per injection
    factory { MainViewModel(get(), get()) }
}