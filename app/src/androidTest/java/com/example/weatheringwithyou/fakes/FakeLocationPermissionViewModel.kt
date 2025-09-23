package com.example.weatheringwithyou.fakes

import androidx.lifecycle.ViewModel
import com.example.weatheringwithyou.data.LocationUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeLocationPermissionViewModel : ViewModel() {
    private val _locationState = MutableStateFlow<LocationUiState>(LocationUiState.Loading)
    val locationState: StateFlow<LocationUiState> = _locationState

    fun setState(state: LocationUiState) {
        _locationState.value = state
    }
}