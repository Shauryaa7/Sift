package com.shaur.aiscreenshotcompanion.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.shaur.aiscreenshotcompanion.data.repository.ScreenshotRepository
import com.shaur.aiscreenshotcompanion.util.PermissionUtils

class OcrWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (!PermissionUtils.hasStoragePermission(context)) {
            return Result.failure()
        }

        val repository = ScreenshotRepository(context)
        repository.resetStuckOcr()

        var loopCount = 0

        while (loopCount < 20) {
            val count = repository.processPendingOcrBatch(batchSize = 10)
            if (count == 0) break
            loopCount++
        }

        return Result.success()
    }

    companion object {
        const val WORK_NAME = "screenshot_ocr_batch_work"

        fun enqueueOcrWork(context: Context) {
            val workRequest = OneTimeWorkRequestBuilder<OcrWorker>()
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
