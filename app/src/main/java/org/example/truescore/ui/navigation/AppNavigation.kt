package org.example.truescore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.example.truescore.ui.login.LoginScreen

@Composable
fun AppNavigation(isUserLoggedIn: Boolean) {
    val navController = rememberNavController()
    val bottomNavController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = if (isUserLoggedIn) "main" else "login"
    ) {
        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("main") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("main") {
            MainNavGraph(navController = navController,bottomNavController)
        }
    }
}
