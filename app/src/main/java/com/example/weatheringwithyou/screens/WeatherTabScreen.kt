package com.example.weatheringwithyou.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Button
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.weatheringwithyou.composables.WeatherCard
import com.example.weatheringwithyou.models.WeatherHistory
import com.example.weatheringwithyou.screens.CurrentWeatherScreen
import com.example.weatheringwithyou.utils.Constants.API_KEY
import com.example.weatheringwithyou.utils.WeatherUiState
import com.example.weatheringwithyou.viewmodels.WeatherViewModel

@Composable
fun WeatherTabScreen(
    latitude: Double,
    longitude: Double,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.fetchWeather(latitude, longitude, API_KEY)
    }

    val tabs = listOf("Current Weather", "History")
    var selectedTab by remember { mutableStateOf(0) }

    Column {
        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, color = Color.White) }
                )
            }
        }

        when (selectedTab) {
            0 -> CurrentWeatherScreen(
                viewModel,
                onRetry = {
                    viewModel.fetchWeather(latitude, longitude, API_KEY)
                })
            1 -> WeatherHistoryScreen()
        }
    }
}