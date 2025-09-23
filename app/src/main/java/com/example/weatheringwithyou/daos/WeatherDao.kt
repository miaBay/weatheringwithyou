package com.example.weatheringwithyou.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.weatheringwithyou.models.WeatherHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Insert
    suspend fun insert(weather: WeatherHistory)

    @Query("SELECT * FROM weather_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<WeatherHistory>>

    @Query("SELECT * FROM weather_history ORDER BY timestamp DESC LIMIT 1")
    fun getLatestRecord(): Flow<WeatherHistory>
}