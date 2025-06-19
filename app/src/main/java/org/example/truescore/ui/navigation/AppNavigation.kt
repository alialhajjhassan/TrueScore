package org.example.truescore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.ui.login.LoginScreen
import org.example.truescore.utils.getGoogleSignInClient

@Composable
fun AppNavigation(isUserLoggedIn: Boolean, onLogout: () -> Unit = {}) {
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
            MainNavGraph(navController = navController,bottomNavController,
                onLogout = onLogout
            )
        }
    }
}
