package com.kinetic.fit.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kinetic.fit.model.AppState
import com.kinetic.fit.model.ExerciseItem
import com.kinetic.fit.model.ExerciseSet
import com.kinetic.fit.model.TrainMode
import com.kinetic.fit.model.WorkoutRoutine
import com.kinetic.fit.ui.theme.AccentPalette
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionSpring
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainScreen(
    state: AppState,
    palette: AccentPalette,
    onOpenNewRoutineModal: () -> Unit,
    onOpenAddExerciseModal: () -> Unit,
    onStartRoutine: (String) -> Unit,
    onEditRoutine: (String) -> Unit,
    onBackToList: () -> Unit,
    onResetRoutineSession: (String) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onUpdateRoutineMeta: (String, String, String) -> Unit,
    onUpdateExercise: (String, ExerciseItem) -> Unit,
    onDeleteExercise: (String, String) -> Unit,
    onToggleSet: (String, String, String) -> Unit,
    onStartRest: (Int, String) -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 14.dp)
            .padding(top = 4.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when (state.trainMode) {
            TrainMode.LIST -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TRAINING SPLITS", color = palette.bright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                        Text("Your Routines", color = KineticColors.InkLight, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KineticColors.Cream)
                            .clickable(onClick = onOpenNewRoutineModal)
                            .padding(horizontal = 15.dp, vertical = 10.dp)
                    ) {
                        Text("+ New Routine", color = KineticColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                state.routines.forEach { rt ->
                    val totalSets = rt.exercises.sumOf { it.sets.size }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(30.dp))
                            .background(KineticColors.Cream)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(KineticColors.Cream2)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = rt.focus.uppercase(),
                                    color = KineticColors.InkDarkMuted,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(rt.name, color = KineticColors.InkDark, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${rt.exercises.size} exercises · $totalSets total sets",
                                color = KineticColors.InkDarkMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rt.exercises.take(4).forEach { ex ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(KineticColors.InkDark.copy(alpha = 0.06f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(ex.name, color = KineticColors.InkDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .weight(1.45f)
                                    .clip(CircleShape)
                                    .background(KineticColors.InkDark)
                                    .clickable { onStartRoutine(rt.id) }
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("▶  Start Workout", color = KineticColors.InkLight, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(KineticColors.Cream2)
                                    .border(1.5.dp, KineticColors.InkDark.copy(alpha = 0.16f), CircleShape)
                                    .clickable { onEditRoutine(rt.id) }
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Edit", color = KineticColors.InkDark, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            TrainMode.WORKOUT -> {
                val routine = state.routines.find { it.id == state.activeRoutineId } ?: state.routines.firstOrNull()
                if (routine != null) {
                    WorkoutActiveView(
                        routine = routine,
                        state = state,
                        palette = palette,
                        onBack = onBackToList,
                        onEdit = { onEditRoutine(routine.id) },
                        onReset = { onResetRoutineSession(routine.id) },
                        onToggleSet = { exId, setId -> onToggleSet(routine.id, exId, setId) },
                        onStartRest = onStartRest
                    )
                }
            }

            TrainMode.EDIT -> {
                val routine = state.routines.find { it.id == state.activeRoutineId } ?: state.routines.firstOrNull()
                if (routine != null) {
                    RoutineEditView(
                        routine = routine,
                        canDeleteRoutine = state.routines.size > 1,
                        unit = state.unit,
                        palette = palette,
                        onBack = onBackToList,
                        onAddExercise = onOpenAddExerciseModal,
                        onDeleteRoutine = { onDeleteRoutine(routine.id) },
                        onUpdateMeta = { name, focus -> onUpdateRoutineMeta(routine.id, name, focus) },
                        onUpdateExercise = { ex -> onUpdateExercise(routine.id, ex) },
                        onDeleteExercise = { exId -> onDeleteExercise(routine.id, exId) },
                        onDoneStart = { onStartRoutine(routine.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutActiveView(
    routine: WorkoutRoutine,
    state: AppState,
    palette: AccentPalette,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onReset: () -> Unit,
    onToggleSet: (String, String) -> Unit,
    onStartRest: (Int, String) -> Unit
) {
    val totalSets = routine.exercises.sumOf { it.sets.size }
    val doneSets = routine.exercises.sumOf { ex -> ex.sets.count { it.done } }
    val totalVol = routine.exercises.sumOf { ex -> ex.sets.filter { it.done }.sumOf { (it.reps * it.weight).toDouble() } }.roundToInt()
    val progress by animateFloatAsState(
        targetValue = if (totalSets > 0) doneSets.toFloat() / totalSets else 0f,
        animationSpec = motionSpring(state.animSpeed, state.curve),
        label = "sessionProg"
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        DarkPillButton("← Routines", onBack)
        DarkPillButton("Edit Split", onEdit)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF211F1D), Color(0xFF171615))))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
            .padding(18.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(routine.focus.uppercase(), color = palette.bright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text("${routine.name} Workout", color = KineticColors.InkLight, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }
            DarkPillButton("Reset", onReset)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$doneSets / $totalSets sets complete", color = KineticColors.InkLight, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
            Text("${String.format("%,d", totalVol)} ${state.unit} volume", color = KineticColors.InkLightMuted, fontSize = 11.5.sp)
        }
        Spacer(modifier = Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(palette.deep, palette.bright, Color(0xFFF5EFE6))))
            )
        }
    }

    val rendered = mutableSetOf<String>()
    var standaloneIdx = 1

    routine.exercises.forEach { ex ->
        if (rendered.contains(ex.id)) return@forEach
        if (ex.superset.isNotBlank()) {
            val partners = routine.exercises.filter { it.superset == ex.superset }
            partners.forEach { rendered.add(it.id) }
            val letter = ex.superset.removePrefix("SS-")
            if (partners.size > 1) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(KineticColors.Cream.copy(alpha = 0.06f))
                        .border(1.dp, palette.bright.copy(alpha = 0.25f), RoundedCornerShape(32.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.clip(CircleShape).background(palette.deep).padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text("SUPERSET $letter", color = Color(0xFFF7F3EC), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        }
                        Text("Alternate back-to-back", color = palette.bright, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }

                    partners.forEachIndexed { idx, p ->
                        ExerciseWorkoutCard(p, "$letter${idx + 1}", state, palette, onToggleSet, onStartRest)
                        if (idx < partners.lastIndex) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF1A1918))
                                        .border(1.dp, palette.bright.copy(alpha = 0.4f), CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 3.dp)
                                ) {
                                    Text("↓ NO REST · SWITCH", color = palette.bright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                ExerciseWorkoutCard(ex, "${letter}1", state, palette, onToggleSet, onStartRest)
            }
        } else {
            rendered.add(ex.id)
            ExerciseWorkoutCard(ex, "EX ${standaloneIdx++}", state, palette, onToggleSet, onStartRest)
        }
    }
}

@Composable
private fun ExerciseWorkoutCard(
    ex: ExerciseItem,
    codeLabel: String,
    state: AppState,
    palette: AccentPalette,
    onToggleSet: (String, String) -> Unit,
    onStartRest: (Int, String) -> Unit
) {
    val doneCount = ex.sets.count { it.done }
    val spineFrac by animateFloatAsState(
        targetValue = if (ex.sets.isNotEmpty()) doneCount.toFloat() / ex.sets.size else 0f,
        animationSpec = motionSpring(state.animSpeed, state.curve),
        label = "spine${ex.id}"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(KineticColors.Cream)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(vertical = 16.dp)
                .width(4.dp)
                .fillMaxHeight()
                .background(KineticColors.InkDark.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(spineFrac)
                    .background(palette.deep)
            )
        }

        Column(modifier = Modifier.padding(start = 16.dp, end = 14.dp, top = 16.dp, bottom = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(KineticColors.Cream2)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("$codeLabel · ${ex.muscle.uppercase()}", color = KineticColors.InkDarkMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(ex.name, color = KineticColors.InkDark, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("${ex.sets.size} sets · ${ex.restSec}s rest", color = KineticColors.InkDarkMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KineticColors.InkDark.copy(alpha = 0.07f))
                        .clickable { onStartRest(ex.restSec, "Up Next: ${ex.name}") }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text("Rest ${ex.restSec}s", color = KineticColors.InkDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ex.sets.forEachIndexed { idx, set ->
                    val fillSweep by animateFloatAsState(
                        targetValue = if (set.done) 1f else 0f,
                        animationSpec = motionSpring(state.animSpeed, state.curve),
                        label = "setFill${set.id}"
                    )
                    val wLabel = if (set.weight % 1f == 0f) set.weight.toInt().toString() else set.weight.toString()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(KineticColors.Cream2)
                            .clickable { onToggleSet(ex.id, set.id) }
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .fillMaxWidth(fillSweep)
                                .background(Color(0xFF1A1918))
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (set.done) Color.White.copy(alpha = 0.14f) else KineticColors.InkDark.copy(alpha = 0.08f))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "SET ${idx + 1}",
                                        color = if (set.done) palette.bright else KineticColors.InkDark,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${set.reps} reps × $wLabel ${state.unit}",
                                    color = if (set.done) KineticColors.InkLight else KineticColors.InkDark,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (set.done) palette.bright else Color.Transparent)
                                    .border(1.5.dp, if (set.done) palette.bright else KineticColors.InkDark.copy(alpha = 0.22f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (set.done) {
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        val p = Path().apply {
                                            moveTo(size.width * 0.15f, size.height * 0.52f)
                                            lineTo(size.width * 0.42f, size.height * 0.78f)
                                            lineTo(size.width * 0.86f, size.height * 0.24f)
                                        }
                                        drawPath(p, color = KineticColors.InkDark, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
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
    palette: AccentPalette,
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
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(KineticColors.Cream)
                .clickable(onClick = onAddExercise)
                .padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Text("+ Add Exercise", color = KineticColors.InkDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF1C1B1A))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("EDITING ROUTINE", color = palette.bright, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            DarkField(
                value = routine.name,
                onValueChange = { onUpdateMeta(it, routine.focus) },
                modifier = Modifier.weight(1f)
            )
            if (canDeleteRoutine) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, Color(0x66E59890), CircleShape)
                        .clickable(onClick = onDeleteRoutine)
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text("Delete", color = Color(0xFFE59890), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        DarkField(
            value = routine.focus,
            onValueChange = { onUpdateMeta(routine.name, it) },
            modifier = Modifier.fillMaxWidth(),
            subtle = true
        )
    }

    routine.exercises.forEach { ex ->
        val firstSet = ex.sets.firstOrNull()
        val repsVal = firstSet?.reps ?: 10
        val weightVal = firstSet?.weight ?: 20f
        val supersetOptions = listOf("" to "Solo", "SS-A" to "SS-A", "SS-B" to "SS-B", "SS-C" to "SS-C")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(KineticColors.Cream)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                CreamField(
                    value = ex.name,
                    onValueChange = { onUpdateExercise(ex.copy(name = it)) },
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(KineticColors.Cream2)
                        .clickable { onDeleteExercise(ex.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", color = KineticColors.InkDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                MiniNumEditor("SETS", "${ex.sets.size}", Modifier.weight(1f)) { txt ->
                    val count = (txt.toIntOrNull() ?: 1).coerceIn(1, 10)
                    val updatedSets = List(count) { i ->
                        ex.sets.getOrNull(i) ?: ExerciseSet("${ex.id}-s$i", repsVal, weightVal, false)
                    }
                    onUpdateExercise(ex.copy(sets = updatedSets))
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
                    val rs = (txt.toIntOrNull() ?: 60).coerceIn(15, 300)
                    onUpdateExercise(ex.copy(restSec = rs))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                supersetOptions.forEach { (code, lbl) ->
                    val active = ex.superset == code
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) KineticColors.InkDark else KineticColors.Cream2)
                            .clickable { onUpdateExercise(ex.copy(superset = code)) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lbl,
                            color = if (active) KineticColors.InkLight else KineticColors.InkDarkMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(KineticColors.Cream)
            .clickable(onClick = onDoneStart)
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("Done Editing · Start ${routine.name}", color = KineticColors.InkDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DarkPillButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xFF222120))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text(text, color = KineticColors.InkLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DarkField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, subtle: Boolean = false) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            color = if (subtle) KineticColors.InkLightMuted else KineticColors.InkLight,
            fontSize = if (subtle) 12.5.sp else 15.sp,
            fontWeight = if (subtle) FontWeight.Normal else FontWeight.SemiBold
        ),
        cursorBrush = SolidColor(KineticColors.InkLight),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 12.dp, vertical = 9.dp)
    )
}

@Composable
private fun CreamField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(color = KineticColors.InkDark, fontSize = 15.sp, fontWeight = FontWeight.Bold),
        cursorBrush = SolidColor(KineticColors.InkDark),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(KineticColors.Cream2)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    )
}

@Composable
private fun MiniNumEditor(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = KineticColors.InkDarkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(color = KineticColors.InkDark, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(KineticColors.InkDark),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(KineticColors.Cream2)
                .padding(vertical = 8.dp, horizontal = 4.dp)
        )
    }
}
