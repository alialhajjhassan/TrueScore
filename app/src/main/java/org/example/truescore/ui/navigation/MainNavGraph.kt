package org.example.truescore.ui.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import org.example.truescore.ui.components.TopBarMain
import org.example.truescore.ui.favourites.FavouritesScreen
import org.example.truescore.ui.home.HomeScreen
import org.example.truescore.ui.profile.PredictionScreenContent
import org.example.truescore.ui.profile.ProfileScreen
import androidx.compose.runtime.getValue
import org.example.truescore.ui.components.TopBarPrediction


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainNavGraph(
    navController: NavHostController,
    bottomNavController: NavHostController
) {
    val bottomBarScreens = listOf(Screen.Home.route, Screen.Favourites.route, Screen.Profile.route)

    Scaffold(
        bottomBar = {
            val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            if (currentRoute in bottomBarScreens) {
                BottomBar(navController = bottomNavController)
            }
        },
        topBar = {
            val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
            when (navBackStackEntry?.destination?.route) {
                "home", "favourites", "profile" -> TopBarMain()
                "prediction" -> TopBarPrediction(
                    title = "Settings",
                    onBackClick = { bottomNavController.popBackStack() }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = bottomNavController,
            startDestination = "home",
            Modifier.padding(paddingValues)
        ) {
            composable("home") { HomeScreen() }
            composable("favourites") { FavouritesScreen() }
            composable("profile") {
                ProfileScreen(
                    onNavigateToPrediction = {
                        bottomNavController.navigate("prediction")
                    },
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    }
                )
            }
            composable("prediction") {
                PredictionScreenContent(navController = bottomNavController)
            }
        }
    }
}
