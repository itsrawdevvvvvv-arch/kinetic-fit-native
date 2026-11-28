package com.kinetic.fit.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AppState
import com.kinetic.fit.ui.components.JellySwitch
import com.kinetic.fit.ui.components.ScrollEdgeScrims
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionSpring
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WaterScreen(
    state: AppState,
    simTime: Float,
    sloshEnergy: Float,
    bottleTiltDeg: Float,
    pourStreamTimer: Float,
    onPour: (Int) -> Unit,
    onSloshDrag: (Float) -> Unit,
    onUndo: () -> Unit,
    onToggleReminder: () -> Unit,
    onSetInterval: (Int) -> Unit,
    onPreviewPing: () -> Unit
) {
    val scroll = rememberScrollState()
    val targetLevel = (state.waterMl.toFloat() / state.waterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val waterLevel by animateFloatAsState(targetLevel, motionSpring(state.animSpeed, state.curve), label = "wL")
    val pct = (targetLevel * 100).roundToInt()
    val rem = (state.waterGoal - state.waterMl).coerceAtLeast(0)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(bottom = 112.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(282.dp).padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(modifier = Modifier.align(Alignment.CenterStart), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HudStat(String.format("%,d", state.waterMl), "ML LOGGED")
                    HudStat("$pct%", "HYDRATED")
                }

                Canvas(
                    modifier = Modifier
                        .size(width = 216.dp, height = 264.dp)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                onSloshDrag(dragAmount)
                            }
                        }
                        .clickable { onPour(250) }
                ) {
                    val w = size.width; val h = size.height
                    rotate(degrees = bottleTiltDeg.coerceIn(-5f, 5f)) {
                        // Ambient aqua glow
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0x2E9BC4C9), Color.Transparent), Offset(w * 0.5f, h * 0.62f), w * 0.55f),
                            radius = w * 0.55f,
                            center = Offset(w * 0.5f, h * 0.62f)
                        )

                        val bottlePath = Path().apply {
                            moveTo(w * 0.40f, h * 0.11f); lineTo(w * 0.60f, h * 0.11f)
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
                        drawPath(bottlePath, color = Color.White.copy(alpha = 0.045f))

                        val bottomY = h * 0.94f; val topY = h * 0.24f
                        val surfaceY = bottomY - waterLevel * (bottomY - topY)
                        val amp = 6f + sloshEnergy * 14f

                        clipPath(bottlePath) {
                            if (pourStreamTimer > 0.02f) {
                                val sw = 12f * pourStreamTimer.coerceAtMost(1f)
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(Color(0xEBECFAFC), Color(0x709BC4C9))),
                                    topLeft = Offset(w * 0.5f - sw / 2f, h * 0.11f),
                                    size = Size(sw, (surfaceY - h * 0.10f).coerceAtLeast(10f)),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                            }

                            val backWave = Path().apply {
                                moveTo(0f, h)
                                var x = 0f
                                while (x <= w) { lineTo(x, surfaceY + sin(x * 0.032f - simTime * 2.8f) * (amp * 0.82f) - 3f); x += 8f }
                                lineTo(w, h); close()
                            }
                            drawPath(backWave, color = Color(0x8E3A626A))

                            val frontWave = Path().apply {
                                moveTo(0f, h)
                                var x = 0f
                                while (x <= w) { lineTo(x, surfaceY + sin(x * 0.038f + simTime * 3.8f) * amp); x += 8f }
                                lineTo(w, h); close()
                            }
                            drawPath(
                                frontWave,
                                Brush.verticalGradient(listOf(KineticColors.WaterTop, KineticColors.WaterMid, KineticColors.WaterDeep, Color(0xFF1E383D)), surfaceY, bottomY)
                            )

                            // Underwater caustic light shafts
                            for (r in 0..2) {
                                val rx = w * (0.34f + r * 0.16f) + sin(simTime * 1.4f + r * 2f) * 14f
                                val ray = Path().apply {
                                    moveTo(rx - 10f, surfaceY); lineTo(rx + 10f, surfaceY)
                                    lineTo(rx + 28f, bottomY); lineTo(rx - 2f, bottomY); close()
                                }
                                drawPath(ray, Brush.verticalGradient(listOf(Color(0x28D2F5FA), Color.Transparent), surfaceY, bottomY))
                            }

                            // Meniscus highlight
                            val men = Path().apply {
                                var x = 0f
                                while (x <= w) {
                                    val y = surfaceY + sin(x * 0.038f + simTime * 3.8f) * amp
                                    if (x == 0f) moveTo(x, y) else lineTo(x, y)
                                    x += 8f
                                }
                            }
                            drawPath(men, Color(0xD9F4FCFF), style = Stroke(3.2f, cap = StrokeCap.Round))

                            // Rising carbonated bubbles
                            for (b in 0..7) {
                                val phase = ((simTime * 0.52f + b * 0.17f) % 1f)
                                val by = bottomY - phase * (bottomY - surfaceY).coerceAtLeast(10f)
                                if (by > surfaceY + 8f) {
                                    val bx = w * (0.30f + (b % 5) * 0.10f) + sin(simTime * 3.4f + b) * 6f
                                    drawCircle(Color(0xB3F0FCFF), 3f + (b % 3) * 1.5f, Offset(bx, by), style = Stroke(1.3f))
                                }
                            }
                        }

                        drawPath(bottlePath, Color.White.copy(alpha = 0.36f), style = Stroke(3.4f))
                        drawRoundRect(Color(0xFF2B2826), Offset(w * 0.38f, h * 0.04f), Size(w * 0.24f, h * 0.07f), CornerRadius(10f, 10f))
                        drawLine(Color.White.copy(alpha = 0.16f), Offset(w * 0.28f, h * 0.40f), Offset(w * 0.28f, h * 0.84f), strokeWidth = 5.5f, cap = StrokeCap.Round)
                        for (i in 1..4) {
                            val ty = bottomY - (i / 5f) * (bottomY - topY)
                            val sub = ty >= surfaceY
                            drawLine(if (sub) Color(0xD9E1F8FC) else Color.White.copy(alpha = 0.28f), Offset(w * 0.69f, ty), Offset(w * 0.75f, ty), strokeWidth = if (sub) 2.6f else 2f, cap = StrokeCap.Round)
                        }
                    }
                }

                Column(modifier = Modifier.align(Alignment.CenterEnd), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HudStat(String.format("%,d", state.waterGoal), "ML TARGET")
                    HudStat(String.format("%,d", rem), "REMAINING")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(KineticColors.CardDark)
                    .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(30.dp))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Hydration Carafe", color = KineticColors.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Tap bottle to pour · swipe to slosh", color = KineticColors.Muted, fontSize = 12.5.sp, modifier = Modifier.padding(top = 3.dp))
                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(Triple(150, "+150 ml", "SIP"), Triple(250, "+250 ml", "GLASS"), Triple(500, "+500 ml", "FLASK")).forEach { (amt, title, sub) ->
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(KineticColors.CardDark2).border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(18.dp)).clickable { onPour(amt) }.padding(vertical = 13.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(title, color = KineticColors.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(sub, color = KineticColors.Muted, fontSize = 9.5.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(KineticColors.CardDark2).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Smart Drink Reminder", color = KineticColors.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(if (state.waterReminderOn) "Next pill ping in ${state.waterReminderMins} min" else "Reminders paused", color = KineticColors.Muted, fontSize = 11.sp)
                        }
                        JellySwitch(state.waterReminderOn, state.animSpeed, state.curve, onToggleReminder)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(30, 45, 60, 90).forEach { mins ->
                            val active = state.waterReminderMins == mins
                            Box(
                                modifier = Modifier.weight(1f).clip(CircleShape).background(if (active) KineticColors.White else KineticColors.CardDark3).clickable { onSetInterval(mins) }.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) { Text("${mins}m", color = if (active) Color.Black else KineticColors.Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier.weight(1.4f).clip(RoundedCornerShape(14.dp)).border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp)).clickable(onClick = onPreviewPing).padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("Preview Dynamic Pill Ping", color = KineticColors.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                        Box(
                            modifier = Modifier.weight(0.6f).clip(RoundedCornerShape(14.dp)).border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp)).clickable(onClick = onUndo).padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("Undo", color = KineticColors.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }

        ScrollEdgeScrims(showTop = scroll.value > 12, showBottom = scroll.value < scroll.maxValue - 12)
    }
}

@Composable
private fun HudStat(value: String, label: String) {
    Column {
        Text(value, color = KineticColors.White, fontSize = 19.sp, fontWeight = FontWeight.Light)
        Text(label, color = KineticColors.Muted, fontSize = 8.5.sp, letterSpacing = 1.2.sp)
    }
}
