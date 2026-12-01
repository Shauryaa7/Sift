package com.shaur.aiscreenshotcompanion.ui.theme

import androidx.compose.ui.graphics.Color

// ──────────────────────────────────────────────
//  Glassmorphism palette for Sift
// ──────────────────────────────────────────────

// Background gradient stops
val GlassBgPrimary   = Color(0xFF080C08)
val GlassBgSecondary = Color(0xFF0F1D14)
val GlassBgTertiary  = Color(0xFF0B1711)

// Radial-gradient orbs (low-alpha colour, visible through glass panes)
val GlassOrbGreen = Color(0x381B5E32)
val GlassOrbTeal  = Color(0x30115E48)

// ── Glass pane fills ──
val GlassPane         = Color(0x1AFFFFFF)   // 10 % white – standard glass
val GlassPaneElevated = Color(0x28FFFFFF)   // 16 % white – raised glass
val GlassPaneInput    = Color(0x14FFFFFF)   //  8 % white – inputs / image wells
val GlassPaneSelected = Color(0x38FFFFFF)   // 22 % white – pressed / selected

// ── Glass borders ──
val GlassBorder       = Color(0x30FFFFFF)   // 19 % white
val GlassBorderSubtle = Color(0x1AFFFFFF)   // 10 % white
val GlassBorderFocus  = Color(0x55FFFFFF)   // 33 % white

// ── Text on glass ──
val GlassOnSurface          = Color(0xFFF0F5EF)   // primary text
val GlassOnSurfaceSecondary = Color(0xB3F0F5EF)   // 70 %
val GlassOnSurfaceTertiary  = Color(0x66F0F5EF)   // 40 %

// ── Accent – vibrant green ──
val GlassAccent       = Color(0xFF4ADE80)
val GlassAccentDim    = Color(0xFF2E9E5C)
val GlassAccentFill   = Color(0x334ADE80)   // 20 % accent
val GlassAccentBorder = Color(0x664ADE80)   // 40 % accent

// ── Semantic colours ──
val GlassFavorite = Color(0xFFF472B6)
val GlassError    = Color(0xFFEF4444)
val GlassWarning  = Color(0xFFFBBF24)

// ── Sheets & dialogs (high-opacity dark, still slightly translucent) ──
val GlassSheetSurface = Color(0xE0131B13)

// ──────────────────────────────────────────────
//  Backward-compatible aliases
//  (kept so non-UI code and other modules still compile)
// ──────────────────────────────────────────────
val SiftBgCream         = GlassBgPrimary
val SiftBgMint          = GlassBgSecondary
val SiftSurface         = GlassPane
val SiftSurfaceRaised   = GlassPaneElevated
val SiftGlassSurface    = GlassPane
val SiftOutline         = GlassBorder
val SiftMutedOlive      = GlassOnSurfaceTertiary
val SiftDeepSage        = GlassAccentDim
val SiftForestGreen     = GlassAccent
val SiftDarkCharcoal    = GlassOnSurface
val SiftOnSurfaceMuted  = GlassOnSurfaceSecondary
val SiftViewerBg        = GlassBgPrimary
val SiftViewerSurface   = GlassPane
val SiftViewerOutline   = GlassBorder
val SiftFrostedSurface  = GlassPane
val SiftBackgroundCream = GlassBgPrimary
val SiftBackgroundMint  = GlassBgSecondary
val SiftSurfaceWhite    = GlassPane
val SiftPrimaryText     = GlassOnSurface
val SiftSecondaryText   = GlassOnSurfaceSecondary
val SiftAccentLime      = GlassAccent
