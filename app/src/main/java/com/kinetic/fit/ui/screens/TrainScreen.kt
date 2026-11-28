package com.kinetic.fit.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AppState
import com.kinetic.fit.model.ExerciseItem
import com.kinetic.fit.model.ExerciseSet
import com.kinetic.fit.model.TrainMode
import com.kinetic.fit.model.WorkoutRoutine
import com.kinetic.fit.model.buildWorkoutBlocks
import com.kinetic.fit.model.isBlockCompleted
import com.kinetic.fit.ui.components.ScrollEdgeScrims
import com.kinetic.fit.ui.theme.AccentPalette
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionSpring
import com.kinetic.fit.ui.theme.motionTween
import kotlin.math.roundToInt

@Composable
fun TrainScreen(
    state: AppState,
    palette: AccentPalette,
    onOpenNewRoutineModal: () -> Unit,
    onOpenAddExerciseModal: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onEditRoutine: (String) -> Unit,
    onBackToList: () -> Unit,
    onStepBlock: (Int) -> Unit,
    onResetRoutineSession: (String) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onUpdateRoutineMeta: (String, String, String) -> Unit,
    onUpdateExercise: (String, ExerciseItem) -> Unit,
    onDeleteExercise: (String, String) -> Unit,
    onToggleSet: (String, String, String) -> Unit,
    onStartRest: (Int, String) -> Unit
) {
    val scroll = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 14.dp)
                .padding(top = 8.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.trainMode) {
                TrainMode.LIST -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TRAINING SPLITS", color = KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                            Text("Your Routines", color = KineticColors.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(KineticColors.White)
                                .clickable(onClick = onOpenNewRoutineModal)
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text("+ New", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Compact Creative Routine Cards (Push / Pull / Legs / Custom)
                    state.routines.forEachIndexed { idx, rt ->
                        val totalSets = rt.exercises.sumOf { it.sets.size }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(KineticColors.CardDark)
                                .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(22.dp))
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(KineticColors.CardDark2)
                                    .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(14.dp)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(String.format("%02d", idx + 1), color = KineticColors.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${rt.exercises.size} EX", color = KineticColors.Muted, fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(rt.name, color = KineticColors.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("$totalSets sets · ${rt.focus}", color = KineticColors.Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(KineticColors.White)
                                        .clickable { onStartRoutine(rt.id) }
                                        .padding(horizontal = 13.dp, vertical = 9.dp)
                                ) {
                                    Text("▶ Start", color = Color.Black, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(KineticColors.CardDark2)
                                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                                        .clickable { onEditRoutine(rt.id) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text("Edit", color = KineticColors.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                TrainMode.WORKOUT -> {
                    val rt = state.routines.find { it.id == state.activeRoutineId } ?: state.routines.firstOrNull()
                    if (rt != null) {
                        GuidedWorkoutView(
                            routine = rt,
                            state = state,
                            palette = palette,
                            onBack = onBackToList,
                            onEdit = { onEditRoutine(rt.id) },
                            onReset = { onResetRoutineSession(rt.id) },
                            onStepBlock = onStepBlock,
                            onToggleSet = { exId, setId -> onToggleSet(rt.id, exId, setId) },
                            onStartRest = onStartRest
                        )
                    }
                }

                TrainMode.EDIT -> {
                    val rt = state.routines.find { it.id == state.activeRoutineId } ?: state.routines.firstOrNull()
                    if (rt != null) {
                        RoutineEditView(
                            routine = rt,
                            canDeleteRoutine = state.routines.size > 1,
                            unit = state.unit,
                            onBack = onBackToList,
                            onAddExercise = onOpenAddExerciseModal,
                            onDeleteRoutine = { onDeleteRoutine(rt.id) },
                            onUpdateMeta = { n, f -> onUpdateRoutineMeta(rt.id, n, f) },
                            onUpdateExercise = { ex -> onUpdateExercise(rt.id, ex) },
                            onDeleteExercise = { exId -> onDeleteExercise(rt.id, exId) },
                            onDoneStart = { onStartRoutine(rt.id) }
                        )
                    }
                }
            }
        }

        ScrollEdgeScrims(showTop = scroll.value > 12, showBottom = scroll.value < scroll.maxValue - 12)
    }
}

@Composable
private fun GuidedWorkoutView(
    routine: WorkoutRoutine,
    state: AppState,
    palette: AccentPalette,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onReset: () -> Unit,
    onStepBlock: (Int) -> Unit,
    onToggleSet: (String, String) -> Unit,
    onStartRest: (Int, String) -> Unit
) {
    val blocks = buildWorkoutBlocks(routine)
    val totalSets = routine.exercises.sumOf { it.sets.size }
    val doneSets = routine.exercises.sumOf { ex -> ex.sets.count { it.done } }
    val totalVol = routine.exercises.sumOf { ex -> ex.sets.filter { it.done }.sumOf { (it.reps * it.weight).toDouble() } }.roundToInt()
    val pct = if (totalSets > 0) ((doneSets.toFloat() / totalSets) * 100).roundToInt() else 0
    val allDone = blocks.isNotEmpty() && blocks.all(::isBlockCompleted)
    val safeIdx = state.activeBlockIdx.coerceIn(0, (blocks.size - 1).coerceAtLeast(0))
    val curBlock = blocks.getOrNull(safeIdx)
    val nextBlock = blocks.getOrNull(safeIdx + 1)

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        DarkPillButton("← Routines", onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DarkPillButton("Edit", onEdit)
            DarkPillButton("Reset", onReset)
        }
    }

    // Header Stepper Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(KineticColors.CardDark)
            .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(26.dp))
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${routine.name.uppercase()} · STEP ${safeIdx + 1} OF ${blocks.size.coerceAtLeast(1)}", color = palette.bright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(if (allDone) "Session Finished" else (curBlock?.items?.firstOrNull()?.name ?: routine.name), color = KineticColors.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text("$pct%", color = KineticColors.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            blocks.forEachIndexed { idx, b ->
                val active = idx == safeIdx && !allDone
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (active) 6.dp else 5.dp)
                        .clip(CircleShape)
                        .background(when {
                            active -> KineticColors.White
                            isBlockCompleted(b) -> KineticColors.Muted
                            else -> Color.White.copy(alpha = 0.12f)
                        })
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$doneSets / $totalSets sets", color = KineticColors.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            Text("${String.format("%,d", totalVol)} ${state.unit} volume", color = KineticColors.Muted, fontSize = 11.5.sp)
        }
    }

    // Guided Single-Block Stage (AnimatedContent ONLY triggers when safeIdx or allDone changes — ZERO reload on set tap!)
    AnimatedContent(
        targetState = if (allDone) -1 else safeIdx,
        transitionSpec = {
            (fadeIn(motionTween(260, state.animSpeed)) + slideInHorizontally(motionTween(300, state.animSpeed)) { it / 4 }) togetherWith
                (fadeOut(motionTween(200, state.animSpeed)) + slideOutHorizontally(motionTween(240, state.animSpeed)) { -it / 4 })
        },
        label = "guidedStage"
    ) { targetIdx ->
        if (targetIdx == -1) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(KineticColors.CardDark)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.size(54.dp).clip(CircleShape).background(KineticColors.White), contentAlignment = Alignment.Center) {
                    Text("✓", color = Color.Black, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("${routine.name} Complete!", color = KineticColors.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("$doneSets sets crushed · ${String.format("%,d", totalVol)} ${state.unit} volume", color = KineticColors.Muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Box(
                        modifier = Modifier.weight(1f).clip(CircleShape).background(KineticColors.CardDark2).clickable(onClick = onReset).padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Restart", color = KineticColors.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                    Box(
                        modifier = Modifier.weight(1.4f).clip(CircleShape).background(KineticColors.White).clickable(onClick = onBack).padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Back to Routines", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                }
            }
        } else {
            val block = blocks.getOrNull(targetIdx)
            if (block != null) {
                if (block.isSuperset) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(30.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(block.label, color = KineticColors.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                            Text("Alternate back-to-back", color = KineticColors.Muted, fontSize = 11.sp)
                        }
                        block.items.forEachIndexed { idx, ex ->
                            ExerciseWorkoutCard(ex, "${block.letter}${idx + 1}", state, onToggleSet, onStartRest)
                            if (idx < block.items.lastIndex) {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Box(modifier = Modifier.clip(CircleShape).background(KineticColors.CardDark2).padding(horizontal = 12.dp, vertical = 3.dp)) {
                                        Text("↓ NO REST · SWITCH", color = KineticColors.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    ExerciseWorkoutCard(block.items.first(), block.label, state, onToggleSet, onStartRest)
                }
            }
        }
    }

    // Up Next Preview Bar
    if (!allDone && blocks.size > 1) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(KineticColors.CardDark)
                .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 15.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(if (nextBlock != null) "UP NEXT AFTER THIS" else "FINAL EXERCISE", color = KineticColors.Muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Text(nextBlock?.items?.joinToString(" + ") { it.name } ?: "Finish strong!", color = KineticColors.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (safeIdx > 0) DarkPillButton("←") { onStepBlock(-1) }
                if (nextBlock != null) DarkPillButton("Skip →") { onStepBlock(1) }
            }
        }
    }
}

@Composable
private fun ExerciseWorkoutCard(
    ex: ExerciseItem,
    codeLabel: String,
    state: AppState,
    onToggleSet: (String, String) -> Unit,
    onStartRest: (Int, String) -> Unit
) {
    val doneCount = ex.sets.count { it.done }
    val spineFrac by animateFloatAsState(if (ex.sets.isNotEmpty()) doneCount.toFloat() / ex.sets.size else 0f, motionSpring(state.animSpeed, state.curve), label = "sp${ex.id}")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(KineticColors.CardDark)
            .border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(26.dp))
    ) {
        Box(modifier = Modifier.align(Alignment.CenterStart).padding(vertical = 16.dp).width(4.dp).fillMaxHeight().background(Color.White.copy(alpha = 0.08f))) {
            Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(spineFrac).background(KineticColors.White))
        }

        Column(modifier = Modifier.padding(start = 16.dp, end = 14.dp, top = 16.dp, bottom = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(KineticColors.CardDark2).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("$codeLabel · ${ex.muscle.uppercase()}", color = KineticColors.Muted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(ex.name, color = KineticColors.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("${ex.sets.size} sets · ${ex.restSec}s rest", color = KineticColors.Muted, fontSize = 11.sp)
                }
                Box(
                    modifier = Modifier.clip(CircleShape).background(KineticColors.CardDark2).clickable { onStartRest(ex.restSec, "Up Next: ${ex.name}") }.padding(horizontal = 11.dp, vertical = 6.dp)
                ) { Text("Rest ${ex.restSec}s", color = KineticColors.White, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ex.sets.forEachIndexed { idx, set ->
                    val fillSweep by animateFloatAsState(if (set.done) 1f else 0f, motionSpring(state.animSpeed, state.curve), label = "sf${set.id}")
                    val wLbl = if (set.weight % 1f == 0f) set.weight.toInt().toString() else set.weight.toString()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(KineticColors.CardDark2)
                            .border(1.dp, if (set.done) Color.White.copy(alpha = 0.22f) else KineticColors.SubtleBorder, RoundedCornerShape(16.dp))
                            .clickable { onToggleSet(ex.id, set.id) }
                    ) {
                        Box(modifier = Modifier.matchParentSize().fillMaxWidth(fillSweep).background(KineticColors.CardDark3))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.08f)).padding(horizontal = 9.dp, vertical = 4.dp)) {
                                    Text("SET ${idx + 1}", color = if (set.done) KineticColors.White else KineticColors.Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("${set.reps} reps × $wLbl ${state.unit}", color = KineticColors.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (set.done) KineticColors.White else Color.Transparent)
                                    .border(1.5.dp, if (set.done) KineticColors.White else Color.White.copy(alpha = 0.28f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (set.done) {
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        val p = Path().apply {
                                            moveTo(size.width * 0.15f, size.height * 0.52f)
                                            lineTo(size.width * 0.42f, size.height * 0.78f)
                                            lineTo(size.width * 0.86f, size.height * 0.24f)
                                        }
                                        drawPath(p, color = Color.Black, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoutineEditView(
    routine: WorkoutRoutine,
    canDeleteRoutine: Boolean,
    unit: String,
    onBack: () -> Unit,
    onAddExercise: () -> Unit,
    onDeleteRoutine: () -> Unit,
    onUpdateMeta: (String, String) -> Unit,
    onUpdateExercise: (ExerciseItem) -> Unit,
    onDeleteExercise: (String) -> Unit,
    onDoneStart: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        DarkPillButton("← Routines", onBack)
        Box(modifier = Modifier.clip(CircleShape).background(KineticColors.White).clickable(onClick = onAddExercise).padding(horizontal = 14.dp, vertical = 9.dp)) {
            Text("+ Add Exercise", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(KineticColors.CardDark).border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(26.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("EDITING ROUTINE", color = KineticColors.Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            DarkField(routine.name, { onUpdateMeta(it, routine.focus) }, Modifier.weight(1f))
            if (canDeleteRoutine) {
                Box(modifier = Modifier.clip(CircleShape).border(1.dp, Color(0x66E59890), CircleShape).clickable(onClick = onDeleteRoutine).padding(horizontal = 12.dp, vertical = 9.dp)) {
                    Text("Delete", color = Color(0xFFE59890), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        DarkField(routine.focus, { onUpdateMeta(routine.name, it) }, Modifier.fillMaxWidth(), subtle = true)
    }

    routine.exercises.forEach { ex ->
        val firstSet = ex.sets.firstOrNull()
        val repsVal = firstSet?.reps ?: 10
        val weightVal = firstSet?.weight ?: 20f
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(KineticColors.CardDark).border(1.dp, KineticColors.SubtleBorder, RoundedCornerShape(24.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                DarkField(ex.name, { onUpdateExercise(ex.copy(name = it)) }, Modifier.weight(1f))
                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(KineticColors.CardDark2).clickable { onDeleteExercise(ex.id) }, contentAlignment = Alignment.Center) {
                    Text("✕", color = KineticColors.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                MiniNumEditor("SETS", "${ex.sets.size}", Modifier.weight(1f)) { txt ->
                    val count = (txt.toIntOrNull() ?: 1).coerceIn(1, 10)
                    onUpdateExercise(ex.copy(sets = List(count) { i -> ex.sets.getOrNull(i) ?: ExerciseSet("${ex.id}-s$i", repsVal, weightVal, false) }))
                }
                MiniNumEditor("REPS", "$repsVal", Modifier.weight(1f)) { txt ->
                    val r = (txt.toIntOrNull() ?: 1).coerceIn(1, 60)
                    onUpdateExercise(ex.copy(sets = ex.sets.map { it.copy(reps = r) }))
                }
                MiniNumEditor(unit.uppercase(), if (weightVal % 1f == 0f) weightVal.toInt().toString() else weightVal.toString(), Modifier.weight(1f)) { txt ->
                    val w = (txt.toFloatOrNull() ?: 0f).coerceIn(0f, 400f)
                    onUpdateExercise(ex.copy(sets = ex.sets.map { it.copy(weight = w) }))
                }
                MiniNumEditor("REST (S)", "${ex.restSec}", Modifier.weight(1f)) { txt ->
                    onUpdateExercise(ex.copy(restSec = (txt.toIntOrNull() ?: 60).coerceIn(15, 300)))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("" to "Solo", "SS-A" to "SS-A", "SS-B" to "SS-B", "SS-C" to "SS-C").forEach { (code, lbl) ->
                    val active = ex.superset == code
                    Box(
                        modifier = Modifier.weight(1f).clip(CircleShape).background(if (active) KineticColors.White else KineticColors.CardDark2).clickable { onUpdateExercise(ex.copy(superset = code)) }.padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(lbl, color = if (active) Color.Black else KineticColors.Muted, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth().clip(CircleShape).background(KineticColors.White).clickable(onClick = onDoneStart).padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) { Text("Done Editing · Start ${routine.name}", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun DarkPillButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.clip(CircleShape).background(KineticColors.CardDark2).border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape).clickable(onClick = onClick).padding(horizontal = 13.dp, vertical = 8.dp)
    ) { Text(text, color = KineticColors.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun DarkField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, subtle: Boolean = false) {
    BasicTextField(
        value = value, onValueChange = onValueChange, singleLine = true,
        textStyle = TextStyle(color = if (subtle) KineticColors.Muted else KineticColors.White, fontSize = if (subtle) 12.5.sp else 15.sp, fontWeight = if (subtle) FontWeight.Normal else FontWeight.SemiBold),
        cursorBrush = SolidColor(KineticColors.White),
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(KineticColors.CardDark2).padding(horizontal = 12.dp, vertical = 9.dp)
    )
}

@Composable
private fun MiniNumEditor(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = KineticColors.Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = KineticColors.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(KineticColors.White),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(KineticColors.CardDark2).padding(vertical = 8.dp, horizontal = 4.dp)
        )
    }
}
