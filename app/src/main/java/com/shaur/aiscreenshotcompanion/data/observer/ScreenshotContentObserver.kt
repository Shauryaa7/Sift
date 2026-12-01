package com.shaur.aiscreenshotcompanion.data.observer

import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper

class ScreenshotContentObserver(
    private val handler: Handler = Handler(Looper.getMainLooper()),
    private val onChangeDetected: () -> Unit
) : ContentObserver(handler) {

    private val refreshRunnable = Runnable { onChangeDetected() }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        handler.removeCallbacks(refreshRunnable)
        handler.postDelayed(refreshRunnable, 500L)
    }
}
