package com.shaur.aiscreenshotcompanion.service

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import com.shaur.aiscreenshotcompanion.R
import com.shaur.aiscreenshotcompanion.data.detector.MediaStoreScreenshotDetector
import com.shaur.aiscreenshotcompanion.data.observer.ScreenshotContentObserver
import com.shaur.aiscreenshotcompanion.util.NotificationHelper
import com.shaur.aiscreenshotcompanion.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class ScreenshotMonitorService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handler = Handler(Looper.getMainLooper())
    private var observer: ScreenshotContentObserver? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
        startForeground(NOTIFICATION_ID, monitoringNotification())

        observer = ScreenshotContentObserver(handler) {
            serviceScope.launch { processNewScreenshots() }
        }
        contentResolver.registerContentObserver(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            true,
            observer!!
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        observer?.let(contentResolver::unregisterContentObserver)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun processNewScreenshots() {
        if (!PermissionUtils.hasStoragePermission(this)) return

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val lastScanTime = prefs.getLong(KEY_LAST_SCAN_TIME, 0L)
        val detector = MediaStoreScreenshotDetector(this)

        if (lastScanTime == 0L) {
            val existing = detector.fetchScreenshots()
            existing.maxOfOrNull { it.dateAdded }?.let {
                prefs.edit().putLong(KEY_LAST_SCAN_TIME, it).apply()
            }
            prefs.edit().putStringSet(
                KEY_NOTIFIED_IDS,
                existing.map { it.id.toString() }.toSet()
            ).apply()
            return
        }

        val notifiedIds = prefs.getStringSet(KEY_NOTIFIED_IDS, emptySet())
            ?.toMutableSet() ?: mutableSetOf()
        val newScreenshots = detector.fetchScreenshots(
            sinceTimestampSeconds = (lastScanTime - 1).coerceAtLeast(0)
        )

        newScreenshots
            .filterNot { it.id.toString() in notifiedIds }
            .forEach {
                NotificationHelper.showScreenshotDetectedNotification(this, it)
                notifiedIds.add(it.id.toString())
            }

        val newestTime = newScreenshots.maxOfOrNull { it.dateAdded }
        if (newestTime != null) {
            prefs.edit()
                .putLong(KEY_LAST_SCAN_TIME, maxOf(lastScanTime, newestTime))
                .putStringSet(KEY_NOTIFIED_IDS, notifiedIds.toList().takeLast(200).toSet())
                .apply()
        }
    }

    private fun monitoringNotification() =
        NotificationCompat.Builder(this, NotificationHelper.MONITORING_CHANNEL_ID)
            .setSmallIcon(
                if (applicationInfo.icon != 0) applicationInfo.icon else R.mipmap.ic_launcher
            )
            .setContentTitle("Screenshot monitoring active")
            .setContentText("Watching for new screenshots")
            .setOngoing(true)
            .setSilent(true)
            .build()

    companion object {
        const val MONITORING_CHANNEL_ID = "screenshot_monitoring_channel"
        private const val NOTIFICATION_ID = 1000000001
        private const val PREFS_NAME = "screenshot_detection_prefs"
        private const val KEY_LAST_SCAN_TIME = "last_scan_time"
        private const val KEY_NOTIFIED_IDS = "notified_screenshot_ids"
    }
}
