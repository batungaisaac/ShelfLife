package com.example.shelflife.notify

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

const val EXPIRY_CHANNEL_ID = "expiry_reminders"
private const val EXPIRY_NOTIFICATION_ID = 1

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

// e.g. "3 items expire tomorrow". Does nothing if notifications are off.
@SuppressLint("MissingPermission") // checked by hasNotificationPermission
fun showExpiryNotification(context: Context, count: Int, days: Int) {
    if (!hasNotificationPermission(context)) return
    val noun = if (count == 1) "item expires" else "items expire"
    val title = if (days == 1) "$count $noun tomorrow" else "$count $noun within $days days"
    val notification = NotificationCompat.Builder(context, EXPIRY_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(title)
        .setContentText("Use them before they go off")
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(EXPIRY_NOTIFICATION_ID, notification)
}

// Before Android 13 notifications are allowed without asking.
fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
