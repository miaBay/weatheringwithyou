package com.example.weatheringwithyou.repositories

import com.example.weatheringwithyou.apis.WeatherApiService
import com.example.weatheringwithyou.daos.WeatherDao
import com.example.weatheringwithyou.models.WeatherHistory
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class WeatherRepository @Inject constructor(
    private val api: WeatherApiService,
    private val dao: WeatherDao
) {
    suspend fun fetchAndSaveWeather(lat: Double, lon: Double, apiKey: String): WeatherHistory {
        val response = api.getCurrentWeather(lat, lon, apiKey)

        val history = WeatherHistory(
            city = response.name,
            country = response.sys.country,
            description = response.weather.firstOrNull()?.description ?: "",
            temperature = response.main.temp,
            weatherType = response.weather.firstOrNull()?.main ?: "",
            sunrise = response.sys.sunrise,
            sunset = response.sys.sunset,
            timestamp = System.currentTimeMillis(),
            icon = response.weather[0].icon
        )

        dao.insert(history)
        return history
    }

    fun getWeatherHistory(): Flow<List<WeatherHistory>> = dao.getAllHistory()

    fun getLatestRecord(): Flow<WeatherHistory> = dao.getLatestRecord()
}