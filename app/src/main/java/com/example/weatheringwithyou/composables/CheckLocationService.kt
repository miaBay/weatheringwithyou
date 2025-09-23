package com.example.weatheringwithyou.composables

import android.app.Activity
import android.content.Context
import android.content.IntentSender
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.weatheringwithyou.utils.LocationHelper.locationSettingsRequest
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationServices

@Composable
fun CheckLocationService(
    onGranted: @Composable () -> Unit,
//    onDenied: @Composable () -> Unit
) {
    val context: Context = LocalContext.current
    val activity = context as Activity

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onGranted
        } else {
            // ❌ User denied
        }
    }

    val client = LocationServices.getSettingsClient(context)
    val task = client.checkLocationSettings(locationSettingsRequest)

    task.addOnFailureListener { exception ->
        if (exception is ResolvableApiException) {
            try {
                val intentSenderRequest = IntentSenderRequest.Builder(exception.resolution).build()
                launcher.launch(intentSenderRequest)
            } catch (sendEx: IntentSender.SendIntentException) {
                // Ignore
            }
        }
    }
}