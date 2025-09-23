package com.example.weatheringwithyou

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.weatheringwithyou.daos.WeatherDao
import com.example.weatheringwithyou.models.WeatherHistory
import com.example.weatheringwithyou.utils.BitmapConverters

@Database(entities = [WeatherHistory::class], version = 1)
@TypeConverters(BitmapConverters::class)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
}