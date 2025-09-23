package com.example.weatheringwithyou.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.LocationManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class GpsLifecycleObserver(
    private val context: Context,
    private val onGpsChanged: (Boolean) -> Unit
) : DefaultLifecycleObserver {

    private var receiver: BroadcastReceiver? = null

    override fun onStart(owner: LifecycleOwner) {
        receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == LocationManager.PROVIDERS_CHANGED_ACTION) {
                    val lm = ctx?.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    val gpsEnabled = lm?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
                    onGpsChanged(gpsEnabled)
                }
            }
        }
        val filter = IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION)
        context.registerReceiver(receiver, filter)
    }

    override fun onStop(owner: LifecycleOwner) {
        receiver?.let { context.unregisterReceiver(it) }
        receiver = null
    }
}