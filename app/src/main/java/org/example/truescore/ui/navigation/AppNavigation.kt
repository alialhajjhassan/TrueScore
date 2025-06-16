package org.example.truescore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val rootNavController = rememberNavController()
    NavHost(
        navController = rootNavController,
        startDestination = "main"
    ) {
        composable("main") {
            MainNavGraph(
                onSettingsClick = {
                    rootNavController.navigate("settings_nav")
                }
            )
        }
        composable("settings_nav") {
            SettingNavGraph(
                onBack = { rootNavController.popBackStack() }
            )
        }
    }
}
