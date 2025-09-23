package com.example.weatheringwithyou

import android.location.Location
import com.example.weatheringwithyou.data.LocationUiState
import com.example.weatheringwithyou.viewmodels.LocationPermissionViewModel
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationPermissionViewModelTest {

    private lateinit var viewModel: LocationPermissionViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var settingsClient: SettingsClient

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
        fusedLocationClient = mockk(relaxed = true)
        settingsClient = mockk(relaxed = true)

        viewModel = LocationPermissionViewModel(fusedLocationClient, settingsClient)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `checkGpsSettings sets GpsEnabled on success`() {
        /*val task: Task<LocationSettingsResponse> = mockk(relaxed = true)
        val successListener = slot<OnSuccessListener<Void>>()

        every { settingsClient.checkLocationSettings(any()) } returns task
        every { task.addOnSuccessListener(any()) } answers {
            successListener.captured.onSuccess(null)
            task
        }

        viewModel.checkGpsSettings()*/

        val task: Task<LocationSettingsResponse> = mockk(relaxed = true)
        val successSlot = slot<OnSuccessListener<LocationSettingsResponse>>()

        every { settingsClient.checkLocationSettings(any()) } returns task
        every { task.addOnSuccessListener(capture(successSlot)) } answers {
            successSlot.captured.onSuccess(mockk()) // simulate success
            task
        }

        viewModel.checkGpsSettings()

        assertTrue(viewModel.uiState.value is LocationUiState.GpsEnabled)
    }

    @Test
    fun `checkGpsSettings sets GpsResolutionRequired on ResolvableApiException`() {
        val task: Task<LocationSettingsResponse> = mockk()

        every { settingsClient.checkLocationSettings(any()) } returns task

        every { task.addOnSuccessListener(any()) } returns task
        every { task.addOnFailureListener(any()) } answers {
            val listener = firstArg<OnFailureListener>()
            listener.onFailure(mockk<ResolvableApiException>())
            task
        }

        viewModel.checkGpsSettings()

        assertTrue(viewModel.uiState.value is LocationUiState.GpsResolutionRequired)
    }

    @Test
    fun `checkGpsSettings sets GpsDisabled on generic exception`() {
        val task: Task<LocationSettingsResponse> = mockk()

        every { settingsClient.checkLocationSettings(any()) } returns task

        // Prevent success from ever being called
        every { task.addOnSuccessListener(any()) } returns task

        // Force failure with a RuntimeException
        every { task.addOnFailureListener(any()) } answers {
            val listener = firstArg<OnFailureListener>()
            listener.onFailure(RuntimeException("GPS disabled"))
            task
        }

        // Run
        viewModel.checkGpsSettings()

        // Assert
        assertTrue(viewModel.uiState.value is LocationUiState.GpsDisabled)
    }

    @Test
    fun `setPermissionDenied updates state`() {
        viewModel.setPermissionDenied()
        assertTrue(viewModel.uiState.value is LocationUiState.PermissionDenied)
    }

    @Test
    fun `setPermissionGranted updates state`() {
        viewModel.setPermissionGranted()
        assertTrue(viewModel.uiState.value is LocationUiState.PermissionGranted)
    }

    @Test
    fun `resetState sets Loading`() {
        viewModel.resetState()
        assertTrue(viewModel.uiState.value is LocationUiState.Loading)
    }

    @Test
    fun `fetchLastLocation sets LocationAvailable when lastLocation is not null`() {
        val location = mockk<Location>()
        every { location.latitude } returns 45.0
        every { location.longitude } returns 7.0

        val task: Task<Location> = mockk(relaxed = true)
        every { fusedLocationClient.lastLocation } returns task

        every { task.addOnSuccessListener(any()) } answers {
            val listener = firstArg<OnSuccessListener<Location>>()
            listener.onSuccess(location)
            task
        }

        viewModel.fetchLastLocation()

        val state = viewModel.uiState.value
        assertTrue(state is LocationUiState.LocationAvailable)
        val locState = state as LocationUiState.LocationAvailable
        assertEquals(45.0, locState.lat, 0.0)
        assertEquals(7.0, locState.lon, 0.0)
    }

    @Test
    fun `fetchLastLocation sets LocationAvailable when lastLocation is null but getCurrentLocation succeeds`() {
        val location = mockk<Location>()
        every { location.latitude } returns 10.0
        every { location.longitude } returns 20.0

        val lastTask: Task<Location> = mockk(relaxed = true)
        val currentTask: Task<Location> = mockk(relaxed = true)

        every { fusedLocationClient.lastLocation } returns lastTask
        every { fusedLocationClient.getCurrentLocation(any<Int>(), any<CancellationToken>()) } returns currentTask

        every { lastTask.addOnSuccessListener(any()) } answers {
            val listener = firstArg<OnSuccessListener<Location>>()
            listener.onSuccess(location)
            lastTask
        }

        every { currentTask.addOnSuccessListener(any()) } answers {
            val listener = firstArg<OnSuccessListener<Location>>()
            listener.onSuccess(location)
            currentTask
        }

        viewModel.fetchLastLocation()

        val state = viewModel.uiState.value
        assertTrue(state is LocationUiState.LocationAvailable)
        val locState = state as LocationUiState.LocationAvailable
        assertEquals(10.0, locState.lat, 0.0)
        assertEquals(20.0, locState.lon, 0.0)
    }
}