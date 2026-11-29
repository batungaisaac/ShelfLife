package com.example.shelflife.ui

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.shelflife.data.SettingsRepository
import com.example.shelflife.sensor.LocationReader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// How close counts as being at the supermarket.
const val NEAR_SUPERMARKET_METRES = 300f

class SupermarketViewModel(application: Application) : AndroidViewModel(application) {

    private val settings = SettingsRepository(application)
    private val locationReader = LocationReader(application)

    // Metres to the saved supermarket. Null when there's no supermarket,
    // no location permission, or no fix.
    private val _distance = MutableStateFlow<Float?>(null)
    val distance: StateFlow<Float?> = _distance.asStateFlow()

    // Called when Home opens, not in the background, so location is only
    // read while the user is actually looking at the app.
    fun checkDistance() = viewModelScope.launch {
        val supermarket = settings.supermarket.first()
        val here = if (supermarket != null && hasLocationPermission(getApplication())) {
            locationReader.currentLocation()
        } else null
        _distance.value = if (supermarket != null && here != null) {
            val result = FloatArray(1)
            Location.distanceBetween(here.latitude, here.longitude, supermarket.latitude, supermarket.longitude, result)
            result[0]
        } else null
    }
}
