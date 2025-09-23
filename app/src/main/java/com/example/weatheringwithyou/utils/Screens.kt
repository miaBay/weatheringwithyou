package com.example.weatheringwithyou.utils

sealed class Screen(val route: String) {
    object Authentication : Screen("auth")
    object Location : Screen("location")
    object Main : Screen("main")
    object WeatherTab : Screen("weatherTab/{lat}/{lon}")

}