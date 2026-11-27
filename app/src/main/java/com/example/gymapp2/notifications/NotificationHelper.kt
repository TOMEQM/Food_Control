package com.example.gymapp2.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object NotificationHelper {

    const val CHANNEL_ID = "product_expiration_channel"
    private const val CHANNEL_NAME = "Powiadomienia o dacie ważności"
    private const val WORK_TAG_PERIODIC = "expiration_check_periodic"
    private const val WORK_TAG_ONETIME = "expiration_check_onetime"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Powiadomienia o kończącej się lub przekroczonej dacie ważności produktów"
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun scheduleExpirationCheck(context: Context) {
        val workManager = WorkManager.getInstance(context)

        // Okresowe sprawdzanie raz dziennie w tle
        val periodicWork = PeriodicWorkRequestBuilder<ExpirationWorker>(1, TimeUnit.DAYS).build()
        workManager.enqueueUniquePeriodicWork(
            WORK_TAG_PERIODIC,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicWork
        )
    }

    fun triggerImmediateCheck(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val oneTimeWork = OneTimeWorkRequestBuilder<ExpirationWorker>().build()
        workManager.enqueueUniqueWork(
            WORK_TAG_ONETIME,
            ExistingWorkPolicy.REPLACE,
            oneTimeWork
        )
    }
}
