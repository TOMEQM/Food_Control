package com.example.gymapp2.notifications

import android.Manifest
import android.R
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.gymapp2.MainActivity
import com.example.gymapp2.data.AppDatabase
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class ExpirationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        val db = AppDatabase.getDatabase(context)
        val productDao = db.productDao()
        val products = productDao.getAllProducts().first()
        val today = LocalDate.now()

        for (product in products) {
            val daysUntilExpiration = ChronoUnit.DAYS.between(today, product.expirationDate)

            // ingerencja AI: Sprawdzenie flagi !product.notifiedExpired zapobiega ponownemu wysyłaniu powiadomienia
            if (daysUntilExpiration <= 0 && !product.notifiedExpired) {
                // Powiadomienie o przeterminowaniu
                val title = "Produkt przeterminowany!"
                val message = "Produkt \"${product.name}\" stracił ważność (${product.expirationDate})."

                sendNotification(context, product.id, title, message)
                productDao.updateProduct(
                    product.copy(notifiedExpired = true) // ingerencja AI: Oznaczenie wysłania powiadomienia w bazie
                )
            // ingerencja AI: Sprawdzenie flagi !product.notified3DaysBefore zapobiega ponownemu wysyłaniu powiadomienia
            } else if (daysUntilExpiration in 1..3 && !product.notified3DaysBefore) {
                // Powiadomienie 3 dni przed
                val title = "Przypomnienie o dacie ważności"
                val message = "Produkt \"${product.name}\" traci ważność za $daysUntilExpiration dni (${product.expirationDate})."

                sendNotification(context, product.id + 10000, title, message)
                productDao.updateProduct(
                    product.copy(notified3DaysBefore = true) // ingerencja AI: Oznaczenie wysłania powiadomienia w bazie
                )
            }
        }

        return Result.success()
    }

    private fun sendNotification(context: Context, notificationId: Int, title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
