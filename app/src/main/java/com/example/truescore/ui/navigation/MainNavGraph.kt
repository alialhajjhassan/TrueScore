package com.example.truescore.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.example.truescore.ui.components.TopBar
import com.example.truescore.ui.favourites.FavouritesScreen
import com.example.truescore.ui.home.HomeScreen
import com.example.truescore.ui.profile.ProfileScreen

@Composable
fun MainNavGraph() {

    val bottomNavController = rememberNavController()

    Scaffold(
        topBar = { TopBar() },
        bottomBar = { BottomBar(navController = bottomNavController) }
    ) { padding ->
        NavHost(
            navController = bottomNavController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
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
    }
}
