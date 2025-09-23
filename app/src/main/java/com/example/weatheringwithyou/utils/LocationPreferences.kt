package com.example.weatheringwithyou.utils

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

object LocationPreferences {
    val Context.dataStore by preferencesDataStore(name = "location_prefs")

    private val LAT_KEY = doublePreferencesKey("latitude")
    private val LON_KEY = doublePreferencesKey("longitude")

    suspend fun saveLocation(context: Context, lat: Double, lon: Double) {
        context.dataStore.edit { prefs ->
            prefs[LAT_KEY] = lat
            prefs[LON_KEY] = lon
        }
    }

    fun getLocation(context: Context): Flow<Pair<Double?, Double?>> {
        return context.dataStore.data.map { prefs ->
            val lat = prefs[LAT_KEY]
            val lon = prefs[LON_KEY]
            Pair(lat, lon)
        }
    }
}