package com.shaur.aiscreenshotcompanion.data.model

import android.net.Uri

data class DetectedScreenshot(
    val id: Long,
    val uri: Uri,
    val fileName: String,
    val dateAdded: Long,
    val width: Int,
    val height: Int,
    val size: Long,
    val mimeType: String
)
