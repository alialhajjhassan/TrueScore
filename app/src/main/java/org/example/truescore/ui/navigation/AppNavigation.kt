package org.example.truescore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.ui.login.LoginScreen
import org.example.truescore.ui.profile.PredictionScreenContent
import org.example.truescore.utils.getGoogleSignInClient

/**
 * Composable that manages the app's navigation graph.
 *
 * Decides the start destination based on the user's login state.
 * If the user is logged in, starts at the main app graph; otherwise, shows the login screen.
 *
 * @param isUserLoggedIn Boolean flag indicating if the user is currently logged in.
 * @param onToggleTheme Lambda function to toggle between light and dark theme.
 * @param darkTheme Boolean flag indicating if the dark theme is currently active.
 */
@Composable
fun AppNavigation(isUserLoggedIn: Boolean, onToggleTheme: () -> Unit, darkTheme: Boolean) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = if (isUserLoggedIn) "app" else "login"
    ) {
        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("main") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        navigation(startDestination = "main", route = "app") {
            composable("main") {
                MainNavGraph(navController, onToggleTheme, darkTheme)
            }
            composable("prediction") {
                PredictionScreenContent(navController)
            }
        }
    }
}
