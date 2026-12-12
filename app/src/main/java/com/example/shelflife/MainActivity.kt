package com.example.shelflife

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.shelflife.data.SettingsRepository
import com.example.shelflife.notify.EXTRA_OPEN_SCREEN
import com.example.shelflife.notify.SCREEN_EXPIRING_SOON
import com.example.shelflife.notify.createExpiryChannel
import com.example.shelflife.notify.hasNotificationPermission
import com.example.shelflife.notify.scheduleDailyExpiryCheck
import com.example.shelflife.sensor.LightSensor
import com.example.shelflife.sensor.ShakeDetector
import com.example.shelflife.ui.FoodViewModel
import com.example.shelflife.ui.ShelfLifeApp
import com.example.shelflife.ui.theme.ShelfLifeTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: FoodViewModel by viewModels()

    // Gets one event per shake, passed down to the app below.
    private val shakes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    // Set when the expiry notification is tapped. A channel holds the event
    // until the app is drawn and ready to navigate.
    private val openExpiringSoon = Channel<Unit>(Channel.CONFLATED)

    private val askNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Demo items on first launch, so the lists aren't empty.
        viewModel.insertSampleItemsIfEmpty()

        createExpiryChannel(this)
        scheduleDailyExpiryCheck(this)
        // Android 13+ has notifications off until the user allows them.
        // If they say no, the app still works, just without the daily reminder.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission(this)) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // Starts on resume and stops on pause, so the sensor isn't
        // draining the battery while the app is in the background.
        val shakeDetector = ShakeDetector(this, onShake = { shakes.tryEmit(Unit) })
        // Follow the Settings switch. Collected while started, so coming back
        // from Settings picks up the new value straight away.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                SettingsRepository(this@MainActivity).shakeEnabled.collect { on ->
                    // No accelerometer means no shake shortcut, the rest of the app works the same.
                    if (!shakeDetector.isAvailable) return@collect
                    if (on) {
                        lifecycle.addObserver(shakeDetector)
                    } else {
                        // Switched off, so stop listening to the sensor at all.
                        lifecycle.removeObserver(shakeDetector)
                        shakeDetector.stop()
                    }
                }
            }
        }

        // Only on a fresh start, so rotating doesn't jump back to Expiring Soon.
        if (savedInstanceState == null) handleOpenScreen(intent)
        // A shake and a notification tap both end up on Expiring Soon.
        val openExpiring = merge(shakes, openExpiringSoon.receiveAsFlow())

        // The top bar is always navy, so keep the status bar icons white.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        val lightSensor = LightSensor(this)
        val autoDarkSetting = SettingsRepository(this).autoDark
        setContent {
            val autoDark by autoDarkSetting.collectAsStateWithLifecycle(initialValue = false)
            val roomIsDark by lightSensor.isDark.collectAsStateWithLifecycle()
            val useSensor = autoDark && lightSensor.isAvailable
            // Only listen to the light sensor while the setting is on.
            DisposableEffect(useSensor) {
                if (useSensor) lifecycle.addObserver(lightSensor)
                onDispose {
                    lifecycle.removeObserver(lightSensor)
                    lightSensor.stop()
                }
            }
            ShelfLifeTheme(darkTheme = if (useSensor) roomIsDark else isSystemInDarkTheme()) {
                ShelfLifeApp(viewModel, shakes = openExpiring)
            }
        }
    }

    // The app was already open when the notification was tapped.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleOpenScreen(intent)
    }

    private fun handleOpenScreen(intent: Intent) {
        if (intent.getStringExtra(EXTRA_OPEN_SCREEN) == SCREEN_EXPIRING_SOON) openExpiringSoon.trySend(Unit)
    }
}
