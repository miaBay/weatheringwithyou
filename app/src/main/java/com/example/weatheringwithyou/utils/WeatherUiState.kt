package com.example.weatheringwithyou.utils

import com.example.weatheringwithyou.models.WeatherHistory

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val weather: WeatherHistory) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}