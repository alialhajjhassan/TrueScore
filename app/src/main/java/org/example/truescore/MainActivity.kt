package org.example.truescore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import org.example.truescore.ui.navigation.AppNavigation
import org.example.truescore.ui.theme.TrueScoreTheme
import org.example.truescore.utils.getGoogleSignInClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
//        FirebaseAuth.getInstance().signOut()
//        getGoogleSignInClient(this).signOut()
        setContent {
            val isUserLoggedIn = FirebaseAuth.getInstance().currentUser != null
            var loggedIn by remember { mutableStateOf(isUserLoggedIn) }
            var isDarkTheme by remember { mutableStateOf(false) }


            TrueScoreTheme(dynamicColor = false,darkTheme = isDarkTheme) {
                AppNavigation(loggedIn, darkTheme = isDarkTheme,   onToggleTheme = {
                    isDarkTheme = !isDarkTheme
                })
            }
        }
    }
}






