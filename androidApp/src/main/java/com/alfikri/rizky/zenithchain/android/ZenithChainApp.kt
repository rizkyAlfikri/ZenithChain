package com.alfikri.rizky.zenithchain.android

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.alfikri.rizky.zenithchain.android.ui.navigation.ZenithChainNavGraph
import com.alfikri.rizky.zenithchain.android.ui.screens.ThemeMode
import com.alfikri.rizky.zenithchain.android.ui.theme.ZenithChainTheme
import com.alfikri.rizky.zenithchain.core.util.LocalConfig
import org.koin.compose.koinInject

@Composable
fun ZenithChainApp(
    localConfig: LocalConfig = koinInject()
) {
    val systemInDarkTheme = isSystemInDarkTheme()
    val navController = rememberNavController()

    // Load saved theme mode or default to system
    val savedThemeMode = remember {
        localConfig.getThemeMode()?.let { savedMode ->
            when (savedMode) {
                "light" -> ThemeMode.LIGHT
                "dark" -> ThemeMode.DARK
                "system" -> ThemeMode.SYSTEM
                else -> ThemeMode.SYSTEM
            }
        } ?: ThemeMode.SYSTEM
    }

    var currentThemeMode by remember { mutableStateOf(savedThemeMode) }

    // Determine if dark theme should be applied
    val isDarkTheme = when (currentThemeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemInDarkTheme
    }

    // Handle theme changes
    val onThemeChange: (ThemeMode) -> Unit = { newThemeMode ->
        currentThemeMode = newThemeMode
        localConfig.saveThemeMode(newThemeMode.value)
    }

    ZenithChainTheme(darkTheme = isDarkTheme) {
        ZenithChainNavGraph(
            navController = navController,
            currentThemeMode = currentThemeMode,
            onThemeChange = onThemeChange
        )
    }
}
