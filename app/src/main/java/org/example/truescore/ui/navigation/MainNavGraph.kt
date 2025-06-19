package org.example.truescore.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import org.example.truescore.ui.components.TopBar
import org.example.truescore.ui.favourites.FavouritesScreen
import org.example.truescore.ui.home.HomeScreen
import org.example.truescore.ui.profile.ProfileScreen
import java.time.LocalDate
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun MainNavGraph(onLogout: () -> Unit) {

    val bottomNavController = rememberNavController()
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    Scaffold(
        topBar = { TopBar(
            onDateSelected = { newDate ->
                selectedDate = newDate
            },
            onLogoutClick = onLogout
        ) },
        bottomBar = { BottomBar(navController = bottomNavController) }
    ) { padding ->
        NavHost(
            navController = bottomNavController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { HomeScreen(selectedDate = selectedDate) }
            composable("favourites") { FavouritesScreen(selectedDate = selectedDate) }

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
