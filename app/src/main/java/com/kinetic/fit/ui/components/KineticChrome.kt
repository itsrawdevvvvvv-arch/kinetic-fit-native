package com.kinetic.fit.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AppTab
import com.kinetic.fit.model.MotionCurveId
import com.kinetic.fit.ui.theme.AccentPalette
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionSpring
import com.kinetic.fit.ui.theme.motionTween
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.sin

@Composable
fun DynamicPill(
    expanded: Boolean,
    idleText: String,
    remainingWaterMl: Int,
    palette: AccentPalette,
    animSpeed: Float,
    curve: MotionCurveId,
    onToggle: () -> Unit,
    onQuickDrink: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillW by animateDpAsState(if (expanded) 346.dp else 132.dp, motionSpring(animSpeed, curve), label = "pW")
    val pillH by animateDpAsState(if (expanded) 70.dp else 32.dp, motionSpring(animSpeed, curve), label = "pH")
    val pillR by animateDpAsState(if (expanded) 32.dp else 20.dp, motionSpring(animSpeed, curve), label = "pR")
    val idleA by animateFloatAsState(if (expanded) 0f else 1f, motionTween(220, animSpeed), label = "iA")
    val expA by animateFloatAsState(if (expanded) 1f else 0f, motionTween(280, animSpeed), label = "eA")
    val expS by animateFloatAsState(if (expanded) 1f else 0.88f, motionSpring(animSpeed, curve), label = "eS")

    Box(
        modifier = modifier
            .width(pillW)
            .height(pillH)
            .clip(RoundedCornerShape(pillR))
            .background(Color(0xFF0A0A0C))
            .border(1.dp, Color.White.copy(alpha = if (expanded) 0.16f else 0.10f), RoundedCornerShape(pillR))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.alpha(idleA).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(palette.bright))
            Text(idleText, color = KineticColors.Muted, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, maxLines = 1)
        }

        if (expA > 0.02f) {
            Row(
                modifier = Modifier.fillMaxSize().alpha(expA).scale(expS).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(KineticColors.WaterTop, KineticColors.WaterDeep))),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val p = Path().apply {
                            moveTo(size.width * 0.5f, size.height * 0.1f)
                            cubicTo(size.width * 0.9f, size.height * 0.55f, size.width * 0.85f, size.height * 0.92f, size.width * 0.5f, size.height * 0.92f)
                            cubicTo(size.width * 0.15f, size.height * 0.92f, size.width * 0.1f, size.height * 0.55f, size.width * 0.5f, size.height * 0.1f)
                            close()
                        }
                        drawPath(p, color = Color.Black)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hydration Reminder", color = KineticColors.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("$remainingWaterMl ml left today", color = KineticColors.Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    modifier = Modifier.clip(CircleShape).background(KineticColors.White).clickable(onClick = onQuickDrink).padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text("+250 ml", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FluidDock(
    activeTab: AppTab,
    animSpeed: Float,
    curve: MotionCurveId,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(AppTab.HOME to "Home", AppTab.TRAIN to "Train", AppTab.WATER to "Water", AppTab.SETTINGS to "Settings")
    val activeIdx = tabs.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)
    var stretching by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab) {
        stretching = true
        delay((140 / animSpeed.coerceIn(0.3f, 2f)).toLong().coerceAtLeast(60L))
        stretching = false
    }

    val scaleX by animateFloatAsState(if (stretching) 1.15f else 1f, motionSpring(animSpeed, curve), label = "dSX")
    val scaleY by animateFloatAsState(if (stretching) 0.88f else 1f, motionSpring(animSpeed, curve), label = "dSY")

    Box(
        modifier = modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xEB121214))
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(32.dp))
                .padding(5.dp)
        ) {
            val slotW = maxWidth / 4
            val indicatorOffset by animateDpAsState(slotW * activeIdx, motionSpring(animSpeed, curve), label = "dX")

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotW)
                    .fillMaxHeight()
                    .scale(scaleX = scaleX, scaleY = scaleY)
                    .clip(RoundedCornerShape(27.dp))
                    .background(KineticColors.CardDark3)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { (tab, label) ->
                    val selected = tab == activeTab
                    val tint = if (selected) KineticColors.White else KineticColors.Muted
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(27.dp))
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        DockIcon(tab, tint, selected)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(label, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun DockIcon(tab: AppTab, tint: Color, active: Boolean) {
    Canvas(modifier = Modifier.size(if (active) 21.dp else 19.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        val w = size.width; val h = size.height
        when (tab) {
            AppTab.HOME -> {
                drawOval(tint, Offset(w * 0.14f, h * 0.14f), Size(w * 0.28f, h * 0.56f), style = stroke)
                drawOval(tint, Offset(w * 0.56f, h * 0.30f), Size(w * 0.28f, h * 0.56f), style = stroke)
            }
            AppTab.TRAIN -> {
                drawRoundRect(tint, Offset(w * 0.08f, h * 0.20f), Size(w * 0.18f, h * 0.60f), CornerRadius(4f, 4f), style = stroke)
                drawRoundRect(tint, Offset(w * 0.74f, h * 0.20f), Size(w * 0.18f, h * 0.60f), CornerRadius(4f, 4f), style = stroke)
                drawLine(tint, Offset(w * 0.26f, h * 0.50f), Offset(w * 0.74f, h * 0.50f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
            }
            AppTab.WATER -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f)
                    cubicTo(w * 0.9f, h * 0.55f, w * 0.85f, h * 0.90f, w * 0.5f, h * 0.90f)
                    cubicTo(w * 0.15f, h * 0.90f, w * 0.1f, h * 0.55f, w * 0.5f, h * 0.1f)
                    close()
                }
                drawPath(p, color = tint, style = stroke)
            }
            AppTab.SETTINGS -> {
                drawCircle(tint, w * 0.17f, Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(tint, w * 0.38f, Offset(w * 0.5f, h * 0.5f), style = stroke)
            }
        }
    }
}

@Composable
fun JellySwitch(checked: Boolean, animSpeed: Float, curve: MotionCurveId, onToggle: () -> Unit) {
    val thumbOffset by animateDpAsState(if (checked) 22.dp else 0.dp, motionSpring(animSpeed, curve), label = "swX")
    Box(
        modifier = Modifier
            .width(52.dp).height(30.dp)
            .clip(CircleShape)
            .background(if (checked) KineticColors.White else KineticColors.CardDark3)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggle)
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier.offset(x = thumbOffset).size(24.dp).clip(CircleShape).background(if (checked) Color.Black else Color.White)
        )
    }
}

@Composable
fun ScrollEdgeScrims(showTop: Boolean, showBottom: Boolean) {
    val topA by animateFloatAsState(if (showTop) 1f else 0f, motionTween(240, 1f), label = "topFade")
    val botA by animateFloatAsState(if (showBottom) 1f else 0f, motionTween(240, 1f), label = "botFade")
    Box(modifier = Modifier.fillMaxSize()) {
        if (topA > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(44.dp)
                    .alpha(topA)
                    .background(Brush.verticalGradient(listOf(Color(0xF0000000), Color(0x88000000), Color.Transparent)))
            )
        }
        if (botA > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(106.dp)
                    .alpha(botA)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB8000000), Color(0xF8000000))))
            )
        }
    }
}

@Composable
fun FullScreenRestOverlay(
    visible: Boolean,
    remainingSec: Float,
    totalSec: Float,
    paused: Boolean,
    nextLabel: String,
    simTime: Float,
    palette: AccentPalette,
    animSpeed: Float,
    onAdjust: (Float) -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motionTween(260, animSpeed)) + scaleIn(initialScale = 1.05f, animationSpec = motionTween(300, animSpeed)),
        exit = fadeOut(motionTween(220, animSpeed)) + scaleOut(targetScale = 1.04f, animationSpec = motionTween(220, animSpeed))
    ) {
        val secs = ceil(remainingSec.coerceAtLeast(0f)).toInt()
        val timeFormatted = String.format("%02d:%02d", secs / 60, secs % 60)
        val breathe = 0.94f + 0.14f * ((sin(simTime * 2.1f) + 1f) / 2f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF141416), Color(0xFF060607), Color(0xFF000000))))
        ) {
            // Breathing halo behind countdown
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.36f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0x1CFFFFFF), Color(0x06FFFFFF), Color.Transparent), center, 340f * breathe),
                    radius = 340f * breathe,
                    center = center
                )
            }

            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(palette.bright))
                        Text("VERNIER REST TIMER", color = palette.bright, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(nextLabel, color = KineticColors.Muted, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    val pulseScale = if (secs in 1..5) 1f + 0.05f * abs(sin(simTime * 5f)) else 1f
                    Text(
                        text = timeFormatted,
                        color = KineticColors.White,
                        fontSize = 82.sp,
                        fontWeight = FontWeight.ExtraLight,
                        letterSpacing = (-2).sp,
                        modifier = Modifier.scale(pulseScale)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("TARGET ${totalSec.toInt()} SEC", color = KineticColors.Muted, fontSize = 12.sp, letterSpacing = 1.5.sp)
                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color(0xFF141416))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(26.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width; val h = size.height
                            val frac = (remainingSec / totalSec.coerceAtLeast(1f)).coerceIn(0f, 1f)
                            val fillW = w * frac

                            val wavePath = Path().apply {
                                moveTo(0f, h); lineTo(0f, h * 0.24f)
                                var x = 0f
                                while (x <= fillW) { lineTo(x, h * 0.28f + sin(x * 0.025f + simTime * 4.2f) * 8f); x += 14f }
                                lineTo(fillW, h); close()
                            }
                            drawPath(wavePath, Brush.horizontalGradient(listOf(palette.deep.copy(alpha = 0.6f), palette.accent.copy(alpha = 0.42f))))

                            val pxPerSec = 42f
                            val offset = (remainingSec * pxPerSec) % pxPerSec
                            val centerX = w / 2f
                            val step = pxPerSec / 4f
                            var gx = -pxPerSec
                            while (gx < w + pxPerSec) {
                                val drawX = gx + offset
                                val isMajor = (gx / step).toInt() % 4 == 0
                                val alpha = (1f - abs(drawX - centerX) / (w * 0.55f)).coerceIn(0.12f, 1f)
                                val tickH = if (isMajor) h * 0.56f else h * 0.28f
                                drawLine(
                                    color = KineticColors.White.copy(alpha = if (isMajor) alpha else alpha * 0.45f),
                                    start = Offset(drawX, h - 14f),
                                    end = Offset(drawX, h - 14f - tickH),
                                    strokeWidth = if (isMajor) 3.2f else 1.8f,
                                    cap = StrokeCap.Round
                                )
                                gx += step
                            }
                            drawLine(Color.White, Offset(centerX, 12f), Offset(centerX, h - 12f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        RestControlPill("−15s", Modifier.weight(1f)) { onAdjust(-15f) }
                        RestControlPill(if (paused) "Resume" else "Pause", Modifier.weight(1f), onTogglePause)
                        RestControlPill("+15s", Modifier.weight(1f)) { onAdjust(15f) }
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(CircleShape).background(KineticColors.White).clickable(onClick = onSkip).padding(vertical = 17.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Skip Rest & Continue", color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RestControlPill(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF1E1E21))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = KineticColors.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
