package com.alfikri.rizky.zenithchain.core.di

import com.alfikri.rizky.zenithchain.features.exchangerate.di.exchangeRateModule
import com.alfikri.rizky.zenithchain.features.home.di.homeModule
import com.alfikri.rizky.zenithchain.features.home.presentation.MainViewModel
import com.alfikri.rizky.zenithchain.features.markets.di.marketsModule
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration

expect fun platformModule(): Module

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    startKoin {
        appDeclaration()
        modules(
            platformModule(),
            coreModule,
            exchangeRateModule,
            marketsModule,
            homeModule
        )
    }
}

class MainViewModelInjector : KoinComponent {

    val mainViewModel: MainViewModel by inject()
}