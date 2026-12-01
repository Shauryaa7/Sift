package com.shaur.aiscreenshotcompanion.data.repository

import android.content.Context
import android.net.Uri
import com.shaur.aiscreenshotcompanion.data.detector.MediaStoreScreenshotDetector
import com.shaur.aiscreenshotcompanion.data.detector.ScreenshotDetector
import com.shaur.aiscreenshotcompanion.data.local.AppDatabase
import com.shaur.aiscreenshotcompanion.data.local.dao.ScreenshotDao
import com.shaur.aiscreenshotcompanion.data.local.entity.ScreenshotEntity
import com.shaur.aiscreenshotcompanion.data.model.DetectedScreenshot
import com.shaur.aiscreenshotcompanion.data.ocr.LocalOcrEngine
import com.shaur.aiscreenshotcompanion.util.PermissionUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ScreenshotRepository(
    private val context: Context,
    private val dao: ScreenshotDao = AppDatabase.getDatabase(context).screenshotDao(),
    private val detector: ScreenshotDetector = MediaStoreScreenshotDetector(context),
    private val ocrEngine: LocalOcrEngine = LocalOcrEngine(context)
) {

    val allScreenshotsFlow: Flow<List<ScreenshotEntity>> = dao.getAllScreenshotsFlow()

    fun searchScreenshots(rawQuery: String): Flow<List<ScreenshotEntity>> {
        val sanitized = rawQuery.replace(Regex("[*\"':()\\-^]"), " ").trim()
        val terms = sanitized.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (terms.isEmpty()) {
            return allScreenshotsFlow
        }
        val ftsQuery = terms.joinToString(" ") { "$it*" }
        return dao.searchScreenshotsFlow(ftsQuery)
    }

    suspend fun syncWithMediaStore(limit: Int = 0): Int = withContext(Dispatchers.IO) {
        if (!PermissionUtils.hasStoragePermission(context)) {
            return@withContext 0
        }

        val detectedList = detector.fetchScreenshotsResult(limit = limit).getOrElse {
            // A failed or permission-blocked scan is not evidence that the library is empty.
            return@withContext 0
        }

        val activeIds = detectedList.map { it.id }.toSet()

        val entitiesToUpsert = detectedList.map { detected ->
            val existing = dao.getById(detected.id)
            if (existing != null) {
                existing.copy(
                    uri = detected.uri.toString(),
                    fileName = detected.fileName,
                    dateAdded = detected.dateAdded,
                    width = detected.width,
                    height = detected.height,
                    size = detected.size,
                    mimeType = detected.mimeType
                )
            } else {
                ScreenshotEntity(
                    mediaStoreId = detected.id,
                    uri = detected.uri.toString(),
                    fileName = detected.fileName,
                    dateAdded = detected.dateAdded,
                    width = detected.width,
                    height = detected.height,
                    size = detected.size,
                    mimeType = detected.mimeType
                )
            }
        }

        dao.upsertAll(entitiesToUpsert)

        if (limit == 0) {
            reconcileDeletions(activeIds)
        }

        return@withContext entitiesToUpsert.size
    }

    suspend fun persistDetectedScreenshot(detected: DetectedScreenshot): Boolean = withContext(Dispatchers.IO) {
        val existing = dao.getById(detected.id)
        val entity = existing?.copy(
            uri = detected.uri.toString(),
            fileName = detected.fileName,
            dateAdded = detected.dateAdded,
            width = detected.width,
            height = detected.height,
            size = detected.size,
            mimeType = detected.mimeType
        ) ?: ScreenshotEntity(
            mediaStoreId = detected.id,
            uri = detected.uri.toString(),
            fileName = detected.fileName,
            dateAdded = detected.dateAdded,
            width = detected.width,
            height = detected.height,
            size = detected.size,
            mimeType = detected.mimeType
        )

        dao.upsert(entity)
        return@withContext (existing == null)
    }

    suspend fun resetStuckOcr() = withContext(Dispatchers.IO) {
        dao.resetStuckOcrToPending()
    }

    suspend fun setFavorite(id: Long, favorite: Boolean): Boolean = withContext(Dispatchers.IO) {
        dao.setFavorite(id, favorite) > 0
    }

    suspend fun setFavorites(ids: List<Long>, favorite: Boolean): Int = withContext(Dispatchers.IO) {
        if (ids.isEmpty()) 0 else dao.setFavorites(ids.distinct(), favorite)
    }

    suspend fun retryOcr(id: Long): Boolean = withContext(Dispatchers.IO) {
        dao.resetOcrForRetry(id) > 0
    }

    /** Call only after the corresponding MediaStore delete has been confirmed. */
    suspend fun removeAfterMediaStoreDelete(id: Long): Boolean = withContext(Dispatchers.IO) {
        dao.deleteById(id) > 0
    }

    suspend fun processPendingOcrBatch(batchSize: Int = 10): Int = withContext(Dispatchers.IO) {
        val pendingList = dao.getPendingOcrScreenshots(batchSize)
        if (pendingList.isEmpty()) return@withContext 0

        var processedCount = 0
        for (entity in pendingList) {
            dao.updateOcrResult(
                id = entity.mediaStoreId,
                text = entity.ocrText,
                status = "PROCESSING",
                processedAt = null,
                error = null
            )

            val uri = Uri.parse(entity.uri)
            val ocrResult = ocrEngine.processImageUri(uri)

            ocrResult.fold(
                onSuccess = { extractedText ->
                    dao.updateOcrResult(
                        id = entity.mediaStoreId,
                        text = extractedText,
                        status = "COMPLETED",
                        processedAt = System.currentTimeMillis(),
                        error = null
                    )
                    processedCount++
                },
                onFailure = { error ->
                    dao.updateOcrResult(
                        id = entity.mediaStoreId,
                        text = null,
                        status = "FAILED",
                        processedAt = System.currentTimeMillis(),
                        error = error.localizedMessage ?: "OCR processing failed"
                    )
                    processedCount++
                }
            )
        }

        return@withContext processedCount
    }

    suspend fun reconcileDeletions(activeMediaStoreIds: Set<Long>) = withContext(Dispatchers.IO) {
        if (!PermissionUtils.hasStoragePermission(context)) {
            return@withContext
        }

        val roomIds = dao.getAllIds()
        val missingIds = roomIds.filter { !activeMediaStoreIds.contains(it) }

        if (missingIds.isNotEmpty()) {
            dao.deleteByIds(missingIds)
        }
    }
}
