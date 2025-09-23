package com.example.weatheringwithyou.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_history")
data class WeatherHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val city: String,
    val country: String,
    val description: String,
    val temperature: Double,
    val weatherType: String,
    val sunrise: Long,
    val sunset: Long,
    val timestamp: Long,
    val icon: String
) {
    val temperatureInCelsius: String
        get() {
            return "%.1f°C".format(temperature-273.15)
        }
}