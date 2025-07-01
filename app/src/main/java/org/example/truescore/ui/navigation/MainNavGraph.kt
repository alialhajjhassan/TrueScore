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
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.ui.components.TopBar
import org.example.truescore.ui.favourites.FavouritesScreen
import org.example.truescore.ui.home.HomeScreen
import org.example.truescore.ui.leaderboard.LeaderboardDialog
import org.example.truescore.ui.profile.ProfileScreen
import org.example.truescore.ui.streak.StreakScreen
import org.example.truescore.utils.getGoogleSignInClient
import java.time.LocalDate


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun MainNavGraph(
    navController: NavHostController,
    onToggleTheme: () -> Unit,
    darkTheme: Boolean
) {
    val bottomNavController = rememberNavController()
    val bottomBarScreens = listOf(Screen.Home.route, Screen.Favourites.route, Screen.Streak.route, Screen.Profile.route)
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showLeaderboard by remember { mutableStateOf(false) }
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val context = LocalContext.current

    if (showLeaderboard) {
        LeaderboardDialog(
            onDismiss = { showLeaderboard = false }
        )
    }

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarScreens) {
                BottomBar(navController = bottomNavController)
            }
        },
        topBar = {
            when (currentRoute) {
                "home","favourites" -> TopBar(
                    onDateSelected = {newDate -> selectedDate = newDate},
                    onLeaderboardClick = { showLeaderboard = true },
                    showCalendarIcon = true,
                    onLogoutClick = { navController.navigate(Routes.LOGIN) {
                        FirebaseAuth.getInstance().signOut()
                        getGoogleSignInClient(context).signOut()
                        popUpTo(Routes.APP) { inclusive = true }
                    }}
                )
                    "profile", "streak" -> TopBar(
                    onDateSelected = {newDate -> selectedDate = newDate},
                    onLeaderboardClick = { showLeaderboard = true },
                    onLogoutClick = { navController.navigate(Routes.LOGIN) {
                        FirebaseAuth.getInstance().signOut()
                        getGoogleSignInClient(context).signOut()
                        popUpTo(Routes.APP) { inclusive = true }
                    }}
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
            composable("streak") { StreakScreen(2, 5) }
            composable("profile") {
                ProfileScreen(
                    isDarkTheme = darkTheme,
                    onToggleTheme = onToggleTheme ,
                    navBottom = bottomNavController,
                    navController = navController
                )
            }

        }
    }
}
