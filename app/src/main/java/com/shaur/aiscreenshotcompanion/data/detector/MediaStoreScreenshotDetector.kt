package com.shaur.aiscreenshotcompanion.data.detector

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import com.shaur.aiscreenshotcompanion.data.model.DetectedScreenshot
import com.shaur.aiscreenshotcompanion.data.model.resolveDateAddedSeconds

class MediaStoreScreenshotDetector(private val context: Context) : ScreenshotDetector {

    override fun fetchScreenshots(sinceTimestampSeconds: Long, limit: Int): List<DetectedScreenshot> =
        fetchScreenshotsResult(sinceTimestampSeconds, limit).getOrElse { error ->
            error.printStackTrace()
            emptyList()
        }

    override fun fetchScreenshotsResult(sinceTimestampSeconds: Long, limit: Int): Result<List<DetectedScreenshot>> =
        runCatching { queryScreenshots(sinceTimestampSeconds, limit) }

    private fun queryScreenshots(sinceTimestampSeconds: Long, limit: Int): List<DetectedScreenshot> {
        val screenshots = mutableListOf<DetectedScreenshot>()
        val observedAtSeconds = System.currentTimeMillis() / 1_000L
        val dateAdded = MediaStore.Images.Media.DATE_ADDED
        val dateTaken = MediaStore.Images.Media.DATE_TAKEN
        val dateModified = MediaStore.Images.Media.DATE_MODIFIED
        val effectiveDateExpression =
            "CASE WHEN $dateAdded > 0 THEN $dateAdded " +
                "WHEN $dateTaken >= 1000 THEN $dateTaken / 1000 " +
                "WHEN $dateModified > 0 THEN $dateModified ELSE 0 END"
        val sortOrder = "$effectiveDateExpression DESC"

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            dateAdded,
            dateTaken,
            dateModified,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.MIME_TYPE,
            MediaStore.Images.Media.RELATIVE_PATH,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        )

        val selection = if (sinceTimestampSeconds > 0) {
            "(${MediaStore.Images.Media.IS_PENDING} = 0) AND ($effectiveDateExpression > ?)"
        } else {
            "(${MediaStore.Images.Media.IS_PENDING} = 0)"
        }

        val selectionArgs = if (sinceTimestampSeconds > 0) {
            arrayOf(sinceTimestampSeconds.toString())
        } else {
            null
        }

        val cursor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val queryArgs = Bundle().apply {
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    if (selectionArgs != null) {
                        putStringArray(ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS, selectionArgs)
                    }
                    putString(ContentResolver.QUERY_ARG_SQL_SORT_ORDER, sortOrder)
                    if (limit > 0) putInt(ContentResolver.QUERY_ARG_LIMIT, limit)
                }
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    queryArgs,
                    null
                )
            } else {
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
                )
        } ?: error("MediaStore did not return a screenshot query cursor")

        cursor.use { c ->
                val idColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val dateColumn = c.getColumnIndexOrThrow(dateAdded)
                val dateTakenColumn = c.getColumnIndexOrThrow(dateTaken)
                val dateModifiedColumn = c.getColumnIndexOrThrow(dateModified)
                val widthColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val sizeColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val mimeColumn = c.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val relativePathColumn = c.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
                val bucketColumn = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)

                while (c.moveToNext()) {
                    val id = c.getLong(idColumn)
                    val fileName = c.getString(nameColumn) ?: "Unknown"
                    val dateAddedSeconds = resolveDateAddedSeconds(
                        dateAddedSeconds = c.getLong(dateColumn),
                        dateTakenMillis = c.getLong(dateTakenColumn),
                        dateModifiedSeconds = c.getLong(dateModifiedColumn),
                        fallbackSeconds = observedAtSeconds
                    )
                    val width = c.getInt(widthColumn)
                    val height = c.getInt(heightColumn)
                    val size = c.getLong(sizeColumn)
                    val mimeType = c.getString(mimeColumn) ?: "image/png"
                    val relativePath = if (relativePathColumn != -1) c.getString(relativePathColumn)?.lowercase() ?: "" else ""
                    val bucketName = if (bucketColumn != -1) c.getString(bucketColumn)?.lowercase() ?: "" else ""

                    val screenshotTerms = listOf(
                        "screenshot", "screen_shot", "screen-shot", "screencap",
                        "screen capture", "scrn_", "截屏", "スクリーンショット",
                        "captura de pantalla", "captura_de_pantalla"
                    )
                    val isScreenshot = screenshotTerms.any(relativePath::contains) ||
                            screenshotTerms.any(bucketName::contains)

                    if (isScreenshot && mimeType.startsWith("image/")) {
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            id
                        )
                        screenshots.add(
                            DetectedScreenshot(
                                id = id,
                                uri = contentUri,
                                fileName = fileName,
                                dateAdded = dateAddedSeconds,
                                width = width,
                                height = height,
                                size = size,
                                mimeType = mimeType
                            )
                        )
                    }
                }
        }

        val sortedList = screenshots.distinctBy { it.id }.sortedByDescending { it.dateAdded }
        return if (limit > 0) sortedList.take(limit) else sortedList
    }
}
