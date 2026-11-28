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
    val BgDark = Color(0xFF141414)
    val BgDarkElev = Color(0xFF1E1E1E)
    val BgDarkPill = Color(0xFF262626)
    val Cream = Color(0xFFEBE7DF)
    val Cream2 = Color(0xFFDFDAD0)
    val Cream3 = Color(0xFFD3CDC2)
    val InkDark = Color(0xFF161616)
    val InkDarkMuted = Color(0xFF6B665F)
    val InkLight = Color(0xFFF4F1EA)
    val InkLightMuted = Color(0xFF8E8982)
    val WaterTop = Color(0xFFA9D2D8)
    val WaterMid = Color(0xFF6B99A1)
    val WaterDeep = Color(0xFF314F54)
}

data class AccentPalette(
    val accent: Color,
    val bright: Color,
    val deep: Color,
    val glow: Color
)

fun paletteFor(id: AccentThemeId): AccentPalette = when (id) {
    AccentThemeId.ESPRESSO -> AccentPalette(
        accent = Color(0xFFA08276),
        bright = Color(0xFFC8AEA2),
        deep = Color(0xFF5C463E),
        glow = Color(0x52A08276)
    )
    AccentThemeId.SAGE -> AccentPalette(
        accent = Color(0xFF7E9E89),
        bright = Color(0xFFA8C4B1),
        deep = Color(0xFF455F4E),
        glow = Color(0x527E9E89)
    )
    AccentThemeId.CLAY -> AccentPalette(
        accent = Color(0xFFC68366),
        bright = Color(0xFFDFAA92),
        deep = Color(0xFF7C4732),
        glow = Color(0x52C68366)
    )
    AccentThemeId.GLACIER -> AccentPalette(
        accent = Color(0xFF7FA3B0),
        bright = Color(0xFFAAC9D4),
        deep = Color(0xFF3E5E6A),
        glow = Color(0x527FA3B0)
    )
}

fun <T> motionSpring(speed: Float, curve: MotionCurveId): AnimationSpec<T> {
    val s = speed.coerceIn(0.3f, 2.0f)
    return when (curve) {
        MotionCurveId.BOUNCY -> spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = 280f * s * s
        )
        MotionCurveId.SILKY -> spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 240f * s * s
        )
        MotionCurveId.SNAPPY -> spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = 460f * s * s
        )
    }
}

fun <T> motionTween(baseMs: Int, speed: Float): FiniteAnimationSpec<T> {
    val dur = (baseMs / speed.coerceIn(0.3f, 2.0f)).toInt().coerceIn(80, 1400)
    return tween(durationMillis = dur, easing = FastOutSlowInEasing)
}
