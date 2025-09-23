package com.example.weatheringwithyou.composables

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.weatheringwithyou.screens.DeniedLocationPermissionScreen
import com.example.weatheringwithyou.viewmodels.LocationViewModel

@Composable
fun LocationPermissionHandler(
    viewModel: LocationViewModel = remember { LocationViewModel() },
    gotoWeatherTabScreen: (String, String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as Activity

    viewModel.location?.let { loc ->
        gotoWeatherTabScreen(loc.first, loc.second)
        return
    }

    var hasFinePermission by remember { mutableStateOf(false) }
    var hasCoarsePermission by remember { mutableStateOf(false) }

    LaunchedEffect(context) {
        hasFinePermission = ContextCompat.checkSelfPermission(
            context, ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        hasCoarsePermission = ContextCompat.checkSelfPermission(
            context, ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /*if (hasFinePermission || hasCoarsePermission) {
        gotoWeatherTabScreen()
        return
    }*/

    // Launcher to request permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fine = perms[ACCESS_FINE_LOCATION] == true
        val coarse = perms[ACCESS_COARSE_LOCATION] == true

        if (fine || coarse) {
            viewModel.updateLocation(context)
        }
    }

    DeniedLocationPermissionScreen({
        permissionLauncher.launch(
            arrayOf(
                ACCESS_FINE_LOCATION,
                ACCESS_COARSE_LOCATION
            )
        )
    })

    /*if (hasFinePermission || hasCoarsePermission) {
        if (viewModel.isLocationRetrieved != null && viewModel.isLocationRetrieved == true) {
            onFetchLocationSuccess()
        } else {
//            CheckLocationService { onFetchLocationSuccess() }
        }

        *//*viewModel.isLocationRetrieved?.let { _ ->
            //weatherViewModel.fetchWeather(lat, lon, API_KEY)
            onFetchLocationSuccess()
        } ?: CheckLocationService {
            onFetchLocationSuccess()
        }*//*
    } else {

    }*/
}