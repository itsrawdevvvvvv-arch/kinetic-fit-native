package com.kinetic.fit.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AppState
import com.kinetic.fit.model.HeroMode
import com.kinetic.fit.ui.theme.AccentPalette
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionSpring
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun StepsScreen(
    state: AppState,
    palette: AccentPalette,
    simTime: Float,
    dialRipple: Float,
    onAddSteps: (Int) -> Unit,
    onToggleWalk: () -> Unit,
    onDragAura: (Float, Float) -> Unit
) {
    val scroll = rememberScrollState()
    val animatedSteps by animateFloatAsState(
        targetValue = state.stepCount.toFloat(),
        animationSpec = motionSpring(state.animSpeed, state.curve),
        label = "stepsSpring"
    )
    val pct = ((state.stepCount.toFloat() / state.stepGoal.coerceAtLeast(1)) * 100).roundToInt().coerceIn(0, 100)
    val km = String.format("%.1f", state.stepCount * 0.00076f)
    val kcal = (state.stepCount * 0.043f).roundToInt()
    val mins = (state.stepCount / 118f).roundToInt()

    val weekList = state.weekSteps.toMutableList().apply {
        if (size >= 7) this[6] = state.stepCount
    }
    val maxWeek = (weekList.maxOrNull() ?: state.stepGoal).coerceAtLeast(state.stepGoal)
    val avgK = String.format("%.1f", weekList.sum() / 7000f)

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
                .height(276.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (state.heroMode == HeroMode.DIAL) {
                Canvas(modifier = Modifier.size(244.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerR = size.minDimension * 0.45f
                    val totalTicks = 54
                    val progress = (animatedSteps / state.stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val activeTicks = (progress * totalTicks).roundToInt()

                    for (i in 0 until totalTicks) {
                        val angle = (i.toFloat() / totalTicks) * (2f * PI.toFloat()) - (PI.toFloat() / 2f)
                        val isActive = i < activeTicks
                        val distTip = abs(i - activeTicks)
                        var len = 22f
                        var strokeW = 3f
                        var color = Color.White.copy(alpha = 0.2f)

                        if (isActive) {
                            val wave = sin(simTime * 3.2f - i * 0.28f) * 6f
                            val tipBoost = if (distTip < 7) (7 - distTip) * 6f else 0f
                            val rippleBoost = dialRipple * (1f - distTip / 10f).coerceAtLeast(0f) * 18f
                            len = 28f + tipBoost + rippleBoost + if (state.walking) wave else wave * 0.35f
                            strokeW = if (distTip < 5) 7f else 4.6f
                            color = if (distTip < 5) Color(0xFFF5F2EB) else palette.bright
                        }

                        drawLine(
                            color = color,
                            start = Offset(cx + cos(angle) * outerR, cy + sin(angle) * outerR),
                            end = Offset(cx + cos(angle) * (outerR - len), cy + sin(angle) * (outerR - len)),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "$pct",
                            color = KineticColors.InkLight,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraLight,
                            letterSpacing = (-2).sp
                        )
                        Text(
                            text = "%",
                            color = KineticColors.InkLightMuted,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(top = 8.dp, start = 2.dp)
                        )
                    }
                    Text(
                        text = "DAILY CADENCE",
                        color = KineticColors.InkLightMuted,
                        fontSize = 10.sp,
                        letterSpacing = 1.6.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${String.format("%,d", state.stepCount)} / ${String.format("%,d", state.stepGoal)}",
                        color = palette.bright,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Box(modifier = Modifier.size(286.dp), contentAlignment = Alignment.Center) {
                    Text("LIGHT", color = KineticColors.InkLightMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.align(Alignment.TopCenter))
                    Text("ENDURANCE", color = KineticColors.InkLightMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.align(Alignment.BottomCenter))
                    Text("RECOVERY", color = KineticColors.InkLightMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.align(Alignment.CenterStart).rotate(-90f))
                    Text("POWER", color = KineticColors.InkLightMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.align(Alignment.CenterEnd).rotate(90f))

                    Canvas(
                        modifier = Modifier
                            .size(230.dp)
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val px = (change.position.x / size.width) * 2f - 1f
                                    val py = (change.position.y / size.height) * 2f - 1f
                                    val d = hypot(px, py)
                                    val maxR = 0.54f
                                    val nx = if (d > maxR) (px / d) * maxR else px
                                    val ny = if (d > maxR) (py / d) * maxR else py
                                    onDragAura(nx, ny)
                                }
                            }
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val n = 48
                        val pts = List(n) { i ->
                            val a = (i.toFloat() / n) * (2f * PI.toFloat())
                            val pull = (cos(a) * state.auraOrbX + sin(a) * state.auraOrbY) * (size.minDimension * 0.14f)
                            val wobble = sin(a * 2f + simTime * 1.1f) * 14f + cos(a * 3f - simTime * 0.85f) * 9f
                            val r = size.minDimension * 0.30f + wobble + pull
                            Offset(cx + cos(a) * r, cy + sin(a) * r)
                        }
                        val path = Path().apply {
                            for (i in 0 until n) {
                                val p0 = pts[i]
                                val p1 = pts[(i + 1) % n]
                                val mx = (p0.x + p1.x) / 2f
                                val my = (p0.y + p1.y) / 2f
                                if (i == 0) moveTo(mx, my) else quadraticTo(p0.x, p0.y, mx, my)
                            }
                            close()
                        }
                        val orbOffset = Offset(cx + state.auraOrbX * size.width * 0.34f, cy + state.auraOrbY * size.height * 0.34f)
                        drawPath(
                            path = path,
                            brush = Brush.radialGradient(
                                colors = listOf(palette.bright, palette.deep, Color(0xFF1C1A19)),
                                center = orbOffset,
                                radius = size.minDimension * 0.48f
                            )
                        )
                        drawPath(path = path, color = KineticColors.InkLight.copy(alpha = 0.72f), style = Stroke(width = 3f))
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xF0F5F2EB), Color(0x45F5F2EB), Color.Transparent),
                                center = orbOffset,
                                radius = 44f
                            ),
                            radius = 44f,
                            center = orbOffset
                        )
                        drawCircle(color = Color(0xFFF5F2EB), radius = 20f, center = orbOffset)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(KineticColors.Cream)
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (state.heroMode == HeroMode.DIAL) "Kinetic Stride" else "Effort Aura",
                color = KineticColors.InkDark,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (state.heroMode == HeroMode.DIAL) "Precision radial cadence & 7-day rhythm" else "Drag the glowing pearl to calibrate effort",
                color = KineticColors.InkDarkMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 3.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MetricTile(km, "km", "DISTANCE", Modifier.weight(1f))
                MetricTile("$kcal", "kcal", "ACTIVE BURN", Modifier.weight(1f))
                MetricTile("$mins", "min", "PACE TIME", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(KineticColors.Cream2)
                    .padding(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("7-DAY CADENCE", color = KineticColors.InkDarkMuted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Avg ${avgK}k", color = KineticColors.InkDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                val days = listOf("M", "T", "W", "T", "F", "S", "T")
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    weekList.take(7).forEachIndexed { idx, value ->
                        val frac by animateFloatAsState(
                            targetValue = (value.toFloat() / maxWeek).coerceIn(0.14f, 1f),
                            animationSpec = motionSpring(state.animSpeed, state.curve),
                            label = "dayBar$idx"
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .width(10.dp)
                                    .height(38.dp)
                                    .clip(CircleShape)
                                    .background(KineticColors.InkDark.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(frac)
                                        .clip(CircleShape)
                                        .background(if (idx == 6) palette.deep else KineticColors.InkDark)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = days[idx],
                                color = if (idx == 6) KineticColors.InkDark else KineticColors.InkDarkMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .weight(1.35f)
                        .clip(CircleShape)
                        .background(Color(0xFF1C1C1C))
                        .padding(5.dp)
                ) {
                    listOf(100 to "+100", 500 to "+500", 1000 to "+1k").forEachIndexed { i, (amt, lbl) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (i == 0) Color(0xFF383532) else Color.Transparent)
                                .clickable { onAddSteps(amt) }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(lbl, color = if (i == 0) KineticColors.InkLight else Color(0xFFA8A39B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (state.walking) palette.deep else Color(0xFF181818))
                        .clickable(onClick = onToggleWalk)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state.walking) "Walking" else "Walk",
                        color = KineticColors.InkLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(value: String, unit: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(KineticColors.InkDark.copy(alpha = 0.045f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = KineticColors.InkDark, fontSize = 21.sp, fontWeight = FontWeight.Light)
            Text(" $unit", color = KineticColors.InkDarkMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(label, color = KineticColors.InkDarkMuted, fontSize = 9.sp, letterSpacing = 0.8.sp)
    }
}
