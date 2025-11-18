package com.alfikri.rizky.zenithchain.core.di

import com.alfikri.rizky.zenithchain.core.database.DatabaseDriverFactory
import com.alfikri.rizky.zenithchain.core.network.HttpClientFactory
import com.alfikri.rizky.zenithchain.core.util.LocalConfig
import com.alfikri.rizky.zenithchain.database.ZenithChainDatabase
import org.koin.dsl.module

val coreModule = module {
    single { HttpClientFactory.create() }

    single {
        val driver = get<DatabaseDriverFactory>().createDriver()
        ZenithChainDatabase(driver)
    }
}
