package com.example.shelflife

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.example.shelflife.data.SettingsRepository
import com.example.shelflife.sensor.LightSensor
import com.example.shelflife.sensor.LocationReader
import com.example.shelflife.sensor.useDarkTheme
import com.example.shelflife.ui.EXPIRING_SOON_DAYS
import com.example.shelflife.ui.SettingsScreen
import com.example.shelflife.ui.theme.ShelfLifeTheme
import kotlinx.coroutines.launch

// Settings get their own activity rather than another route in the nav graph.
class SettingsActivity : ComponentActivity() {

    private lateinit var settings: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        settings = SettingsRepository(applicationContext)
        val lightSensor = LightSensor(this)
        setContent {
            val shakeEnabled by settings.shakeEnabled.collectAsState(initial = true)
            val autoDark by settings.autoDark.collectAsState(initial = false)
            val warningDays by settings.warningDays.collectAsState(initial = EXPIRING_SOON_DAYS)
            val supermarket by settings.supermarket.collectAsState(initial = null)
            // Same theme choice as the main screens, so Settings goes dark with them.
            ShelfLifeTheme(darkTheme = lightSensor.useDarkTheme(autoDark)) {
                SettingsScreen(
                    shakeEnabled = shakeEnabled,
                    warningDays = warningDays,
                    onShakeChange = { lifecycleScope.launch { settings.setShakeEnabled(it) } },
                    autoDark = autoDark,
                    onAutoDarkChange = { lifecycleScope.launch { settings.setAutoDark(it) } },
                    onWarningDaysChange = { lifecycleScope.launch { settings.setWarningDays(it) } },
                    supermarket = supermarket,
                    onSaveLocation = ::saveCurrentLocation,
                    onClearSupermarket = { lifecycleScope.launch { settings.clearSupermarket() } },
                    onBack = { finish() }
                )
            }
        }
    }

    // Only called once the location permission has been granted.
    private fun saveCurrentLocation(onDone: (Boolean) -> Unit) {
        lifecycleScope.launch {
            val location = LocationReader(applicationContext).currentLocation()
            if (location != null) settings.setSupermarket(location.latitude, location.longitude)
            onDone(location != null)
        }
    }
}
