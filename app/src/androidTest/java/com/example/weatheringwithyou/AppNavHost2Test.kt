package com.example.weatheringwithyou

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.weatheringwithyou.composables.AppNavHost2
import com.example.weatheringwithyou.fakes.FakeLocationPermissionViewModel
import org.junit.Rule
import org.junit.Test

@get:Rule
val composeTestRule = createAndroidComposeRule<ComponentActivity>()

@Test
fun startDestination_isAuthentication_whenNoUser() {
    composeTestRule.setContent {
        AppNavHost2(
            locationPermissionViewModel = FakeLocationPermissionViewModel(),
            resolutionLauncher = FakeResolutionLauncher(),
            permissionLauncher = FakePermissionLauncher()
        )
    }
    composeTestRule.onNodeWithText("Login").assertExists()
}