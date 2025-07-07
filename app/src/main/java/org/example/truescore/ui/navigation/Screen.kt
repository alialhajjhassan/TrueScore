package org.example.truescore.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Represents a navigation screen in the app.
 *
 * Each screen has a [route] used for navigation, a [label] displayed in the UI,
 * and an [icon] representing the screen visually.
 */
sealed class Screen {
    //The unique route name for navigation.
    abstract val route: String

    //The label displayed in the UI for the screen.
    abstract val label: String

    //The icon representing the screen.
    abstract val icon: ImageVector

    // Home screen with corresponding route, label, and icon.
    data object Home : Screen() {
        override val route = "home"
        override val label = "Home"
        override val icon = Icons.Default.Home
    }

    //Favourites screen with corresponding route, label, and icon.
    data object Favourites : Screen() {
        override val route = "favourites"
        override val label = "Favourites"
        override val icon = Icons.Default.Favorite
    }

    //Streak screen with corresponding route, label, and icon.
    data object Streak : Screen() {
        override val route = "streak"
        override val label = "Streak"
        override val icon = Icons.Default.Whatshot
    }

    //Profile screen with corresponding route, label, and icon.
    data object Profile : Screen() {
        override val route = "profile"
        override val label = "Profile"
        override val icon = Icons.Default.Person
    }

}
