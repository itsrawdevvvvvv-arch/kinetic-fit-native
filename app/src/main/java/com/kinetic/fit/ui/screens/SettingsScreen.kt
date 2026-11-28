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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
    onUpdateProfile: (String, String) -> Unit,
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
    val speedTag = when {
        state.animSpeed < 0.65f -> "Zen"
        state.animSpeed > 1.45f -> "Hyper"
        state.animSpeed > 1.15f -> "Crisp"
        else -> "Fluid"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 14.dp)
            .padding(top = 6.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF211F1D), Color(0xFF171615))))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(30.dp))
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clickable(onClick = onPickPhoto),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(palette.bright, palette.deep)))
                        .border(2.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (profileBitmap != null) {
                        Image(
                            bitmap = profileBitmap.asImageBitmap(),
                            contentDescription = "Profile Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = state.profileName.firstOrNull()?.uppercase() ?: "A",
                            color = KineticColors.InkDark,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(KineticColors.Cream)
                        .border(2.dp, Color(0xFF171615), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = KineticColors.InkDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                BasicTextField(
                    value = state.profileName,
                    onValueChange = { onUpdateProfile(it, state.profileTagline) },
                    singleLine = true,
                    textStyle = TextStyle(color = KineticColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    cursorBrush = SolidColor(KineticColors.InkLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                )
                BasicTextField(
                    value = state.profileTagline,
                    onValueChange = { onUpdateProfile(state.profileName, it) },
                    singleLine = true,
                    textStyle = TextStyle(color = KineticColors.InkLightMuted, fontSize = 12.sp),
                    cursorBrush = SolidColor(KineticColors.InkLight),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(KineticColors.Cream)
                .padding(18.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Column {
                    Text("MOTION ENGINE", color = KineticColors.InkDarkMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Text("Global Animation Speed", color = KineticColors.InkDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KineticColors.InkDark)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("${String.format("%.1f", state.animSpeed)}× $speedTag", color = KineticColors.InkLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF181818))
            ) {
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
                    drawPath(wave, color = palette.bright, style = Stroke(width = 3f, cap = StrokeCap.Round))
                    val orbX = size.width * 0.12f + ((sin(simTime * 2.4f) + 1f) / 2f) * (size.width * 0.76f)
                    drawCircle(KineticColors.Cream, radius = 9f, center = Offset(orbX, midY))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val norm = ((state.animSpeed - 0.3f) / 1.7f).coerceIn(0f, 1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(KineticColors.Cream2)
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val n = ((pos.x - 24f) / (size.width - 48f)).coerceIn(0f, 1f)
                            val snapped = ((0.3f + n * 1.7f) * 10f).roundToInt() / 10f
                            onSetSpeed(snapped)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val n = ((change.position.x - 24f) / (size.width - 48f)).coerceIn(0f, 1f)
                            val snapped = ((0.3f + n * 1.7f) * 10f).roundToInt() / 10f
                            onSetSpeed(snapped)
                        }
                    }
            ) {
                val thumbX = 28f + norm * (size.width - 56f)
                drawRect(
                    brush = Brush.horizontalGradient(listOf(KineticColors.InkDark.copy(alpha = 0.1f), palette.accent.copy(alpha = 0.28f))),
                    size = Size(thumbX, size.height)
                )
                val ticks = 25
                for (i in 0 until ticks) {
                    val tx = 28f + (i.toFloat() / (ticks - 1)) * (size.width - 56f)
                    val dist = abs((i.toFloat() / (ticks - 1)) - norm)
                    val boost = (1f - dist * 5.5f).coerceAtLeast(0f)
                    val th = (if (i % 6 == 0) 20f else 11f) + boost * 16f
                    drawLine(
                        color = if (boost > 0.35f) KineticColors.InkDark else KineticColors.InkDark.copy(alpha = 0.22f),
                        start = Offset(tx, size.height / 2f - th / 2f),
                        end = Offset(tx, size.height / 2f + th / 2f),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                }
                drawRoundRect(
                    color = KineticColors.InkDark,
                    topLeft = Offset(thumbX - 17f, size.height / 2f - 19f),
                    size = Size(34f, 38f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawLine(KineticColors.Cream, Offset(thumbX - 4f, size.height / 2f - 7f), Offset(thumbX - 4f, size.height / 2f + 7f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawLine(KineticColors.Cream, Offset(thumbX + 4f, size.height / 2f - 7f), Offset(thumbX + 4f, size.height / 2f + 7f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0.3× ZEN", color = KineticColors.InkDarkMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                Text("1.0× FLUID", color = KineticColors.InkDarkMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                Text("2.0× HYPER", color = KineticColors.InkDarkMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("SPRING PHYSICS FEEL", color = KineticColors.InkDarkMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(KineticColors.Cream2)
                    .padding(4.dp)
            ) {
                listOf(MotionCurveId.BOUNCY to "Bouncy", MotionCurveId.SILKY to "Silky", MotionCurveId.SNAPPY to "Snappy").forEach { (id, lbl) ->
                    val active = state.curve == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) KineticColors.InkDark else Color.Transparent)
                            .clickable { onSetCurve(id) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, color = if (active) KineticColors.InkLight else KineticColors.InkDarkMuted, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(KineticColors.Cream)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text("AESTHETIC STUDIO", color = KineticColors.InkDarkMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("Accent Aura", color = KineticColors.InkDark, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AccentThemeId.entries.forEach { id ->
                    val p = paletteFor(id)
                    val active = state.theme == id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(p.bright, p.deep)))
                            .border(if (active) 2.5.dp else 0.dp, if (active) KineticColors.InkDark else Color.Transparent, RoundedCornerShape(16.dp))
                            .clickable { onSetTheme(id) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (active) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.White))
                        }
                    }
                }
            }

            StepperRow("Daily Step Goal", "Radial dial calibration target", String.format("%,d", state.stepGoal), { onAdjustStepGoal(-1000) }, { onAdjustStepGoal(1000) })
            StepperRow("Daily Water Goal", "Carafe full capacity in ml", String.format("%,d", state.waterGoal), { onAdjustWaterGoal(-250) }, { onAdjustWaterGoal(250) })

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Tactile Sound Chimes", color = KineticColors.InkDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Native audio clicks & rest bell", color = KineticColors.InkDarkMuted, fontSize = 11.sp)
                }
                JellySwitch(state.soundEnabled, palette, state.animSpeed, state.curve, onToggleSound)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Native Haptics", color = KineticColors.InkDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Android vibration feedback", color = KineticColors.InkDarkMuted, fontSize = 11.sp)
                }
                JellySwitch(state.hapticEnabled, palette, state.animSpeed, state.curve, onToggleHaptic)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Weight Units", color = KineticColors.InkDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Switch between kg and lb", color = KineticColors.InkDarkMuted, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KineticColors.InkDark)
                        .clickable(onClick = onToggleUnit)
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    Text(state.unit, color = KineticColors.InkLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StepperRow(title: String, desc: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Text(title, color = KineticColors.InkDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(desc, color = KineticColors.InkDarkMuted, fontSize = 11.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(KineticColors.InkDark).clickable(onClick = onMinus),
                contentAlignment = Alignment.Center
            ) { Text("−", color = KineticColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            Text(value, color = KineticColors.InkDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(KineticColors.InkDark).clickable(onClick = onPlus),
                contentAlignment = Alignment.Center
            ) { Text("+", color = KineticColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
        }
    }
}
