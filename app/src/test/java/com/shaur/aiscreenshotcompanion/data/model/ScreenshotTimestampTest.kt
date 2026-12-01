package com.shaur.aiscreenshotcompanion.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenshotTimestampTest {
    @Test
    fun validDateAddedTakesPrecedence() {
        assertEquals(
            1_700_000_000L,
            resolveDateAddedSeconds(
                dateAddedSeconds = 1_700_000_000L,
                dateTakenMillis = 1_600_000_000_000L,
                dateModifiedSeconds = 1_500_000_000L,
                fallbackSeconds = 1_400_000_000L
            )
        )
    }

    @Test
    fun captureTimeRepairsMissingDateAdded() {
        assertEquals(
            1_600_000_000L,
            resolveDateAddedSeconds(
                dateAddedSeconds = 0L,
                dateTakenMillis = 1_600_000_000_000L,
                dateModifiedSeconds = 1_500_000_000L,
                fallbackSeconds = 1_400_000_000L
            )
        )
    }

    @Test
    fun modifiedTimeRepairsMissingAddedAndCaptureTimes() {
        assertEquals(
            1_500_000_000L,
            resolveDateAddedSeconds(
                dateAddedSeconds = 0L,
                dateTakenMillis = 0L,
                dateModifiedSeconds = 1_500_000_000L,
                fallbackSeconds = 1_400_000_000L
            )
        )
    }

    @Test
    fun unusableCaptureTimeFallsBackToModifiedTime() {
        assertEquals(
            1_500_000_000L,
            resolveDateAddedSeconds(
                dateAddedSeconds = 0L,
                dateTakenMillis = 999L,
                dateModifiedSeconds = 1_500_000_000L,
                fallbackSeconds = 1_400_000_000L
            )
        )
    }

    @Test
    fun observedTimeRepairsRowsWithoutMediaStoreTimestamps() {
        assertEquals(
            1_700_000_000L,
            resolveDateAddedSeconds(
                dateAddedSeconds = 0L,
                dateTakenMillis = 0L,
                dateModifiedSeconds = 0L,
                fallbackSeconds = 1_700_000_000L
            )
        )
    }
}
