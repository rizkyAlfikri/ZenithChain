package com.alfikri.rizky.zenithchain.android.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.alfikri.rizky.zenithchain.android.ui.screens.HomeScreen
import com.alfikri.rizky.zenithchain.android.ui.screens.SettingsScreen
import com.alfikri.rizky.zenithchain.android.ui.screens.SplashScreen
import com.alfikri.rizky.zenithchain.android.ui.screens.ThemeMode

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Settings : Screen("settings")
}

@Composable
fun ZenithChainNavGraph(
    navController: NavHostController,
    currentThemeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                currentThemeMode = currentThemeMode,
                onThemeChange = onThemeChange
            )
        }
    }
}
