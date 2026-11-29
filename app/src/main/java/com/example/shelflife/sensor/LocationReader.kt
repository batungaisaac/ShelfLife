package com.example.shelflife.sensor

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

// Gets the phone's position once. Callers check the location permission first.
// There's no ongoing tracking: one fix when asked, then the listener is gone.
class LocationReader(private val context: Context) {

    // Null if location is off or no fix comes back.
    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): Location? {
        val manager = context.getSystemService(LocationManager::class.java)
        // Network (wifi and cell towers) is quicker indoors and close enough for
        // a 300m check. Fall back to GPS if it's turned off.
        val provider = if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            LocationManager.NETWORK_PROVIDER
        } else {
            LocationManager.GPS_PROVIDER
        }
        return suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            LocationManagerCompat.getCurrentLocation(
                manager, provider, signal, ContextCompat.getMainExecutor(context)
            ) { cont.resume(it) }
        }
    }
}
