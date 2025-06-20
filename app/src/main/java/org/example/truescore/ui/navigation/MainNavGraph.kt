package org.example.truescore.ui.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.ui.leaderboard.LeaderboardDialog
import org.example.truescore.ui.components.TopBar
import org.example.truescore.ui.components.TopBarPrediction
import org.example.truescore.ui.favourites.FavouritesScreen
import org.example.truescore.ui.home.HomeScreen
import org.example.truescore.ui.profile.PredictionScreenContent
import org.example.truescore.ui.profile.ProfileScreen
import org.example.truescore.utils.getGoogleSignInClient
import java.time.LocalDate


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainNavGraph(
    navController: NavHostController,
    bottomNavController: NavHostController,
    onLogout: () -> Unit
) {
    val contexts = LocalContext.current
    val bottomBarScreens = listOf(Screen.Home.route, Screen.Favourites.route, Screen.Profile.route)
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showLeaderboard by remember { mutableStateOf(false) }

    if (showLeaderboard) {
        LeaderboardDialog(
            onDismiss = { showLeaderboard = false }
        )
    }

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
                "home", "favourites", "profile" -> TopBar(
                    onDateSelected = {newDate -> selectedDate = newDate},
                    onLeaderboardClick = { showLeaderboard = true },
                    onLogoutClick = onLogout
                )
                "prediction" -> TopBarPrediction(
                    onDateSelected = {newDate -> selectedDate = newDate},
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
            composable("home") { HomeScreen(selectedDate) }
            composable("favourites") { FavouritesScreen(selectedDate) }
            composable("profile") {
                ProfileScreen(
                    onNavigateToPrediction = {
                        bottomNavController.navigate("prediction")
                    },
                    onLogout = {
                        FirebaseAuth.getInstance().signOut()
                        getGoogleSignInClient(contexts).signOut()
                        navController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    }
                )
            }
            composable("prediction") {
                PredictionScreenContent(
                    navController = bottomNavController,selectedDate.toString(),
                            modifier = Modifier.padding(paddingValues))
            }
        }
    }
}
