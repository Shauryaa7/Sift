package com.shaur.aiscreenshotcompanion.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Solid graphite canvas used behind Sift's screenshot content.
 */
@Composable
fun SiftBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier.fillMaxSize().background(GlassBgPrimary)
    ) {
        content()
    }
}

@Deprecated("Use SiftBackground")
@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) = SiftBackground(modifier, content)
