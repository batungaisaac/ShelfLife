package com.example.shelflife.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

const val EXPIRY_CHANNEL_ID = "expiry_reminders"

// Channels only exist on Android 8+. Creating one that already exists does
// nothing, so it's fine to call this every time the app starts.
fun createExpiryChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val channel = NotificationChannel(
        EXPIRY_CHANNEL_ID,
        "Expiry reminders",
        NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
        description = "Daily reminder about food that is about to expire"
    }
    context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
}
