package com.example.truescore.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.truescore.R

sealed class Screen {
    abstract val route: String
    abstract val label: String
    abstract val icon: ImageVector

    data object Home : Screen() {
        override val route = "home"
        override val label = "Home"
        override val icon = Icons.Default.Home
    }

    data object Favourites : Screen() {
        override val route = "favourites"
        override val label = "Favourites"
        override val icon = Icons.Default.Favorite
    }

    data object Profile : Screen() {
        override val route = "profile"
        override val label = "Profile"
        override val icon = Icons.Default.Person
    }

    data object MyPredictions : Screen() {
        override val route = "profile/my_predictions"
        override val label = "My Predictions"
        override val icon = Icons.Default.Star
    }

    data object Login : Screen() {
        override val route = "login"
        override val label = "Login"
        override val icon = Icons.Default.Policy // Aggiungi l'icona appropriata qui
    }
}
