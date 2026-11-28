package com.kinetic.fit.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import com.kinetic.fit.model.AccentThemeId
import com.kinetic.fit.model.MotionCurveId

object KineticColors {
    val BgBlack = Color(0xFF000000)
    val CardDark = Color(0xFF141416)
    val CardDark2 = Color(0xFF1E1E21)
    val CardDark3 = Color(0xFF2C2C2E)
    val White = Color(0xFFFFFFFF)
    val Muted = Color(0xFF8E8E93)
    val SubtleBorder = Color(0x14FFFFFF)
    val WaterTop = Color(0xFFBDE3E8)
    val WaterMid = Color(0xFF7CAEB7)
    val WaterDeep = Color(0xFF314F54)
}

data class AccentPalette(val accent: Color, val bright: Color, val deep: Color, val glow: Color)

fun paletteFor(id: AccentThemeId): AccentPalette = when (id) {
    AccentThemeId.MONO -> AccentPalette(Color(0xFFD1D1D6), Color(0xFFFFFFFF), Color(0xFF3A3A3C), Color(0x2BFFFFFF))
    AccentThemeId.SAGE -> AccentPalette(Color(0xFF8FB99D), Color(0xFFB6DBC2), Color(0xFF3B5946), Color(0x3D8FB99D))
    AccentThemeId.CLAY -> AccentPalette(Color(0xFFD4947A), Color(0xFFF0BBA5), Color(0xFF6E3F2E), Color(0x3DD4947A))
    AccentThemeId.GLACIER -> AccentPalette(Color(0xFF8CB7C7), Color(0xFFB9DDE8), Color(0xFF35535E), Color(0x3D8CB7C7))
}

fun <T> motionSpring(speed: Float, curve: MotionCurveId): AnimationSpec<T> {
    val s = speed.coerceIn(0.3f, 2.0f)
    return when (curve) {
        MotionCurveId.BOUNCY -> spring(Spring.DampingRatioMediumBouncy, 280f * s * s)
        MotionCurveId.SILKY -> spring(Spring.DampingRatioNoBouncy, 240f * s * s)
        MotionCurveId.SNAPPY -> spring(Spring.DampingRatioLowBouncy, 460f * s * s)
    }
}

fun <T> motionTween(baseMs: Int, speed: Float): FiniteAnimationSpec<T> {
    val dur = (baseMs / speed.coerceIn(0.3f, 2.0f)).toInt().coerceIn(80, 1400)
    return tween(durationMillis = dur, easing = FastOutSlowInEasing)
}
