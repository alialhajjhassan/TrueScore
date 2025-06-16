package org.example.truescore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.example.truescore.ui.profile.SettingsScreen

@Composable
fun SettingNavGraph(onBack: () -> Unit) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "settings"
    ) {
        composable("settings") {
            SettingsScreen(
                onBack = onBack,
                onNavigateToSubPage = {
                    navController.navigate("sub_page")
                }
            )
        }
        composable("sub_page") {
            // es. MyPredictionsScreen() o altro
        }
    }
}
