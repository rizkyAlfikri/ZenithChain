package com.alfikri.rizky.zenithchain.core.di

import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    // Android platform-specific dependencies are provided via androidModule
    // in ZenithChainApplication.kt
}