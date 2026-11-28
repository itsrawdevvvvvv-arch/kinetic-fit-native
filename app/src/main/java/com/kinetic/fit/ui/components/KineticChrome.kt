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
    val pillWidth by animateDpAsState(
        targetValue = if (expanded) 346.dp else 132.dp,
        animationSpec = motionSpring(animSpeed, curve),
        label = "pillW"
    )
    val pillHeight by animateDpAsState(
        targetValue = if (expanded) 70.dp else 34.dp,
        animationSpec = motionSpring(animSpeed, curve),
        label = "pillH"
    )
    val pillRadius by animateDpAsState(
        targetValue = if (expanded) 32.dp else 20.dp,
        animationSpec = motionSpring(animSpeed, curve),
        label = "pillR"
    )
    val idleAlpha by animateFloatAsState(
        targetValue = if (expanded) 0f else 1f,
        animationSpec = motionTween(220, animSpeed),
        label = "idleA"
    )
    val expAlpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = motionTween(280, animSpeed),
        label = "expA"
    )
    val expScale by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.88f,
        animationSpec = motionSpring(animSpeed, curve),
        label = "expS"
    )

    Box(
        modifier = modifier
            .width(pillWidth)
            .height(pillHeight)
            .clip(RoundedCornerShape(pillRadius))
            .background(Color(0xFF060606))
            .border(1.dp, Color.White.copy(alpha = if (expanded) 0.16f else 0.1f), RoundedCornerShape(pillRadius))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .alpha(idleAlpha)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(palette.bright)
            )
            Text(
                text = idleText,
                color = KineticColors.InkLightMuted,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (expAlpha > 0.02f) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(expAlpha)
                    .scale(expScale)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(14.dp))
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
                        drawPath(p, color = KineticColors.InkDark)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hydration Reminder",
                        color = KineticColors.InkLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = "$remainingWaterMl ml left today",
                        color = KineticColors.InkLightMuted,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KineticColors.Cream)
                        .clickable(onClick = onQuickDrink)
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text("+250 ml", color = KineticColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
    val tabs = listOf(
        AppTab.STEPS to "Steps",
        AppTab.TRAIN to "Train",
        AppTab.WATER to "Water",
        AppTab.SETTINGS to "Settings"
    )
    val activeIdx = tabs.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)
    var stretching by remember { mutableStateOf(false) }

    LaunchedEffect(activeTab) {
        stretching = true
        delay((140 / animSpeed.coerceIn(0.3f, 2f)).toLong().coerceAtLeast(60L))
        stretching = false
    }

    val scaleX by animateFloatAsState(
        targetValue = if (stretching) 1.15f else 1f,
        animationSpec = motionSpring(animSpeed, curve),
        label = "dockStretchX"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (stretching) 0.88f else 1f,
        animationSpec = motionSpring(animSpeed, curve),
        label = "dockStretchY"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(Color(0xE8141414))
                .border(1.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(34.dp))
                .padding(6.dp)
        ) {
            val slotW = maxWidth / 4
            val indicatorOffset by animateDpAsState(
                targetValue = slotW * activeIdx,
                animationSpec = motionSpring(animSpeed, curve),
                label = "dockX"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotW)
                    .fillMaxHeight()
                    .scale(scaleX = scaleX, scaleY = scaleY)
                    .clip(RoundedCornerShape(28.dp))
                    .background(KineticColors.Cream)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { (tab, label) ->
                    val selected = tab == activeTab
                    val tint = if (selected) KineticColors.InkDark else KineticColors.InkLightMuted
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(28.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(tab) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        DockIcon(tab = tab, tint = tint, active = selected)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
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
        val w = size.width
        val h = size.height
        when (tab) {
            AppTab.STEPS -> {
                drawOval(tint, topLeft = Offset(w * 0.14f, h * 0.14f), size = Size(w * 0.28f, h * 0.56f), style = stroke)
                drawOval(tint, topLeft = Offset(w * 0.56f, h * 0.30f), size = Size(w * 0.28f, h * 0.56f), style = stroke)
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
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
            }
        }
    }
}

@Composable
fun JellySwitch(
    checked: Boolean,
    palette: AccentPalette,
    animSpeed: Float,
    curve: MotionCurveId,
    onToggle: () -> Unit
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = motionSpring(animSpeed, curve),
        label = "switchX"
    )
    Box(
        modifier = Modifier
            .width(52.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(if (checked) KineticColors.InkDark else KineticColors.Cream3)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            )
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .clip(CircleShape)
                .background(if (checked) palette.bright else Color.White)
        )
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
        enter = fadeIn(motionTween(280, animSpeed)) + scaleIn(initialScale = 1.06f, animationSpec = motionTween(320, animSpeed)),
        exit = fadeOut(motionTween(240, animSpeed)) + scaleOut(targetScale = 1.04f, animationSpec = motionTween(240, animSpeed))
    ) {
        val secs = ceil(remainingSec.coerceAtLeast(0f)).toInt()
        val timeFormatted = String.format("%02d:%02d", secs / 60, secs % 60)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF211D1B), Color(0xFF101010), Color(0xFF080808))
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.07f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(palette.bright))
                    Text(
                        text = "VERNIER REST TIMER",
                        color = palette.bright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = nextLabel,
                    color = KineticColors.InkLightMuted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = timeFormatted,
                    color = KineticColors.InkLight,
                    fontSize = 80.sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (-2).sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "TARGET ${totalSec.toInt()} SEC",
                    color = KineticColors.InkLightMuted,
                    fontSize = 12.sp,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(116.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF171615))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(26.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val frac = (remainingSec / totalSec.coerceAtLeast(1f)).coerceIn(0f, 1f)
                        val fillW = w * frac

                        val wavePath = Path().apply {
                            moveTo(0f, h)
                            lineTo(0f, h * 0.24f)
                            var x = 0f
                            while (x <= fillW) {
                                val wy = h * 0.28f + sin(x * 0.025f + simTime * 4.2f) * 8f
                                lineTo(x, wy)
                                x += 14f
                            }
                            lineTo(fillW, h)
                            close()
                        }
                        drawPath(
                            path = wavePath,
                            brush = Brush.horizontalGradient(listOf(palette.deep.copy(alpha = 0.55f), palette.accent.copy(alpha = 0.55f)))
                        )

                        val pxPerSec = 42f
                        val offset = (remainingSec * pxPerSec) % pxPerSec
                        val centerX = w / 2f
                        val step = pxPerSec / 4f
                        var gx = -pxPerSec
                        while (gx < w + pxPerSec) {
                            val drawX = gx + offset
                            val tickIdx = (gx / step).toInt()
                            val isMajor = tickIdx % 4 == 0
                            val alpha = (1f - abs(drawX - centerX) / (w * 0.55f)).coerceIn(0.12f, 1f)
                            val tickH = if (isMajor) h * 0.56f else h * 0.28f
                            drawLine(
                                color = KineticColors.InkLight.copy(alpha = if (isMajor) alpha else alpha * 0.45f),
                                start = Offset(drawX, h - 14f),
                                end = Offset(drawX, h - 14f - tickH),
                                strokeWidth = if (isMajor) 3.2f else 1.8f,
                                cap = StrokeCap.Round
                            )
                            gx += step
                        }

                        drawLine(
                            color = Color(0xFFF5F2EB),
                            start = Offset(centerX, 12f),
                            end = Offset(centerX, h - 12f),
                            strokeWidth = 4.2f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    RestControlPill(text = "−15s", modifier = Modifier.weight(1f)) { onAdjust(-15f) }
                    RestControlPill(text = if (paused) "Resume" else "Pause", modifier = Modifier.weight(1f), onClick = onTogglePause)
                    RestControlPill(text = "+15s", modifier = Modifier.weight(1f)) { onAdjust(15f) }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(KineticColors.Cream)
                        .clickable(onClick = onSkip)
                        .padding(vertical = 17.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Skip Rest & Continue",
                        color = KineticColors.InkDark,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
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
            .background(Color(0xFF222120))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = KineticColors.InkLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}
