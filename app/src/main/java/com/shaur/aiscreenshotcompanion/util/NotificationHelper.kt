package com.shaur.aiscreenshotcompanion.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.shaur.aiscreenshotcompanion.MainActivity
import com.shaur.aiscreenshotcompanion.R
import com.shaur.aiscreenshotcompanion.data.model.DetectedScreenshot

object NotificationHelper {

    private const val CHANNEL_ID = "screenshot_detection_channel_v2"
    private const val CHANNEL_NAME = "Screenshot Detection"
    private const val CHANNEL_DESC = "Notifications confirming screenshot detection"
    const val MONITORING_CHANNEL_ID = "screenshot_monitoring_channel"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    MONITORING_CHANNEL_ID,
                    "Screenshot monitoring",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Background screenshot monitoring status"
                    setShowBadge(false)
                }
            )
        }
    }

    fun showScreenshotDetectedNotification(context: Context, screenshot: DetectedScreenshot) {
        if (!PermissionUtils.hasNotificationPermission(context)) return

        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            screenshot.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconRes = if (context.applicationInfo.icon != 0) {
            context.applicationInfo.icon
        } else {
            R.mipmap.ic_launcher
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(iconRes)
            .setContentTitle("📸 Screenshot detected — processing...")
            .setContentText(screenshot.fileName)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(screenshot.id.toInt(), builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
