package com.shaur.aiscreenshotcompanion.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Full-screen dark gradient background with radial colour orbs.
 * Place this as the root composable of any screen that needs the
 * glassmorphism backdrop — translucent surfaces on top of this
 * gradient create the "frosted glass" illusion.
 */
@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier
            .fillMaxSize()
            .drawBehind {
                /* ── base vertical gradient ── */
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassBgPrimary,
                            GlassBgSecondary,
                            GlassBgTertiary,
                            GlassBgPrimary
                        )
                    )
                )

                /* ── green orb · top-right ── */
                val greenCenter = Offset(size.width * 0.82f, size.height * 0.08f)
                val greenRadius = size.width * 0.75f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlassOrbGreen, Color.Transparent),
                        center = greenCenter,
                        radius = greenRadius
                    ),
                    radius = greenRadius,
                    center = greenCenter
                )

                /* ── teal orb · bottom-left ── */
                val tealCenter = Offset(size.width * 0.18f, size.height * 0.88f)
                val tealRadius = size.width * 0.6f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlassOrbTeal, Color.Transparent),
                        center = tealCenter,
                        radius = tealRadius
                    ),
                    radius = tealRadius,
                    center = tealCenter
                )
            }
    ) {
        content()
    }
}
