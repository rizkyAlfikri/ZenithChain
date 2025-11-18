package com.alfikri.rizky.zenithchain.core.di

import com.alfikri.rizky.zenithchain.core.database.DatabaseDriverFactory
import com.alfikri.rizky.zenithchain.core.util.LocalConfig
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { DatabaseDriverFactory() }
    single { LocalConfig() }
}