package com.example.weatheringwithyou.data

import com.google.android.gms.common.api.ResolvableApiException

sealed class LocationUiState {
    object Loading : LocationUiState()
    object GpsEnabled : LocationUiState()
    object GpsDisabled : LocationUiState()
    data class GpsResolutionRequired(val exception: ResolvableApiException) : LocationUiState()
    object PermissionDenied : LocationUiState()
    object PermissionGranted : LocationUiState()
    data class LocationAvailable(val lat: Double, val lon: Double) : LocationUiState()
}