package com.example.truescore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import com.example.progetto_definito_24_25.utils.getGoogleSignInClient
import com.example.truescore.ui.login.LoginScreen
import com.example.truescore.ui.navigation.MainNavGraph
import com.example.truescore.ui.theme.TrueScoreTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent {
            TrueScoreTheme(dynamicColor = false) {
                           LoginCheck()
            }
        }
    }
}

@Composable
fun LoginCheck() {
//    val signInClient = getGoogleSignInClient(context = LocalContext.current)
//    signInClient.revokeAccess().addOnCompleteListener {
//        FirebaseAuth.getInstance().signOut()
//    }
    val auth = FirebaseAuth.getInstance()
    val bottomNavController = rememberNavController()
    if (auth.currentUser != null) {
        MainNavGraph()
    } else {
        LoginScreen(bottomNavController)
    }
}




