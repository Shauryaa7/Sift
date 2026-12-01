package com.shaur.aiscreenshotcompanion.data.worker

import android.content.Context
import android.content.SharedPreferences
import android.provider.MediaStore
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.shaur.aiscreenshotcompanion.data.detector.MediaStoreScreenshotDetector
import com.shaur.aiscreenshotcompanion.data.repository.ScreenshotRepository
import com.shaur.aiscreenshotcompanion.util.NotificationHelper
import com.shaur.aiscreenshotcompanion.util.PermissionUtils

class ScreenshotDetectionWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (!PermissionUtils.hasStoragePermission(context)) {
            return Result.failure()
        }

        scheduleContentUriTriggerWorker(context, forceReplace = true)

        val repository = ScreenshotRepository(context)
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var lastScanTime = prefs.getLong(KEY_LAST_SCAN_TIME, 0L)
        val notifiedIds = prefs.getStringSet(KEY_NOTIFIED_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()

        val detector = MediaStoreScreenshotDetector(context)

        if (lastScanTime == 0L) {
            repository.syncWithMediaStore()
            OcrWorker.enqueueOcrWork(context)
            val allScreenshots = detector.fetchScreenshots(limit = 500)
            if (allScreenshots.isNotEmpty()) {
                lastScanTime = allScreenshots.maxOf { it.dateAdded }
                val initialIds = allScreenshots.map { it.id.toString() }.toSet()
                prefs.edit()
                    .putLong(KEY_LAST_SCAN_TIME, lastScanTime)
                    .putStringSet(KEY_NOTIFIED_IDS, initialIds)
                    .apply()
            }
            return Result.success()
        }

        val newScreenshots = detector.fetchScreenshots(sinceTimestampSeconds = lastScanTime)

        if (newScreenshots.isNotEmpty()) {
            var updatedMaxTime = lastScanTime
            for (screenshot in newScreenshots) {
                repository.persistDetectedScreenshot(screenshot)
                val idStr = screenshot.id.toString()
                if (!notifiedIds.contains(idStr)) {
                    NotificationHelper.showScreenshotDetectedNotification(context, screenshot)
                    notifiedIds.add(idStr)
                    if (screenshot.dateAdded > updatedMaxTime) {
                        updatedMaxTime = screenshot.dateAdded
                    }
                    prefs.edit()
                        .putLong(KEY_LAST_SCAN_TIME, updatedMaxTime)
                        .putStringSet(KEY_NOTIFIED_IDS, notifiedIds.toList().takeLast(200).toSet())
                        .apply()
                }
            }
            OcrWorker.enqueueOcrWork(context)
        }

        return Result.success()
    }

    companion object {
        private const val PREFS_NAME = "screenshot_detection_prefs"
        private const val KEY_LAST_SCAN_TIME = "last_scan_time"
        private const val KEY_NOTIFIED_IDS = "notified_screenshot_ids"
        const val WORK_NAME = "screenshot_content_uri_trigger_work"

        fun scheduleContentUriTriggerWorker(context: Context, forceReplace: Boolean = false) {
            val constraints = Constraints.Builder()
                .addContentUriTrigger(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<ScreenshotDetectionWorker>()
                .setConstraints(constraints)
                .build()

            val policy = if (forceReplace) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                policy,
                workRequest
            )
        }
    }
}
