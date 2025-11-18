package com.alfikri.rizky.zenithchain.android

import android.app.Application
import com.alfikri.rizky.zenithchain.core.database.DatabaseDriverFactory
import com.alfikri.rizky.zenithchain.core.di.initKoin
import com.alfikri.rizky.zenithchain.core.util.LocalConfig
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level
import org.koin.dsl.module

class ZenithChainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase Remote Config
        val remoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600 // 1 hour
        }
        remoteConfig.setConfigSettingsAsync(configSettings)

        // Fetch and activate Firebase Remote Config
        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val apiKey = remoteConfig.getString("API_KEY")
                if (apiKey.isNotEmpty()) {
                    val localConfig = LocalConfig(this)
                    localConfig.saveApiKey(apiKey)
                }
            }
        }

        // Initialize Koin
        initKoin {
            androidLogger(Level.ERROR)
            androidContext(this@ZenithChainApplication)
            modules(androidModule)
        }
    }

    private val androidModule = module {
        single { DatabaseDriverFactory(get()) }
        single { LocalConfig(get()) }
    }
}
