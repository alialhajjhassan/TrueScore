package org.example.truescore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.example.truescore.utils.getGoogleSignInClient
import org.example.truescore.ui.login.LoginScreen
import org.example.truescore.ui.navigation.MainNavGraph
import org.example.truescore.ui.theme.TrueScoreTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        //FirebaseAuth.getInstance().signOut()
        //getGoogleSignInClient(this).signOut()
        setContent {
            val isUserLoggedIn = FirebaseAuth.getInstance().currentUser != null
            var loggedIn by remember { mutableStateOf(isUserLoggedIn) }

            TrueScoreTheme(dynamicColor = false) {
                if (loggedIn) {
                    MainNavGraph(
                        onLogout = {
                            FirebaseAuth.getInstance().signOut()
                            getGoogleSignInClient(this).signOut()
                            loggedIn = false
                        }
                    )
                } else {
                    LoginScreen(onLoginSuccess = { loggedIn = true })
                    //MainNavGraph()
                }
            }
        }
    }
}






