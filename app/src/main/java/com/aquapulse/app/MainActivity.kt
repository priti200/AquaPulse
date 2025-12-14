package com.aquapulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.rememberNavController
import com.aquapulse.app.ui.navigation.NavGraph
import com.aquapulse.app.ui.navigation.Screen
import com.aquapulse.app.ui.theme.AquaPulseTheme
import com.aquapulse.app.ui.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display for transparency effects
        enableEdgeToEdge()

        setContent {
            AquaPulseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent // Make surface transparent
                ) {
                    val navController = rememberNavController()
                    val isUserLoggedIn = authViewModel.isUserLoggedIn

                    NavGraph(
                        navController = navController,
                        startDestination = if (isUserLoggedIn) Screen.Home.route else Screen.Login.route,
                        isUserLoggedIn = isUserLoggedIn
                    )
                }
            }
        }
    }
}

