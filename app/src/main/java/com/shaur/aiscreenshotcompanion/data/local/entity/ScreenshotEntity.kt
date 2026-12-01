package com.shaur.aiscreenshotcompanion.data.local.entity

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.PrimaryKey

@Entity(tableName = "screenshots")
data class ScreenshotEntity(
    @PrimaryKey
    val mediaStoreId: Long,
    val uri: String,
    val fileName: String,
    val dateAdded: Long,
    val dateModified: Long = 0L,
    val width: Int,
    val height: Int,
    val size: Long,
    val mimeType: String,
    @ColumnInfo(defaultValue = "0") val isFavorite: Boolean = false,

    // OCR fields
    val ocrText: String? = null,
    val ocrStatus: String = "PENDING", // PENDING, PROCESSING, COMPLETED, FAILED
    val ocrProcessedAt: Long? = null,
    val ocrError: String? = null,

    // Future readiness fields for later AI phases
    val aiTitle: String? = null,
    val aiSummary: String? = null,
    val category: String? = null,
    val tags: String? = null,
    val processingStatus: String = "PENDING",
    val processingError: String? = null,
    val aiProvider: String? = null,
    val aiModel: String? = null
)
