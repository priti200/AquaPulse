package com.aquapulse.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.aquapulse.app.ui.screens.HomeScreen
import com.aquapulse.app.ui.screens.LoginScreen
import com.aquapulse.app.ui.screens.MapScreen
import com.aquapulse.app.ui.screens.ProfileScreen
import com.aquapulse.app.ui.screens.ReportScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Map : Screen("map")
    object Report : Screen("report")
    object Profile : Screen("profile")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route,
    isUserLoggedIn: Boolean = false
) {
    NavHost(
        navController = navController,
        startDestination = if (isUserLoggedIn) Screen.Home.route else startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Map.route) {
            MapScreen(navController = navController)
        }
        composable(Screen.Report.route) {
            ReportScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}

