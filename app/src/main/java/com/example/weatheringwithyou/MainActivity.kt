package com.example.weatheringwithyou

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.example.weatheringwithyou.composables.NetworkConnectivityHandler
import com.example.weatheringwithyou.ui.theme.WeatheringWithYouTheme
import com.example.weatheringwithyou.viewmodels.LocationPermissionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    val locationPermissionViewModel: LocationPermissionViewModel by viewModels()
    private lateinit var resolutionLauncher: ActivityResultLauncher<IntentSenderRequest>
    private lateinit var permissionLauncher: ActivityResultLauncher<Array<String>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        resolutionLauncher = registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            locationPermissionViewModel.checkGpsSettings()
        }

        permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            if (permissions[ACCESS_FINE_LOCATION] == true || permissions[ACCESS_COARSE_LOCATION] == true) {
                locationPermissionViewModel.setPermissionGranted()
            } else {
                locationPermissionViewModel.setPermissionDenied()
            }
        }

        enableEdgeToEdge()
        setContent {
            WeatheringWithYouTheme {
                NetworkConnectivityHandler(
                    this,
                    locationPermissionViewModel,
                    resolutionLauncher,
                    permissionLauncher
                )
            }
        }
    }
}

