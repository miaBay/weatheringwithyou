package com.example.weatheringwithyou.viewmodels

import androidx.lifecycle.ViewModel
import com.example.weatheringwithyou.data.LocationUiState
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.location.SettingsClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class LocationPermissionViewModel @Inject constructor(
    private val fusedLocationClient: FusedLocationProviderClient,
    private val settingsClient: SettingsClient
) : ViewModel() {

    private var isGpsDialogShowedUp = false
    private val _uiState = MutableStateFlow<LocationUiState>(LocationUiState.Loading)
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    private val locationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        5000L // 5s interval
    ).build()

    fun checkGpsSettings() {
        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)

        settingsClient.checkLocationSettings(builder.build())
            .addOnSuccessListener {
                _uiState.value = LocationUiState.GpsEnabled
            }
            .addOnFailureListener { exception ->
                if (exception is ResolvableApiException && !isGpsDialogShowedUp) {
                    _uiState.value = LocationUiState.GpsResolutionRequired(exception)
                    isGpsDialogShowedUp = true
                } else {
                    _uiState.value = LocationUiState.GpsDisabled
                }
            }
    }

    fun setPermissionDenied() {
        _uiState.value = LocationUiState.PermissionDenied
    }

    fun setPermissionGranted() {
        _uiState.value = LocationUiState.PermissionGranted
    }

    fun resetState() {
        _uiState.value = LocationUiState.Loading
    }

    fun fetchLastLocation() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    _uiState.value = LocationUiState.LocationAvailable(
                        lat = location.latitude,
                        lon = location.longitude
                    )
                } else {
                    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                        .addOnSuccessListener { location ->
                            if (location != null) {
                                _uiState.value = LocationUiState.LocationAvailable(
                                    lat = location.latitude,
                                    lon = location.longitude
                                )
                            }
                        }
                }
            }
        } catch (e: SecurityException) {
            // permission lost
        }
    }
}