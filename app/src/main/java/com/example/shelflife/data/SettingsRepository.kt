package com.example.shelflife.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.shelflife.ui.EXPIRING_SOON_DAYS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The user's saved supermarket location, for the near-supermarket banner. */
data class Supermarket(val latitude: Double, val longitude: Double)

private val Context.dataStore by preferencesDataStore(name = "settings")

/**
 * Small app settings saved on the phone with DataStore. Nothing here leaves the device.
 * Each value is a Flow, so screens and the worker always read the latest setting.
 */
class SettingsRepository(private val context: Context) {

    private val shakeKey = booleanPreferencesKey("shake_to_open")
    private val warningDaysKey = intPreferencesKey("expiring_soon_days")
    private val supermarketLatKey = doublePreferencesKey("supermarket_lat")
    private val supermarketLngKey = doublePreferencesKey("supermarket_lng")
    private val homeSortKey = stringPreferencesKey("home_sort")
    private val autoDarkKey = booleanPreferencesKey("auto_dark")

    /** Shake to open Add Item. On by default. */
    val shakeEnabled: Flow<Boolean> = context.dataStore.data.map { it[shakeKey] ?: true }

    /** How many days before expiry an item counts as expiring soon. */
    val warningDays: Flow<Int> = context.dataStore.data.map { it[warningDaysKey] ?: EXPIRING_SOON_DAYS }

    /** Switch to the dark theme when the light sensor says the room is dark. Off by default. */
    val autoDark: Flow<Boolean> = context.dataStore.data.map { it[autoDarkKey] ?: false }

    /** Name of the Home sort order, or null if the user never changed it. */
    val homeSort: Flow<String?> = context.dataStore.data.map { it[homeSortKey] }

    // Null until the user saves one.
    val supermarket: Flow<Supermarket?> = context.dataStore.data.map { prefs ->
        val lat = prefs[supermarketLatKey]
        val lng = prefs[supermarketLngKey]
        if (lat != null && lng != null) Supermarket(lat, lng) else null
    }

    suspend fun setShakeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[shakeKey] = enabled }
    }

    suspend fun setWarningDays(days: Int) {
        context.dataStore.edit { it[warningDaysKey] = days }
    }

    suspend fun setAutoDark(enabled: Boolean) {
        context.dataStore.edit { it[autoDarkKey] = enabled }
    }

    suspend fun setHomeSort(name: String) {
        context.dataStore.edit { it[homeSortKey] = name }
    }

    suspend fun setSupermarket(latitude: Double, longitude: Double) {
        context.dataStore.edit {
            it[supermarketLatKey] = latitude
            it[supermarketLngKey] = longitude
        }
    }

    /** Forgets the saved supermarket, which hides the banner. */
    suspend fun clearSupermarket() {
        context.dataStore.edit {
            it.remove(supermarketLatKey)
            it.remove(supermarketLngKey)
        }
    }
}
