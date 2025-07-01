package org.example.truescore.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.ui.graphics.vector.ImageVector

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

    data object Streak : Screen() {
        override val route = "streak"
        override val label = "Streak"
        override val icon = Icons.Default.Whatshot
    }

    data object Profile : Screen() {
        override val route = "profile"
        override val label = "Profile"
        override val icon = Icons.Default.Person
    }

}
