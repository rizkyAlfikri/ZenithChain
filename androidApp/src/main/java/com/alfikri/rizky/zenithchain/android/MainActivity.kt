package com.alfikri.rizky.zenithchain.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.core.os.LocaleListCompat
import com.alfikri.rizky.zenithchain.core.util.LocalConfig
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val localConfig: LocalConfig by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved locale before setting content
        applySavedLocale()

        enableEdgeToEdge()
        setContent {
            ZenithChainApp()
        }
    }

    private fun applySavedLocale() {
        val savedLocale = localConfig.getLocale()
        if (savedLocale != null) {
            // Apply saved locale
            val localeList = LocaleListCompat.forLanguageTags(savedLocale)
            AppCompatDelegate.setApplicationLocales(localeList)
        } else {
            // Default to English on first launch (independent of system language)
            val defaultLocale = "en"
            localConfig.saveLocale(defaultLocale)
            val localeList = LocaleListCompat.forLanguageTags(defaultLocale)
            AppCompatDelegate.setApplicationLocales(localeList)
        }
    }
}
