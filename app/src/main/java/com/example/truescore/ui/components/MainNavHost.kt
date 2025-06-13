package com.example.truescore.ui.components

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.truescore.ui.favourites.FavouritesScreen
import com.example.truescore.ui.home.HomeScreen
import com.example.truescore.ui.profile.ProfileScreen


fun NavGraphBuilder.mainGraph() {
    composable("home") { HomeScreen() }
            composable("favourites") { FavouritesScreen() }

            navigation(startDestination = "profile", route = "profile_root") {
                composable("profile") {
                    ProfileScreen(/*onNavigateToPredictions = {
                        bottomNavController.navigate("profile/my_predictions")
                    }*/)
                }
                /*composable("profile/my_predictions") {
                    MyPredictionsScreen(onBack = { bottomNavController.popBackStack() })
                }*/
            }
}
