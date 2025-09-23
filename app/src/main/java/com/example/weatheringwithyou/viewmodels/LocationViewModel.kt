package com.example.weatheringwithyou.viewmodels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.launch

class LocationViewModel : ViewModel() {
    var location by mutableStateOf<Pair<String, String>?>(null)
        private set

    var permissionDeniedPermanently by mutableStateOf(false)
        private set

    fun updateLocation(context: Context) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        try {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    viewModelScope.launch {
                        location = Pair(loc.latitude.toString(), loc.longitude.toString())
                    }

                } else {
                    val request = LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY, 1000L
                    ).setMaxUpdates(1).build()

                    fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                        .addOnSuccessListener { fresh ->
                            fresh?.let {
                                viewModelScope.launch {
                                    location = Pair(it.latitude.toString(), it.longitude.toString())
                                }
                            }
                        }
                }
            }
        } catch (e: SecurityException) {
            // permission lost
        }
    }

    fun markPermissionDeniedPermanently() {
        permissionDeniedPermanently = true
    }
}