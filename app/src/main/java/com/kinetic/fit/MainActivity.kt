package com.kinetic.fit

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.kinetic.fit.model.AppState
import com.kinetic.fit.model.AppTab
import com.kinetic.fit.model.ExerciseItem
import com.kinetic.fit.model.HeroMode
import com.kinetic.fit.model.StateStorage
import com.kinetic.fit.model.TrainMode
import com.kinetic.fit.model.WorkoutRoutine
import com.kinetic.fit.model.makeSets
import com.kinetic.fit.ui.components.DynamicPill
import com.kinetic.fit.ui.components.FluidDock
import com.kinetic.fit.ui.components.FullScreenRestOverlay
import com.kinetic.fit.ui.components.NativeFeedback
import com.kinetic.fit.ui.screens.SettingsScreen
import com.kinetic.fit.ui.screens.StepsScreen
import com.kinetic.fit.ui.screens.TrainScreen
import com.kinetic.fit.ui.screens.WaterScreen
import com.kinetic.fit.ui.theme.KineticColors
import com.kinetic.fit.ui.theme.motionTween
import com.kinetic.fit.ui.theme.paletteFor
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = AndroidColor.TRANSPARENT
        window.navigationBarColor = AndroidColor.parseColor("#141414")

        setContent {
            KineticNativeApp()
        }
    }
}

@Composable
fun KineticNativeApp() {
    val context = LocalContext.current
    val feedback = remember { NativeFeedback(context) }
    DisposableEffect(Unit) { onDispose { feedback.release() } }

    var state by remember { mutableStateOf(StateStorage.load(context)) }
    var profileBitmap by remember(state.profilePhotoPath) {
        mutableStateOf(loadBitmapSafe(state.profilePhotoPath))
    }

    var islandExpanded by remember { mutableStateOf(false) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    var showNewRoutineModal by remember { mutableStateOf(false) }
    var showAddExModal by remember { mutableStateOf(false) }

    var restActive by remember { mutableStateOf(false) }
    var restPaused by remember { mutableStateOf(false) }
    var restTotal by remember { mutableFloatStateOf(60f) }
    var restRemaining by remember { mutableFloatStateOf(60f) }
    var restNextLabel by remember { mutableStateOf("Up Next") }

    var simTime by remember { mutableFloatStateOf(0f) }
    var dialRipple by remember { mutableFloatStateOf(0f) }
    var sloshEnergy by remember { mutableFloatStateOf(0.14f) }
    var pourStreamTimer by remember { mutableFloatStateOf(0f) }

    fun updateState(transform: (AppState) -> AppState) {
        state = transform(state)
        StateStorage.save(context, state)
    }

    fun showToast(msg: String) {
        toastMsg = msg
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2100L)
            toastMsg = null
        }
    }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val stepSensor = sm?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                dialRipple = 1f
                updateState { it.copy(stepCount = it.stepCount + 1) }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (stepSensor != null) {
            runCatching { sm.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_UI) }
        }
        onDispose {
            runCatching { sm?.unregisterListener(listener) }
        }
    }

    LaunchedEffect(state.animSpeed, restActive, restPaused) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val realDt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    simTime += realDt * state.animSpeed
                    if (dialRipple > 0f) dialRipple = (dialRipple - realDt * 1.9f * state.animSpeed).coerceAtLeast(0f)
                    if (sloshEnergy > 0.14f) sloshEnergy = (sloshEnergy - realDt * 1.15f * state.animSpeed).coerceAtLeast(0.14f)
                    if (pourStreamTimer > 0f) pourStreamTimer = (pourStreamTimer - realDt * 1.4f * state.animSpeed).coerceAtLeast(0f)

                    if (restActive && !restPaused) {
                        restRemaining -= realDt
                        if (restRemaining <= 0f) {
                            restActive = false
                            feedback.playComplete(state.soundEnabled)
                            feedback.vibrate(state.hapticEnabled, 32L)
                            showToast("Rest complete — next set ready!")
                        }
                    }
                }
                lastNanos = frameNanos
            }
        }
    }

    LaunchedEffect(state.walking) {
        while (state.walking) {
            delay(650L)
            dialRipple = (dialRipple + 0.35f).coerceAtMost(1f)
            updateState { it.copy(stepCount = it.stepCount + (2..5).random()) }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val savedPath = copyAvatarToInternal(context, uri)
            if (savedPath != null) {
                updateState { it.copy(profilePhotoPath = savedPath) }
                feedback.playComplete(state.soundEnabled)
                showToast("Profile photo updated")
            }
        }
    }

    BackHandler(enabled = restActive || showNewRoutineModal || showAddExModal || (state.tab == AppTab.TRAIN && state.trainMode != TrainMode.LIST)) {
        when {
            restActive -> restActive = false
            showNewRoutineModal -> showNewRoutineModal = false
            showAddExModal -> showAddExModal = false
            state.tab == AppTab.TRAIN && state.trainMode != TrainMode.LIST -> updateState { it.copy(trainMode = TrainMode.LIST) }
        }
    }

    val palette = paletteFor(state.theme)
    val idlePillText = when {
        restActive -> {
            val s = ceil(restRemaining.coerceAtLeast(0f)).toInt()
            String.format("REST %02d:%02d", s / 60, s % 60)
        }
        state.walking -> "WALKING"
        else -> "KINETIC"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(KineticColors.BgDark)
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                DynamicPill(
                    expanded = islandExpanded,
                    idleText = idlePillText,
                    remainingWaterMl = (state.waterGoal - state.waterMl).coerceAtLeast(0),
                    palette = palette,
                    animSpeed = state.animSpeed,
                    curve = state.curve,
                    onToggle = {
                        feedback.playClick(state.soundEnabled)
                        islandExpanded = !islandExpanded
                    },
                    onQuickDrink = {
                        pourStreamTimer = 0.85f
                        sloshEnergy = 1.4f
                        feedback.playComplete(state.soundEnabled)
                        feedback.vibrate(state.hapticEnabled)
                        updateState { it.copy(waterMl = it.waterMl + 250, waterHistory = it.waterHistory + 250) }
                        islandExpanded = false
                        showToast("+250 ml logged from Pill")
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.clickable { updateState { it.copy(tab = AppTab.SETTINGS) } }
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(palette.bright, palette.deep)))
                            .border(1.5.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profileBitmap != null) {
                            Image(
                                bitmap = profileBitmap!!.asImageBitmap(),
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = state.profileName.firstOrNull()?.uppercase() ?: "A",
                                color = KineticColors.InkDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column {
                        Text(state.profileTagline.uppercase(), color = KineticColors.InkLightMuted, fontSize = 9.5.sp, letterSpacing = 1.2.sp)
                        Text(state.profileName.ifBlank { "Athlete" }, color = KineticColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (state.tab == AppTab.STEPS) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF232323))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .padding(4.dp)
                    ) {
                        listOf(HeroMode.DIAL to "Dial", HeroMode.AURA to "Aura").forEach { (mode, lbl) ->
                            val active = state.heroMode == mode
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) Color(0xFF3A3836) else Color.Transparent)
                                    .clickable {
                                        feedback.playClick(state.soundEnabled)
                                        updateState { it.copy(heroMode = mode) }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(lbl, color = if (active) KineticColors.InkLight else KineticColors.InkLightMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = state.tab,
                    transitionSpec = {
                        fadeIn(motionTween(280, state.animSpeed)) togetherWith fadeOut(motionTween(200, state.animSpeed))
                    },
                    label = "tabSwitch"
                ) { currentTab ->
                    when (currentTab) {
                        AppTab.STEPS -> StepsScreen(
                            state = state,
                            palette = palette,
                            simTime = simTime,
                            dialRipple = dialRipple,
                            onAddSteps = { amt ->
                                dialRipple = 1f
                                feedback.playClick(state.soundEnabled)
                                if (amt >= 500) feedback.vibrate(state.hapticEnabled)
                                updateState { it.copy(stepCount = it.stepCount + amt) }
                            },
                            onToggleWalk = {
                                feedback.playComplete(state.soundEnabled)
                                updateState { it.copy(walking = !it.walking) }
                            },
                            onDragAura = { x, y ->
                                updateState { it.copy(auraOrbX = x, auraOrbY = y) }
                            }
                        )

                        AppTab.TRAIN -> TrainScreen(
                            state = state,
                            palette = palette,
                            onOpenNewRoutineModal = {
                                feedback.playClick(state.soundEnabled)
                                showNewRoutineModal = true
                            },
                            onOpenAddExerciseModal = {
                                feedback.playClick(state.soundEnabled)
                                showAddExModal = true
                            },
                            onStartRoutine = { id ->
                                feedback.playComplete(state.soundEnabled)
                                updateState { it.copy(activeRoutineId = id, trainMode = TrainMode.WORKOUT) }
                            },
                            onEditRoutine = { id ->
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(activeRoutineId = id, trainMode = TrainMode.EDIT) }
                            },
                            onBackToList = {
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(trainMode = TrainMode.LIST) }
                            },
                            onResetRoutineSession = { rtId ->
                                feedback.playClick(state.soundEnabled)
                                updateState { s ->
                                    s.copy(routines = s.routines.map { rt ->
                                        if (rt.id == rtId) rt.copy(exercises = rt.exercises.map { ex ->
                                            ex.copy(sets = ex.sets.map { st -> st.copy(done = false) })
                                        }) else rt
                                    })
                                }
                                showToast("Session reset")
                            },
                            onDeleteRoutine = { rtId ->
                                feedback.playClick(state.soundEnabled)
                                updateState { s ->
                                    val filtered = s.routines.filterNot { it.id == rtId }
                                    s.copy(
                                        routines = filtered,
                                        activeRoutineId = filtered.firstOrNull()?.id ?: "",
                                        trainMode = TrainMode.LIST
                                    )
                                }
                                showToast("Routine deleted")
                            },
                            onUpdateRoutineMeta = { rtId, name, focus ->
                                updateState { s ->
                                    s.copy(routines = s.routines.map { rt ->
                                        if (rt.id == rtId) rt.copy(name = name, focus = focus) else rt
                                    })
                                }
                            },
                            onUpdateExercise = { rtId, updatedEx ->
                                updateState { s ->
                                    s.copy(routines = s.routines.map { rt ->
                                        if (rt.id == rtId) rt.copy(exercises = rt.exercises.map { ex ->
                                            if (ex.id == updatedEx.id) updatedEx else ex
                                        }) else rt
                                    })
                                }
                            },
                            onDeleteExercise = { rtId, exId ->
                                feedback.playClick(state.soundEnabled)
                                updateState { s ->
                                    s.copy(routines = s.routines.map { rt ->
                                        if (rt.id == rtId) rt.copy(exercises = rt.exercises.filterNot { it.id == exId }) else rt
                                    })
                                }
                                showToast("Exercise removed")
                            },
                            onToggleSet = { rtId, exId, setId ->
                                val rt = state.routines.find { it.id == rtId }
                                val ex = rt?.exercises?.find { it.id == exId }
                                val wasDone = ex?.sets?.find { it.id == setId }?.done ?: false
                                val nowDone = !wasDone

                                feedback.playComplete(state.soundEnabled)
                                if (nowDone) feedback.vibrate(state.hapticEnabled, 20L)

                                updateState { s ->
                                    s.copy(routines = s.routines.map { r ->
                                        if (r.id == rtId) r.copy(exercises = r.exercises.map { e ->
                                            if (e.id == exId) e.copy(sets = e.sets.map { st ->
                                                if (st.id == setId) st.copy(done = nowDone) else st
                                            }) else e
                                        }) else r
                                    })
                                }

                                if (nowDone && rt != null && ex != null) {
                                    if (ex.superset.isNotBlank()) {
                                        val partners = rt.exercises.filter { it.superset == ex.superset }
                                        val idx = partners.indexOfFirst { it.id == ex.id }
                                        if (idx in 0 until partners.lastIndex) {
                                            showToast("Superset → Switch to ${partners[idx + 1].name}")
                                            return@TrainScreen
                                        }
                                    }
                                    restTotal = ex.restSec.toFloat().coerceAtLeast(15f)
                                    restRemaining = restTotal
                                    restPaused = false
                                    restNextLabel = "Up Next: ${ex.name}"
                                    restActive = true
                                }
                            },
                            onStartRest = { secs, label ->
                                feedback.playClick(state.soundEnabled)
                                restTotal = secs.toFloat().coerceAtLeast(15f)
                                restRemaining = restTotal
                                restPaused = false
                                restNextLabel = label
                                restActive = true
                            }
                        )

                        AppTab.WATER -> WaterScreen(
                            state = state,
                            palette = palette,
                            simTime = simTime,
                            sloshEnergy = sloshEnergy,
                            pourStreamTimer = pourStreamTimer,
                            onPour = { amt ->
                                pourStreamTimer = 0.85f
                                sloshEnergy = (sloshEnergy + 1f).coerceAtMost(1.6f)
                                feedback.playComplete(state.soundEnabled)
                                feedback.vibrate(state.hapticEnabled)
                                updateState { it.copy(waterMl = it.waterMl + amt, waterHistory = it.waterHistory + amt) }
                            },
                            onUndo = {
                                val last = state.waterHistory.lastOrNull() ?: return@WaterScreen
                                sloshEnergy = 0.6f
                                feedback.playClick(state.soundEnabled)
                                updateState {
                                    it.copy(
                                        waterMl = (it.waterMl - last).coerceAtLeast(0),
                                        waterHistory = it.waterHistory.dropLast(1)
                                    )
                                }
                                showToast("Undid $last ml")
                            },
                            onToggleReminder = {
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(waterReminderOn = !it.waterReminderOn) }
                            },
                            onSetInterval = { mins ->
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(waterReminderMins = mins, waterReminderOn = true) }
                            },
                            onPreviewPing = {
                                feedback.playComplete(state.soundEnabled)
                                feedback.vibrate(state.hapticEnabled, 24L)
                                islandExpanded = true
                            }
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            state = state,
                            palette = palette,
                            profileBitmap = profileBitmap,
                            simTime = simTime,
                            onPickPhoto = { photoPicker.launch("image/*") },
                            onUpdateProfile = { name, tag -> updateState { it.copy(profileName = name, profileTagline = tag) } },
                            onSetSpeed = { sp -> updateState { it.copy(animSpeed = sp) } },
                            onSetCurve = { c ->
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(curve = c) }
                            },
                            onSetTheme = { t ->
                                feedback.playComplete(state.soundEnabled)
                                updateState { it.copy(theme = t) }
                            },
                            onAdjustStepGoal = { delta ->
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(stepGoal = (it.stepGoal + delta).coerceIn(2000, 30000)) }
                            },
                            onAdjustWaterGoal = { delta ->
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(waterGoal = (it.waterGoal + delta).coerceIn(1000, 5000)) }
                            },
                            onToggleSound = { updateState { it.copy(soundEnabled = !it.soundEnabled) } },
                            onToggleHaptic = {
                                updateState { it.copy(hapticEnabled = !it.hapticEnabled) }
                                feedback.vibrate(true)
                            },
                            onToggleUnit = {
                                feedback.playClick(state.soundEnabled)
                                updateState { it.copy(unit = if (it.unit == "kg") "lb" else "kg") }
                            }
                        )
                    }
                }
            }
        }

        FluidDock(
            activeTab = state.tab,
            animSpeed = state.animSpeed,
            curve = state.curve,
            onSelect = { next ->
                if (next != state.tab) {
                    feedback.playClick(state.soundEnabled)
                    updateState { it.copy(tab = next) }
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        AnimatedVisibility(
            visible = toastMsg != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 96.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF1A1918))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(toastMsg.orEmpty(), color = KineticColors.InkLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        FullScreenRestOverlay(
            visible = restActive,
            remainingSec = restRemaining,
            totalSec = restTotal,
            paused = restPaused,
            nextLabel = restNextLabel,
            simTime = simTime,
            palette = palette,
            animSpeed = state.animSpeed,
            onAdjust = { delta ->
                feedback.playClick(state.soundEnabled)
                restRemaining = (restRemaining + delta).coerceAtLeast(5f)
                if (restRemaining > restTotal) restTotal = restRemaining
            },
            onTogglePause = {
                feedback.playClick(state.soundEnabled)
                restPaused = !restPaused
            },
            onSkip = {
                feedback.playClick(state.soundEnabled)
                restActive = false
            }
        )

        if (showNewRoutineModal) {
            NewRoutineSheet(
                onDismiss = { showNewRoutineModal = false },
                onCreate = { name, focus ->
                    val newRt = WorkoutRoutine(
                        id = "rt-${System.currentTimeMillis()}",
                        name = name,
                        focus = focus.ifBlank { "Custom Split" },
                        exercises = emptyList()
                    )
                    updateState {
                        it.copy(
                            routines = it.routines + newRt,
                            activeRoutineId = newRt.id,
                            trainMode = TrainMode.EDIT
                        )
                    }
                    feedback.playComplete(state.soundEnabled)
                    showNewRoutineModal = false
                    showToast("$name created — add exercises!")
                }
            )
        }

        if (showAddExModal) {
            AddExerciseSheet(
                unit = state.unit,
                onDismiss = { showAddExModal = false },
                onAdd = { name, muscle, setsCount, reps, weight, restSec, superset ->
                    val rtId = state.activeRoutineId
                    val newEx = ExerciseItem(
                        id = "ex-${System.currentTimeMillis()}",
                        name = name,
                        muscle = muscle.ifBlank { "Custom" },
                        superset = superset,
                        restSec = restSec,
                        sets = makeSets(setsCount, reps, weight, "s${System.currentTimeMillis()}")
                    )
                    updateState { s ->
                        s.copy(routines = s.routines.map { rt ->
                            if (rt.id == rtId) rt.copy(exercises = rt.exercises + newEx) else rt
                        })
                    }
                    feedback.playComplete(state.soundEnabled)
                    showAddExModal = false
                    showToast("$name added")
                }
            )
        }
    }
}

@Composable
private fun NewRoutineSheet(onDismiss: () -> Unit, onCreate: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var focus by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8080808))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
                .background(KineticColors.Cream)
                .clickable(enabled = false) {}
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("NEW EXERCISE ROUTINE", color = KineticColors.InkDarkMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            ModalInput("Routine Name (e.g., Upper Power)", name) { name = it }
            ModalInput("Focus Tag (e.g., Hypertrophy Split)", focus) { focus = it }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(KineticColors.InkDark)
                    .clickable { if (name.isNotBlank()) onCreate(name.trim(), focus.trim()) }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Create Routine", color = KineticColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AddExerciseSheet(
    unit: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, Int, Float, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("") }
    var setsStr by remember { mutableStateOf("3") }
    var repsStr by remember { mutableStateOf("12") }
    var weightStr by remember { mutableStateOf("25") }
    var restStr by remember { mutableStateOf("60") }
    var superset by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8080808))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
                .background(KineticColors.Cream)
                .clickable(enabled = false) {}
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text("ADD CUSTOM EXERCISE", color = KineticColors.InkDarkMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            ModalInput("Exercise Name", name) { name = it }
            ModalInput("Muscle Focus", muscle) { muscle = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModalInput("Sets", setsStr, Modifier.weight(1f), numeric = true) { setsStr = it }
                ModalInput("Reps", repsStr, Modifier.weight(1f), numeric = true) { repsStr = it }
                ModalInput("Load ($unit)", weightStr, Modifier.weight(1f), numeric = true) { weightStr = it }
                ModalInput("Rest (s)", restStr, Modifier.weight(1f), numeric = true) { restStr = it }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("" to "Solo", "SS-A" to "SS-A", "SS-B" to "SS-B", "SS-C" to "SS-C").forEach { (code, lbl) ->
                    val active = superset == code
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (active) KineticColors.InkDark else KineticColors.Cream2)
                            .clickable { superset = code }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lbl, color = if (active) KineticColors.InkLight else KineticColors.InkDarkMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(KineticColors.InkDark)
                    .clickable {
                        if (name.isNotBlank()) {
                            onAdd(
                                name.trim(),
                                muscle.trim(),
                                (setsStr.toIntOrNull() ?: 3).coerceIn(1, 10),
                                (repsStr.toIntOrNull() ?: 12).coerceIn(1, 60),
                                (weightStr.toFloatOrNull() ?: 0f).coerceIn(0f, 400f),
                                (restStr.toIntOrNull() ?: 60).coerceIn(15, 300),
                                superset
                            )
                        }
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Add to Routine", color = KineticColors.InkLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ModalInput(
    placeholder: String,
    value: String,
    modifier: Modifier = Modifier,
    numeric: Boolean = false,
    onValueChange: (String) -> Unit
) {
    Column(modifier = modifier) {
        Text(placeholder.uppercase(), color = KineticColors.InkDarkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
            textStyle = TextStyle(color = KineticColors.InkDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            cursorBrush = SolidColor(KineticColors.InkDark),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(KineticColors.Cream2)
                .padding(horizontal = 12.dp, vertical = 11.dp)
        )
    }
}

private fun copyAvatarToInternal(context: Context, uri: Uri): String? {
    return try {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        val decoded = BitmapFactory.decodeStream(input)
        input.close()
        if (decoded == null) return null
        val scaled = Bitmap.createScaledBitmap(decoded, 256, 256, true)
        val outFile = File(context.filesDir, "profile_avatar.jpg")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
        }
        outFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

private fun loadBitmapSafe(path: String?): Bitmap? {
    if (path.isNullOrBlank()) return null
    return try {
        val f = File(path)
        if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
    } catch (_: Exception) {
        null
    }
}
