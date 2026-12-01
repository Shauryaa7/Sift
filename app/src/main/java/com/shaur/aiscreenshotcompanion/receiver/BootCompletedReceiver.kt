package com.shaur.aiscreenshotcompanion.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.shaur.aiscreenshotcompanion.data.worker.ScreenshotDetectionWorker
import com.shaur.aiscreenshotcompanion.service.ScreenshotMonitorService
import com.shaur.aiscreenshotcompanion.util.PermissionUtils

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (PermissionUtils.hasStoragePermission(context)) {
                ScreenshotDetectionWorker.scheduleContentUriTriggerWorker(context)
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, ScreenshotMonitorService::class.java)
                )
            }
        }
    }
}
