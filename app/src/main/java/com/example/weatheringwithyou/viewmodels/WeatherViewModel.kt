package com.example.weatheringwithyou.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatheringwithyou.models.WeatherHistory
import com.example.weatheringwithyou.repositories.WeatherRepository
import com.example.weatheringwithyou.utils.LocationPreferences
import com.example.weatheringwithyou.utils.WeatherUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState

    val history: StateFlow<List<WeatherHistory>> = repository.getWeatherHistory()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun fetchWeather(latitude: Double, longitude: Double, apiKey: String) {
        viewModelScope.launch {
            try {
                val record = repository.fetchAndSaveWeather(latitude, longitude, apiKey)
                _uiState.value = WeatherUiState.Success(record)
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(e.message ?: "Failed to load weather")
            }
        }
    }
}