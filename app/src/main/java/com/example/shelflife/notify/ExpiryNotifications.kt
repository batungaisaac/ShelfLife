package com.example.shelflife.notify

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.shelflife.MainActivity

const val EXPIRY_CHANNEL_ID = "expiry_reminders"
private const val EXPIRY_NOTIFICATION_ID = 1

// Extra on the intent that tells MainActivity which screen to open.
const val EXTRA_OPEN_SCREEN = "open_screen"
const val SCREEN_EXPIRING_SOON = "expiring_soon"

/**
 * Creates the notification channel for expiry reminders. Channels only exist on Android 8+.
 * Creating one that already exists does nothing, so it's fine to call this on every start.
 */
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

/**
 * Shows the daily reminder, e.g. "3 items expire tomorrow". Tapping it opens Expiring Soon.
 * Does nothing if notifications are off.
 */
@SuppressLint("MissingPermission") // checked by hasNotificationPermission
fun showExpiryNotification(context: Context, count: Int, days: Int) {
    if (!hasNotificationPermission(context)) return
    val noun = if (count == 1) "item expires" else "items expire"
    val title = if (days == 1) "$count $noun tomorrow" else "$count $noun within $days days"
    // Explicit intent straight to MainActivity, with the screen as an extra.
    // SINGLE_TOP reuses the open activity instead of stacking a new one.
    val open = Intent(context, MainActivity::class.java)
        .putExtra(EXTRA_OPEN_SCREEN, SCREEN_EXPIRING_SOON)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    // IMMUTABLE so no other app can change where the tap goes.
    val tap = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    val notification = NotificationCompat.Builder(context, EXPIRY_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(title)
        .setContentText("Use them before they go off")
        .setContentIntent(tap)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(EXPIRY_NOTIFICATION_ID, notification)
}

/** True if we can post notifications. Before Android 13 they're allowed without asking. */
fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
