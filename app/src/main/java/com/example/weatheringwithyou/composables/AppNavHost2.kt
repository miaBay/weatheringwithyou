package com.example.weatheringwithyou.composables

import androidx.activity.compose.LocalActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatheringwithyou.MainActivity
import com.example.weatheringwithyou.screens.AuthenticationScreen
import com.example.weatheringwithyou.screens.LocationWeatherScreen
import com.example.weatheringwithyou.screens.WeatherLoginScreen
import com.example.weatheringwithyou.utils.Screen
import com.example.weatheringwithyou.viewmodels.LocationPermissionViewModel
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavHost2(
    locationPermissionViewModel: LocationPermissionViewModel,
    resolutionLauncher: ActivityResultLauncher<IntentSenderRequest>,
    permissionLauncher: ActivityResultLauncher<Array<String>>
) {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    val startingScreen = if (auth.currentUser != null) {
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
            /*WeatherLoginScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Location.route) {
                        popUpTo(Screen.Authentication.route) { inclusive = true }
                    }
                }
            )*/
        }

        composable(Screen.Location.route) {
            LocationWeatherScreen(
                locationPermissionViewModel,
                resolutionLauncher = resolutionLauncher,
                permissionLauncher = permissionLauncher
            )
        }
    }
}