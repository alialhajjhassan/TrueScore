package com.example.truescore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.truescore.ui.navigation.MainNavGraph
import com.example.truescore.ui.theme.TrueScoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrueScoreTheme(dynamicColor = false) {
                MainNavGraph()
            }
        }
    }
}


