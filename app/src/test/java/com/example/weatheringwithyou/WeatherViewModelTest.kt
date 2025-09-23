package com.example.weatheringwithyou

import android.content.Context
import com.example.weatheringwithyou.models.WeatherHistory
import com.example.weatheringwithyou.repositories.WeatherRepository
import com.example.weatheringwithyou.utils.WeatherUiState
import com.example.weatheringwithyou.viewmodels.WeatherViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: WeatherRepository
    private lateinit var context: Context
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        repository = mockk()
        context = mockk(relaxed = true)

        // default: history flow
        every { repository.getWeatherHistory() } returns MutableStateFlow(emptyList())

        viewModel = WeatherViewModel(repository, context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState starts as Loading`() = runTest {
        assertTrue(viewModel.uiState.value is WeatherUiState.Loading)
    }

    @Test
    fun `fetchWeather sets Success on successful fetch`() = runTest {
        val fakeWeather = WeatherHistory(
            city = "Turin",
            country = "IT",
            description = "description",
            temperature = 12.toDouble(),
            weatherType = "rainy",
            sunrise = 111L,
            sunset = 222L,
            timestamp = 100L,
            icon = "01d"
        )

        coEvery { repository.fetchAndSaveWeather(45.0, 7.0, "apikey") } returns fakeWeather

        viewModel.fetchWeather(45.0, 7.0, "apikey")

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Success)
        assertEquals(fakeWeather, (state as WeatherUiState.Success).weather)
    }

    @Test
    fun `fetchWeather sets Error on exception`() = runTest {
        coEvery { repository.fetchAndSaveWeather(any(), any(), any()) } throws RuntimeException("Boom!")

        viewModel.fetchWeather(0.0, 0.0, "apikey")

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is WeatherUiState.Error)
        assertEquals("Boom!", (state as WeatherUiState.Error).message)
    }
}