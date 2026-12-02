package com.example.recipepractice.core.di.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppColors {
    val Primary = Color(0xFFFF7043)
    val PrimaryLight = Color(0xFFFFAB91)
    val PrimaryDark = Color(0xFFE64A19)
    val PrimarySoft = Color(0xFFFFE9E2)

    val Background = Color(0xFFF5F5F5)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceVariant = Color(0xFFEEEEEE)

    val TextPrimary = Color(0xFF212121)
    val TextSecondary = Color(0xFF757575)
    val TextOnDark = Color(0xFFFFFFFF)
    val Divider = Color(0xFFE0E0E0)

    val Favorite = Color(0xFFE53935)
    val Error = Color(0xFFD32F2F)
    val Success = Color(0xFF43A047)

    val ScrimDark = Color(0xB3000000)
    val ScrimMedium = Color(0x80000000)
    val ScrimLight = Color(0x40000000)
    val Transparent = Color(0x00000000)
    val Shadow = Color(0x22000000)
    val Black = Color(0xFF000000)

    val ShimmerBase = Color(0xFFE0E0E0)
    val ShimmerHighlight = Color(0xFFF5F5F5)

    val HeaderGradient: Brush
        get() = Brush.linearGradient(listOf(Primary, PrimaryLight))

    val ImageBottomScrim: Brush
        get() = Brush.verticalGradient(listOf(Transparent, ScrimDark))

    val HeaderImageScrim: Brush
        get() = Brush.verticalGradient(listOf(ScrimMedium, Transparent, ScrimDark))
}