package com.example.weatheringwithyou.utils

object WeatherIcons {
    val weatherIconMap = mapOf(
        // Clear Sky
        "01d" to "☀️",   // Sun
        "01n" to "🌙",   // Moon

        // Few Clouds
        "02d" to "🌤️",  // Sun behind small cloud
        "02n" to "🌥️",  // Night clouds

        // Scattered Clouds
        "03d" to "☁️",  // Cloud
        "03n" to "☁️",

        // Broken Clouds
        "04d" to "☁️", // Two clouds (overcast)
        "04n" to "☁️",

        // Shower Rain
        "09d" to "🌧️",  // Cloud with rain
        "09n" to "🌧️",

        // Rain
        "10d" to "🌦️",  // Sun behind rain cloud
        "10n" to "🌧️",  // Night rain

        // Thunderstorm
        "11d" to "⛈️",  // Thunderstorm
        "11n" to "⛈️",

        // Snow
        "13d" to "❄️",  // Snowflake
        "13n" to "❄️",

        // Mist
        "50d" to "🌫️",  // Fog/Mist
        "50n" to "🌫️"
    )
}