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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AppState
import com.kinetic.fit.ui.components.ScrollEdgeScrims
import com.kinetic.fit.ui.theme.AccentPalette
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionSpring
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HomeScreen(
    state: AppState,
    palette: AccentPalette,
    simTime: Float,
    strideShock: Float,
    onAddSteps: (Int) -> Unit,
    onToggleWalk: () -> Unit,
    onQuickStartRoutine: () -> Unit,
    onOpenWater: () -> Unit
) {
    val scroll = rememberScrollState()
    val animatedSteps by animateFloatAsState(
        targetValue = state.stepCount.toFloat(),
        animationSpec = motionSpring(state.animSpeed, state.curve),
        label = "homeSteps"
    )
    val rolled = animatedSteps.roundToInt()
    val pct = ((state.stepCount.toFloat() / state.stepGoal.coerceAtLeast(1)) * 100).roundToInt().coerceIn(0, 100)
    val km = String.format("%.1f", state.stepCount * 0.00076f)
    val kcal = (state.stepCount * 0.043f).roundToInt()
    val mins = (state.stepCount / 118f).roundToInt()

    val activeRoutine = state.routines.find { it.id == state.activeRoutineId } ?: state.routines.firstOrNull()
    val waterPct = (state.waterMl.toFloat() / state.waterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val weekList = state.weekSteps.toMutableList().apply { if (size >= 7) this[6] = state.stepCount }
    val maxWeek = (weekList.maxOrNull() ?: state.stepGoal).coerceAtLeast(state.stepGoal)
    val avgK = String.format("%.1f", weekList.sum() / 7000f)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 14.dp)
                .padding(top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Option 2 Editorial Stride Header
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text("DAILY STRIDE HORIZON", color = KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                Text(
                    text = String.format("%,d", rolled),
                    color = KineticColors.White,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-2.5).sp
                )
                Text(
                    text = "$pct% of ${String.format("%,d", state.stepGoal)} goal · $km km walked",
                    color = palette.bright,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // 100x Cooler Gaussian-Lens Vernier Horizon Tape Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF19191C), Color(0xFF101012))))
                    .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(26.dp))
                    .clickable { onAddSteps(100) }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width; val h = size.height
                    val frac = (animatedSteps / state.stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val fillW = (w * frac).coerceAtLeast(18f)

                    // Spotlight aura behind reticle
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.glow, Color.Transparent),
                            center = Offset(fillW, h * 0.52f),
                            radius = 220f
                        )
                    )

                    // Dual-harmonic kinetic cadence wave
                    val waveAmp = (if (state.walking) 13f else 6f) + strideShock * 14f
                    val fillPath = Path().apply {
                        moveTo(0f, h)
                        var x = 0f
                        while (x <= fillW) {
                            val env = 0.55f + 0.45f * sin((x / fillW.coerceAtLeast(1f)) * PI.toFloat())
                            val y = h * 0.36f + sin(x * 0.022f - simTime * 4.4f) * waveAmp * env + cos(x * 0.055f + simTime * 6.2f) * (waveAmp * 0.32f)
                            lineTo(x, y)
                            x += 10f
                        }
                        lineTo(fillW, h); close()
                    }
                    drawPath(fillPath, Brush.horizontalGradient(listOf(palette.deep.copy(alpha = 0.45f), palette.accent.copy(alpha = 0.32f))))

                    val crest = Path().apply {
                        var x = 0f
                        while (x <= fillW) {
                            val env = 0.55f + 0.45f * sin((x / fillW.coerceAtLeast(1f)) * PI.toFloat())
                            val y = h * 0.36f + sin(x * 0.022f - simTime * 4.4f) * waveAmp * env + cos(x * 0.055f + simTime * 6.2f) * (waveAmp * 0.32f)
                            if (x == 0f) moveTo(x, y) else lineTo(x, y)
                            x += 10f
                        }
                    }
                    drawPath(crest, color = palette.bright.copy(alpha = 0.85f), style = Stroke(width = 3f, cap = StrokeCap.Round))

                    // Precision Vernier Ruler with Gaussian Lens Magnification
                    val spacing = 20f
                    val scrollPx = animatedSteps * 0.22f
                    val startIdx = floor((scrollPx - w * 0.2f) / spacing).toInt()
                    val endIdx = floor((scrollPx + w * 1.2f) / spacing).toInt()
                    for (idx in startIdx..endIdx) {
                        val dx = idx * spacing - scrollPx + fillW * 0.35f
                        if (dx < -20f || dx > w + 20f) continue
                        val isMajor = ((idx % 5) + 5) % 5 == 0
                        val distRet = abs(dx - fillW)
                        val lens = exp(-(distRet * distRet) / (2f * 68f * 68f))
                        val tickH = (if (isMajor) 48f else 22f) + lens * (if (isMajor) 44f else 28f) + strideShock * lens * 14f
                        val alpha = ((if (dx <= fillW) 0.45f else 0.22f) + lens * 0.55f).coerceIn(0f, 1f)
                        drawLine(
                            color = KineticColors.White.copy(alpha = alpha),
                            start = Offset(dx, h - 16f),
                            end = Offset(dx, h - 16f - tickH),
                            strokeWidth = (if (isMajor) 3f else 1.6f) + lens * 2f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Glowing Reticle Blade + Pearl Cap
                    drawLine(Color.White, Offset(fillW, 18f), Offset(fillW, h - 14f), strokeWidth = 4.4f, cap = StrokeCap.Round)
                    drawCircle(Color.White, radius = 6.5f, center = Offset(fillW, 20f))
                }
            }

            // Today's Split Quick-Start Card
            if (activeRoutine != null) {
                val totalSets = activeRoutine.exercises.sumOf { it.sets.size }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(KineticColors.CardDark)
                        .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(28.dp))
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TODAY'S SPLIT", color = KineticColors.Muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Text("${activeRoutine.name} Day", color = KineticColors.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("${activeRoutine.exercises.size} exercises · $totalSets sets", color = KineticColors.Muted, fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KineticColors.White)
                            .clickable(onClick = onQuickStartRoutine)
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Text("▶ Start", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Dual Dark Bento Row (Hydration + Active Burn)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(KineticColors.CardDark)
                        .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(26.dp))
                        .clickable(onClick = onOpenWater)
                        .padding(16.dp)
                ) {
                    Text("HYDRATION", color = KineticColors.Muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(String.format("%,d", state.waterMl), color = KineticColors.White, fontSize = 24.sp, fontWeight = FontWeight.Light)
                        Text(" ml", color = KineticColors.WaterTop, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f))) {
                        Box(modifier = Modifier.fillMaxWidth(waterPct).fillMaxHeight().clip(CircleShape).background(KineticColors.WaterTop))
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(KineticColors.CardDark)
                        .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(26.dp))
                        .padding(16.dp)
                ) {
                    Text("ACTIVE BURN", color = KineticColors.Muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$kcal", color = KineticColors.White, fontSize = 24.sp, fontWeight = FontWeight.Light)
                        Text(" kcal", color = palette.bright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$mins min active", color = KineticColors.Muted, fontSize = 11.sp)
                }
            }

            // 7-Day Cadence + Step Burst Controls Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(KineticColors.CardDark)
                    .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(28.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(KineticColors.CardDark2).padding(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("7-DAY CADENCE", color = KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("Avg ${avgK}k", color = KineticColors.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val days = listOf("M", "T", "W", "T", "F", "S", "T")
                    Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                        weekList.take(7).forEachIndexed { idx, v ->
                            val f by animateFloatAsState((v.toFloat() / maxWeek).coerceIn(0.14f, 1f), motionSpring(state.animSpeed, state.curve), label = "w$idx")
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(modifier = Modifier.width(10.dp).height(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.BottomCenter) {
                                    Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(f).clip(CircleShape).background(if (idx == 6) KineticColors.White else KineticColors.Muted))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(days[idx], color = if (idx == 6) KineticColors.White else KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.weight(1.35f).clip(CircleShape).background(KineticColors.CardDark2).padding(5.dp)
                    ) {
                        listOf(100 to "+100", 500 to "+500", 1000 to "+1k").forEachIndexed { i, (amt, lbl) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (i == 0) KineticColors.CardDark3 else Color.Transparent)
                                    .clickable { onAddSteps(amt) }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, color = if (i == 0) KineticColors.White else KineticColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (state.walking) KineticColors.CardDark3 else KineticColors.White)
                            .clickable(onClick = onToggleWalk)
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (state.walking) "Walking" else "Walk", color = if (state.walking) KineticColors.White else Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        ScrollEdgeScrims(showTop = scroll.value > 12, showBottom = scroll.value < scroll.maxValue - 12)
    }
}
