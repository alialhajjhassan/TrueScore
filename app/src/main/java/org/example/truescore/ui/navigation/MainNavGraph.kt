package org.example.truescore.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import org.example.truescore.ui.components.TopBar
import org.example.truescore.ui.favourites.FavouritesScreen
import org.example.truescore.ui.home.HomeScreen
import org.example.truescore.ui.profile.ProfileScreen
 import org.example.truescore.ui.profile.SettingsScreen

@Composable
fun MainNavGraph(onSettingsClick: () -> Unit) {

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
                    ProfileScreen(
                        onSettingsClick = onSettingsClick
//                            {
//                            bottomNavController.navigate("profile/settings")
//                        }
                    )
                }

//                composable("profile/settings") {
//                    SettingsScreen(onBack = { bottomNavController.popBackStack() })
//                }
            }
        }
    }
}