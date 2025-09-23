package com.example.weatheringwithyou.composables

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.weatheringwithyou.screens.NoInternetWeatherScreen
import com.example.weatheringwithyou.utils.NetworkConnectivityObserver
import com.example.weatheringwithyou.viewmodels.LocationPermissionViewModel

@Composable
fun NetworkConnectivityHandler(
    context: Context,
    locationPermissionViewModel: LocationPermissionViewModel,
    resolutionLauncher: ActivityResultLauncher<IntentSenderRequest>,
    permissionLauncher: ActivityResultLauncher<Array<String>>
) {
    val connectivityObserver = remember { NetworkConnectivityObserver(context) }
    val networkStatus by connectivityObserver.observe().collectAsStateWithLifecycle(
        initialValue = NetworkConnectivityObserver.NetworkStatus.Nothing
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF87CEEB), Color(0xFF4682B4))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        when (networkStatus) {
            is NetworkConnectivityObserver.NetworkStatus.Available -> {
                //AppNavHost()
                AppNavHost2(
                    locationPermissionViewModel,
                    resolutionLauncher,
                    permissionLauncher
                )
            }
            is NetworkConnectivityObserver.NetworkStatus.Unavailable -> {
                NoInternetWeatherScreen()
            }

            NetworkConnectivityObserver.NetworkStatus.Nothing -> {
                //empty background
            }
        }
    }
}