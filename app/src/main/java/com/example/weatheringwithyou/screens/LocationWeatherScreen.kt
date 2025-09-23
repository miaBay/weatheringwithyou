package com.example.weatheringwithyou.screens

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
import android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS
import androidx.activity.compose.LocalActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.weatheringwithyou.data.LocationUiState
import com.example.weatheringwithyou.viewmodels.LocationPermissionViewModel

@Composable
fun LocationWeatherScreen(
    locationPermissionViewModel: LocationPermissionViewModel,
    resolutionLauncher: ActivityResultLauncher<IntentSenderRequest>,
    permissionLauncher: ActivityResultLauncher<Array<String>>
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val state by locationPermissionViewModel.uiState.collectAsState()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && (state == LocationUiState.GpsDisabled || state == LocationUiState.PermissionDenied)) {
                locationPermissionViewModel.resetState()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    when (state) {
        LocationUiState.Loading -> {
            WeatherLoadingScreen()
            locationPermissionViewModel.checkGpsSettings()
        }
        is LocationUiState.GpsResolutionRequired -> {
            val exception = (state as LocationUiState.GpsResolutionRequired).exception
            LaunchedEffect(exception) {
                try {
                    val request = IntentSenderRequest.Builder(exception.resolution).build()
                    resolutionLauncher.launch(request)
                } catch (_: Exception) { }
            }
//            WeatherLoadingScreen()
        }
        LocationUiState.GpsDisabled -> {
            DisabledLocationSettingsScreen {
                context.startActivity(Intent(ACTION_LOCATION_SOURCE_SETTINGS))
            }
        }
        LocationUiState.GpsEnabled -> {
            val context = LocalContext.current
            val hasPermission = ContextCompat.checkSelfPermission(
                context, ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                locationPermissionViewModel.setPermissionGranted()
            } else {
//                WeatherLoadingScreen()
                SideEffect {
                    permissionLauncher.launch(
                        arrayOf(
                            ACCESS_FINE_LOCATION,
                            ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        }
        is LocationUiState.LocationAvailable -> {
            val loc = state as LocationUiState.LocationAvailable
            WeatherTabScreen(loc.lat, loc.lon)
        }
        LocationUiState.PermissionGranted -> {
//            WeatherLoadingScreen()
            locationPermissionViewModel.fetchLastLocation()
        }
        LocationUiState.PermissionDenied -> {
            DeniedLocationPermissionScreen {
                val intent = Intent(
                    ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)

                /*permissionLauncher.launch(
                    arrayOf(
                        ACCESS_FINE_LOCATION,
                        ACCESS_COARSE_LOCATION
                    )
                )*/
            }
        }
    }
}