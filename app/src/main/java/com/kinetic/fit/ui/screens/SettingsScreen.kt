package com.kinetic.fit.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AccentThemeId
import com.kinetic.fit.model.AppState
import com.kinetic.fit.model.MotionCurveId
import com.kinetic.fit.ui.components.JellySwitch
import com.kinetic.fit.ui.components.ScrollEdgeScrims
import com.kinetic.fit.ui.theme.AccentPalette
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.paletteFor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SettingsScreen(
    state: AppState,
    palette: AccentPalette,
    profileBitmap: Bitmap?,
    simTime: Float,
    onPickPhoto: () -> Unit,
    onUpdateName: (String) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetCurve: (MotionCurveId) -> Unit,
    onSetTheme: (AccentThemeId) -> Unit,
    onAdjustStepGoal: (Int) -> Unit,
    onAdjustWaterGoal: (Int) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptic: () -> Unit,
    onToggleUnit: () -> Unit
) {
    val scroll = rememberScrollState()
    val displayName = state.profileName.ifBlank { "rawdev" }
    val speedTag = when {
        state.animSpeed < 0.65f -> "Zen"
        state.animSpeed > 1.45f -> "Hyper"
        state.animSpeed > 1.15f -> "Crisp"
        else -> "Fluid"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 14.dp)
                .padding(top = 6.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Exact Reference Profile ID Card (268219.jpg)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF0D0D0F))
                    .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(28.dp))
            ) {
                // Dotted grid backdrop
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 14.dp.toPx()
                    var y = step
                    while (y < size.height) {
                        var x = step
                        while (x < size.width) {
                            drawCircle(Color.White.copy(alpha = 0.055f), 1.1.dp.toPx(), Offset(x, y))
                            x += step
                        }
                        y += step
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Hey, $displayName!", color = KineticColors.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(modifier = Modifier.height(14.dp))

                    // ID Card Body + Right Vertical Marquee Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(156.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF232325))
                            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 18.dp, end = 12.dp, top = 15.dp, bottom = 15.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("PROFILE  USR#50841819894  ✎", color = Color(0xFFC7C7CC), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(Color(0xFF6EC6E6), Color(0xFF3E7AA6))))
                                        .clickable(onClick = onPickPhoto),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (profileBitmap != null) {
                                        Image(profileBitmap.asImageBitmap(), "Profile", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    } else {
                                        Text(displayName.first().uppercase(), color = KineticColors.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }

                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("ID CARD OF", color = KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                                    BasicTextField(
                                        value = state.profileName,
                                        onValueChange = onUpdateName,
                                        singleLine = true,
                                        textStyle = TextStyle(color = KineticColors.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold),
                                        cursorBrush = SolidColor(KineticColors.White)
                                    )
                                    Text("joined at Nov 28, 2026", color = Color(0xFFB5B5BA), fontSize = 11.sp)
                                }
                            }
                        }

                        // Vertical Strip on Right Edge
                        Box(
                            modifier = Modifier.width(36.dp).fillMaxHeight().background(Color(0xFF141416)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${displayName}'s CARD • ${displayName}'s CARD",
                                color = KineticColors.Muted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp,
                                maxLines = 1,
                                modifier = Modifier.rotate(90f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "swipe down here!!",
                        color = Color(0xFF555558),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }

            // Global Animation Speed Controller
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(KineticColors.CardDark)
                    .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(28.dp))
                    .padding(18.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("MOTION ENGINE", color = KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                        Text("Global Animation Speed", color = KineticColors.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.clip(CircleShape).background(KineticColors.White).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("${String.format("%.1f", state.animSpeed)}× $speedTag", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))

                Box(modifier = Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF0A0A0C))) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val midY = size.height / 2f
                        val wave = Path().apply {
                            var x = 0f
                            while (x <= size.width) {
                                val env = sin((x / size.width) * PI.toFloat())
                                val y = midY + sin(x * 0.028f - simTime * 4.2f) * 14f * env
                                if (x == 0f) moveTo(x, y) else lineTo(x, y)
                                x += 6f
                            }
                        }
                        drawPath(wave, palette.bright, style = Stroke(3f, cap = StrokeCap.Round))
                        val orbX = size.width * 0.12f + ((sin(simTime * 2.4f) + 1f) / 2f) * (size.width * 0.76f)
                        drawCircle(KineticColors.White, 9f, Offset(orbX, midY))
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))

                val norm = ((state.animSpeed - 0.3f) / 1.7f).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(KineticColors.CardDark2)
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                val n = ((pos.x - 24f) / (size.width - 48f)).coerceIn(0f, 1f)
                                onSetSpeed(((0.3f + n * 1.7f) * 10f).roundToInt() / 10f)
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val n = ((change.position.x - 24f) / (size.width - 48f)).coerceIn(0f, 1f)
                                onSetSpeed(((0.3f + n * 1.7f) * 10f).roundToInt() / 10f)
                            }
                        }
                ) {
                    val thumbX = 28f + norm * (size.width - 56f)
                    drawRect(Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), palette.accent.copy(alpha = 0.22f))), size = Size(thumbX, size.height))
                    for (i in 0 until 25) {
                        val tx = 28f + (i / 24f) * (size.width - 56f)
                        val boost = (1f - abs((i / 24f) - norm) * 5.5f).coerceAtLeast(0f)
                        val th = (if (i % 6 == 0) 20f else 11f) + boost * 16f
                        drawLine(if (boost > 0.35f) KineticColors.White else Color.White.copy(alpha = 0.24f), Offset(tx, size.height / 2f - th / 2f), Offset(tx, size.height / 2f + th / 2f), 2.4f, StrokeCap.Round)
                    }
                    drawRoundRect(KineticColors.White, Offset(thumbX - 17f, size.height / 2f - 19f), Size(34f, 38f), CornerRadius(12f, 12f))
                    drawLine(Color.Black, Offset(thumbX - 4f, size.height / 2f - 7f), Offset(thumbX - 4f, size.height / 2f + 7f), 2.2f, StrokeCap.Round)
                    drawLine(Color.Black, Offset(thumbX + 4f, size.height / 2f - 7f), Offset(thumbX + 4f, size.height / 2f + 7f), 2.2f, StrokeCap.Round)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth().clip(CircleShape).background(KineticColors.CardDark2).padding(4.dp)) {
                    listOf(MotionCurveId.BOUNCY to "Bouncy", MotionCurveId.SILKY to "Silky", MotionCurveId.SNAPPY to "Snappy").forEach { (id, lbl) ->
                        val active = state.curve == id
                        Box(
                            modifier = Modifier.weight(1f).clip(CircleShape).background(if (active) KineticColors.White else Color.Transparent).clickable { onSetCurve(id) }.padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(lbl, color = if (active) Color.Black else KineticColors.Muted, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }

            // Accent Aura & Targets
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(KineticColors.CardDark)
                    .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(28.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ACCENT AURA", color = KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AccentThemeId.entries.forEach { id ->
                        val p = paletteFor(id)
                        val active = state.theme == id
                        Box(
                            modifier = Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(p.bright, p.deep)))
                                .border(if (active) 2.dp else 0.dp, if (active) KineticColors.White else Color.Transparent, RoundedCornerShape(16.dp))
                                .clickable { onSetTheme(id) },
                            contentAlignment = Alignment.Center
                        ) { if (active) Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.White)) }
                    }
                }

                StepperRow("Daily Step Goal", "Vernier horizon target", String.format("%,d", state.stepGoal), { onAdjustStepGoal(-1000) }, { onAdjustStepGoal(1000) })
                StepperRow("Daily Water Goal", "Carafe full capacity", String.format("%,d", state.waterGoal), { onAdjustWaterGoal(-250) }, { onAdjustWaterGoal(250) })
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Tactile Sound Chimes", color = KineticColors.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold); Text("Native audio clicks & bell", color = KineticColors.Muted, fontSize = 11.sp) }
                    JellySwitch(state.soundEnabled, state.animSpeed, state.curve, onToggleSound)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Native Haptics", color = KineticColors.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold); Text("Android vibration feedback", color = KineticColors.Muted, fontSize = 11.sp) }
                    JellySwitch(state.hapticEnabled, state.animSpeed, state.curve, onToggleHaptic)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Weight Units", color = KineticColors.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold); Text("Switch kg / lb", color = KineticColors.Muted, fontSize = 11.sp) }
                    Box(modifier = Modifier.clip(CircleShape).background(KineticColors.CardDark3).clickable(onClick = onToggleUnit).padding(horizontal = 16.dp, vertical = 7.dp)) {
                        Text(state.unit, color = KineticColors.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        ScrollEdgeScrims(showTop = scroll.value > 12, showBottom = scroll.value < scroll.maxValue - 12)
    }
}

@Composable
private fun StepperRow(title: String, desc: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column { Text(title, color = KineticColors.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold); Text(desc, color = KineticColors.Muted, fontSize = 11.sp) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(KineticColors.CardDark3).clickable(onClick = onMinus), contentAlignment = Alignment.Center) { Text("−", color = KineticColors.White, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            Text(value, color = KineticColors.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(KineticColors.CardDark3).clickable(onClick = onPlus), contentAlignment = Alignment.Center) { Text("+", color = KineticColors.White, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
        }
    }
}
