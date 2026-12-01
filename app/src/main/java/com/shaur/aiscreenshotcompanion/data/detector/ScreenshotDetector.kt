package com.shaur.aiscreenshotcompanion.data.detector

import com.shaur.aiscreenshotcompanion.data.model.DetectedScreenshot

interface ScreenshotDetector {
    fun fetchScreenshots(sinceTimestampSeconds: Long = 0L, limit: Int = 0): List<DetectedScreenshot>

    fun fetchScreenshotsResult(sinceTimestampSeconds: Long = 0L, limit: Int = 0): Result<List<DetectedScreenshot>> =
        runCatching { fetchScreenshots(sinceTimestampSeconds, limit) }
}
