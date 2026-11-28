package com.kinetic.fit.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AppState
import com.kinetic.fit.ui.components.JellySwitch
import com.kinetic.fit.ui.theme.AccentPalette
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionSpring
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WaterScreen(
    state: AppState,
    palette: AccentPalette,
    simTime: Float,
    sloshEnergy: Float,
    pourStreamTimer: Float,
    onPour: (Int) -> Unit,
    onUndo: () -> Unit,
    onToggleReminder: () -> Unit,
    onSetInterval: (Int) -> Unit,
    onPreviewPing: () -> Unit
) {
    val scroll = rememberScrollState()
    val targetLevel = (state.waterMl.toFloat() / state.waterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val waterLevel by animateFloatAsState(
        targetValue = targetLevel,
        animationSpec = motionSpring(state.animSpeed, state.curve),
        label = "waterLvl"
    )
    val pct = (targetLevel * 100).roundToInt()
    val rem = (state.waterGoal - state.waterMl).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(274.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HudStat(String.format("%,d", state.waterMl), "ML LOGGED")
                HudStat("$pct%", "HYDRATED")
            }

            Canvas(
                modifier = Modifier
                    .size(width = 210.dp, height = 258.dp)
                    .clickable { onPour(250) }
            ) {
                val w = size.width
                val h = size.height
                val bottlePath = Path().apply {
                    moveTo(w * 0.40f, h * 0.11f)
                    lineTo(w * 0.60f, h * 0.11f)
                    quadraticTo(w * 0.62f, h * 0.21f, w * 0.72f, h * 0.29f)
                    quadraticTo(w * 0.78f, h * 0.34f, w * 0.78f, h * 0.41f)
                    lineTo(w * 0.78f, h * 0.85f)
                    quadraticTo(w * 0.78f, h * 0.94f, w * 0.65f, h * 0.94f)
                    lineTo(w * 0.35f, h * 0.94f)
                    quadraticTo(w * 0.22f, h * 0.94f, w * 0.22f, h * 0.85f)
                    lineTo(w * 0.22f, h * 0.41f)
                    quadraticTo(w * 0.22f, h * 0.34f, w * 0.28f, h * 0.29f)
                    quadraticTo(w * 0.38f, h * 0.21f, w * 0.40f, h * 0.11f)
                    close()
                }

                drawPath(bottlePath, color = Color.White.copy(alpha = 0.04f))

                val bottomY = h * 0.94f
                val topY = h * 0.24f
                val surfaceY = bottomY - waterLevel * (bottomY - topY)
                val amp = 7f + sloshEnergy * 11f

                clipPath(bottlePath) {
                    if (pourStreamTimer > 0.02f) {
                        val sw = 10f * pourStreamTimer
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(Color(0xDDD2ECF0), Color(0x669BC4C9))),
                            topLeft = Offset(w * 0.5f - sw / 2f, h * 0.11f),
                            size = Size(sw, (surfaceY - h * 0.11f).coerceAtLeast(10f)),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }

                    val backWave = Path().apply {
                        moveTo(0f, h)
                        var x = 0f
                        while (x <= w) {
                            lineTo(x, surfaceY + sin(x * 0.032f - simTime * 2.8f) * (amp * 0.8f))
                            x += 8f
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(backWave, color = Color(0x8C4A7278))

                    val frontWave = Path().apply {
                        moveTo(0f, h)
                        var x = 0f
                        while (x <= w) {
                            lineTo(x, surfaceY + sin(x * 0.038f + simTime * 3.6f) * amp)
                            x += 8f
                        }
                        lineTo(w, h)
                        close()
                    }
                    drawPath(
                        frontWave,
                        brush = Brush.verticalGradient(
                            listOf(KineticColors.WaterTop, KineticColors.WaterMid, KineticColors.WaterDeep),
                            startY = surfaceY,
                            endY = bottomY
                        )
                    )

                    for (b in 0..5) {
                        val phase = ((simTime * 0.55f + b * 0.19f) % 1f)
                        val by = bottomY - phase * (bottomY - surfaceY).coerceAtLeast(10f)
                        if (by > surfaceY + 8f) {
                            val bx = w * (0.34f + (b % 4) * 0.11f) + sin(simTime * 3f + b) * 6f
                            drawCircle(Color(0x99F0FAFC), radius = 3.5f + (b % 3) * 1.6f, center = Offset(bx, by))
                        }
                    }
                }

                drawPath(bottlePath, color = KineticColors.InkLight.copy(alpha = 0.34f), style = Stroke(width = 3.2f))
                drawRoundRect(
                    color = Color(0xFF2B2826),
                    topLeft = Offset(w * 0.38f, h * 0.04f),
                    size = Size(w * 0.24f, h * 0.07f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(w * 0.28f, h * 0.40f),
                    end = Offset(w * 0.28f, h * 0.84f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
                for (i in 1..4) {
                    val ty = bottomY - (i / 5f) * (bottomY - topY)
                    drawLine(
                        color = KineticColors.InkLight.copy(alpha = 0.38f),
                        start = Offset(w * 0.69f, ty),
                        end = Offset(w * 0.75f, ty),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HudStat(String.format("%,d", state.waterGoal), "ML TARGET")
                HudStat(String.format("%,d", rem), "REMAINING")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(KineticColors.Cream)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Hydration Carafe", color = KineticColors.InkDark, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            Text("Tap the bottle or choose a pour volume", color = KineticColors.InkDarkMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp))
            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(Triple(150, "+150 ml", "SIP"), Triple(250, "+250 ml", "GLASS"), Triple(500, "+500 ml", "FLASK")).forEach { (amt, title, sub) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF1B1B1B))
                            .clickable { onPour(amt) }
                            .padding(vertical = 13.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(title, color = KineticColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(sub, color = KineticColors.InkLightMuted, fontSize = 9.5.sp, letterSpacing = 0.8.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(KineticColors.Cream2)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Smart Drink Reminder", color = KineticColors.InkDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (state.waterReminderOn) "Next pill ping in ${state.waterReminderMins} min" else "Reminders paused",
                            color = KineticColors.InkDarkMuted,
                            fontSize = 11.sp
                        )
                    }
                    JellySwitch(state.waterReminderOn, palette, state.animSpeed, state.curve, onToggleReminder)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(30, 45, 60, 90).forEach { mins ->
                        val active = state.waterReminderMins == mins
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) KineticColors.InkDark else KineticColors.InkDark.copy(alpha = 0.08f))
                                .clickable { onSetInterval(mins) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${mins}m", color = if (active) KineticColors.InkLight else KineticColors.InkDarkMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, KineticColors.InkDark.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onPreviewPing)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Preview Dynamic Pill Ping", color = KineticColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.6f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, KineticColors.InkDark.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onUndo)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Undo", color = KineticColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HudStat(value: String, label: String) {
    Column {
        Text(value, color = KineticColors.InkLight, fontSize = 19.sp, fontWeight = FontWeight.Light)
        Text(label, color = KineticColors.InkLightMuted, fontSize = 8.5.sp, letterSpacing = 1.2.sp)
    }
}
