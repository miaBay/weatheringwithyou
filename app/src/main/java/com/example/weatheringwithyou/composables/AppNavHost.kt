package com.example.weatheringwithyou.composables

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weatheringwithyou.screens.AuthenticationScreen
import com.example.weatheringwithyou.screens.WeatherTabScreen
import com.example.weatheringwithyou.utils.Screen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    val startingScreen = if (auth.currentUser == null) {
        Screen.Location.route
    } else {
        Screen.Authentication.route
    }

    NavHost(
        navController = navController,
        startDestination = startingScreen
    ) {
        composable(Screen.Authentication.route) {
            AuthenticationScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Location.route) {
                        popUpTo(Screen.Authentication.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Location.route) {
            LocationPermissionHandler(
                gotoWeatherTabScreen = { lat, long ->
                    navController.navigate("weatherTab/$lat/$long") {
                        popUpTo(Screen.Location.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.WeatherTab.route,
            arguments = listOf(
                navArgument("lat") { type = NavType.StringType },
                navArgument("lon") { type = NavType.StringType }
            )
        ) { loc ->
            val lat = loc.arguments?.getString("lat")
            val lon = loc.arguments?.getString("lon")
            WeatherTabScreen(lat!!.toDouble(), lon!!.toDouble())
        }
    }
}