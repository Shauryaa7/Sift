package com.shaur.aiscreenshotcompanion.data.model

/** Resolves MediaStore timestamps to epoch seconds without allowing an unknown date to become 1970. */
internal fun resolveDateAddedSeconds(
    dateAddedSeconds: Long,
    dateTakenMillis: Long,
    dateModifiedSeconds: Long,
    fallbackSeconds: Long
): Long = when {
    dateAddedSeconds > 0L -> dateAddedSeconds
    dateTakenMillis / 1_000L > 0L -> dateTakenMillis / 1_000L
    dateModifiedSeconds > 0L -> dateModifiedSeconds
    else -> fallbackSeconds
}
