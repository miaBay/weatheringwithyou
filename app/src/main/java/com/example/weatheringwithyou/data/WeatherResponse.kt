package com.example.weatheringwithyou.data

data class WeatherResponse(
    val name: String,
    val sys: Sys,
    val main: Main,
    val weather: List<Weather>,
    val coord: Coord
)

data class Sys(val country: String, val sunrise: Long, val sunset: Long)
data class Main(val temp: Double)
data class Weather(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

data class Coord(val lat: Double, val lon: Double)

sealed class NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>()
    data class Error(val errorMessage: String, val code: Int? = null) : NetworkResult<Nothing>()
    object Loading : NetworkResult<Nothing>()
}
