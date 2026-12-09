package com.example.shelflife.notify

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.shelflife.data.AppDatabase
import com.example.shelflife.data.SettingsRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Runs once a day in the background and counts what's about to expire,
 * using the same warning window the user picked in Settings.
 * CoroutineWorker runs off the main thread, so the database call is safe here.
 */
class ExpiryCheckWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val days = SettingsRepository(applicationContext).warningDays.first()
        val count = AppDatabase.getDatabase(applicationContext).foodItemDao().countExpiringWithin(days)
        Log.d("ExpiryCheckWorker", "$count items expiring within $days days")
        // Nothing to warn about, so no notification.
        if (count > 0) showExpiryNotification(applicationContext, count, days)
        return Result.success()
    }
}

/**
 * Schedules [ExpiryCheckWorker] once a day.
 * KEEP means opening the app again doesn't restart the 24 hour timer.
 */
fun scheduleDailyExpiryCheck(context: Context) {
    val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(1, TimeUnit.DAYS).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "daily_expiry_check",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}
