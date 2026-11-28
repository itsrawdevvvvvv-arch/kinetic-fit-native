package com.kinetic.fit.model

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

enum class AppTab { STEPS, TRAIN, WATER, SETTINGS }
enum class HeroMode { DIAL, AURA }
enum class TrainMode { LIST, WORKOUT, EDIT }
enum class AccentThemeId { ESPRESSO, SAGE, CLAY, GLACIER }
enum class MotionCurveId { BOUNCY, SILKY, SNAPPY }

data class ExerciseSet(
    val id: String,
    val reps: Int,
    val weight: Float,
    val done: Boolean = false
)

data class ExerciseItem(
    val id: String,
    val name: String,
    val muscle: String,
    val superset: String = "",
    val restSec: Int = 60,
    val sets: List<ExerciseSet>
)

data class WorkoutRoutine(
    val id: String,
    val name: String,
    val focus: String,
    val exercises: List<ExerciseItem>
)

data class AppState(
    val tab: AppTab = AppTab.STEPS,
    val heroMode: HeroMode = HeroMode.DIAL,
    val trainMode: TrainMode = TrainMode.LIST,
    val activeRoutineId: String = "rt-push",
    val profileName: String = "Aarav",
    val profileTagline: String = "Daily Kinetic",
    val profilePhotoPath: String? = null,
    val animSpeed: Float = 1.0f,
    val curve: MotionCurveId = MotionCurveId.BOUNCY,
    val theme: AccentThemeId = AccentThemeId.ESPRESSO,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val unit: String = "kg",
    val stepGoal: Int = 10000,
    val waterGoal: Int = 2500,
    val stepCount: Int = 6420,
    val weekSteps: List<Int> = listOf(7200, 8950, 6100, 10400, 7800, 8120, 6420),
    val walking: Boolean = false,
    val auraOrbX: Float = 0.30f,
    val auraOrbY: Float = -0.25f,
    val waterMl: Int = 1250,
    val waterHistory: List<Int> = listOf(250, 500, 250, 250),
    val waterReminderOn: Boolean = true,
    val waterReminderMins: Int = 45,
    val routines: List<WorkoutRoutine> = defaultRoutines()
)

fun makeSets(count: Int, reps: Int, weight: Float, prefix: String): List<ExerciseSet> =
    List(count) { i -> ExerciseSet(id = "$prefix-${i + 1}", reps = reps, weight = weight, done = false) }

fun defaultRoutines(): List<WorkoutRoutine> = listOf(
    WorkoutRoutine(
        id = "rt-push",
        name = "Push",
        focus = "Chest · Shoulders · Triceps",
        exercises = listOf(
            ExerciseItem("ex-p1", "Incline Dumbbell Press", "Upper Chest", "SS-A", 75, makeSets(3, 10, 30f, "p1")),
            ExerciseItem("ex-p2", "Lateral Raises", "Side Delts", "SS-A", 75, makeSets(3, 15, 10f, "p2")),
            ExerciseItem("ex-p3", "Overhead Tricep Extension", "Triceps", "", 60, makeSets(3, 12, 20f, "p3"))
        )
    ),
    WorkoutRoutine(
        id = "rt-pull",
        name = "Pull",
        focus = "Back · Rear Delts · Biceps",
        exercises = listOf(
            ExerciseItem("ex-l1", "Weighted Pull-Ups", "Lats", "", 90, makeSets(3, 8, 10f, "l1")),
            ExerciseItem("ex-l2", "Single-Arm Cable Row", "Mid Back", "SS-A", 60, makeSets(3, 12, 25f, "l2")),
            ExerciseItem("ex-l3", "Incline Hammer Curls", "Biceps", "SS-A", 60, makeSets(3, 12, 14f, "l3"))
        )
    ),
    WorkoutRoutine(
        id = "rt-legs",
        name = "Legs",
        focus = "Quads · Hamstrings · Calves",
        exercises = listOf(
            ExerciseItem("ex-g1", "Barbell Back Squat", "Quads & Glutes", "", 120, makeSets(4, 8, 80f, "g1")),
            ExerciseItem("ex-g2", "Romanian Deadlift", "Hamstrings", "SS-A", 75, makeSets(3, 10, 60f, "g2")),
            ExerciseItem("ex-g3", "Standing Calf Raise", "Calves", "SS-A", 75, makeSets(3, 15, 40f, "g3"))
        )
    )
)

object StateStorage {
    private const val PREFS = "kinetic_native_prefs"
    private const val KEY = "state_json_v1"

    fun save(context: Context, s: AppState) {
        try {
            val root = JSONObject().apply {
                put("profileName", s.profileName)
                put("profileTagline", s.profileTagline)
                put("profilePhotoPath", s.profilePhotoPath ?: "")
                put("animSpeed", s.animSpeed.toDouble())
                put("curve", s.curve.name)
                put("theme", s.theme.name)
                put("soundEnabled", s.soundEnabled)
                put("hapticEnabled", s.hapticEnabled)
                put("unit", s.unit)
                put("stepGoal", s.stepGoal)
                put("waterGoal", s.waterGoal)
                put("stepCount", s.stepCount)
                put("auraOrbX", s.auraOrbX.toDouble())
                put("auraOrbY", s.auraOrbY.toDouble())
                put("waterMl", s.waterMl)
                put("waterReminderOn", s.waterReminderOn)
                put("waterReminderMins", s.waterReminderMins)
                put("routines", JSONArray().apply {
                    s.routines.forEach { rt ->
                        put(JSONObject().apply {
                            put("id", rt.id)
                            put("name", rt.name)
                            put("focus", rt.focus)
                            put("exercises", JSONArray().apply {
                                rt.exercises.forEach { ex ->
                                    put(JSONObject().apply {
                                        put("id", ex.id)
                                        put("name", ex.name)
                                        put("muscle", ex.muscle)
                                        put("superset", ex.superset)
                                        put("restSec", ex.restSec)
                                        put("sets", JSONArray().apply {
                                            ex.sets.forEach { st ->
                                                put(JSONObject().apply {
                                                    put("id", st.id)
                                                    put("reps", st.reps)
                                                    put("weight", st.weight.toDouble())
                                                    put("done", st.done)
                                                })
                                            }
                                        })
                                    })
                                }
                            })
                        })
                    }
                })
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY, root.toString())
                .apply()
        } catch (_: Exception) {}
    }

    fun load(context: Context): AppState {
        return try {
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
                ?: return AppState()
            val o = JSONObject(raw)
            val rArr = o.optJSONArray("routines")
            val routines = mutableListOf<WorkoutRoutine>()
            if (rArr != null) {
                for (i in 0 until rArr.length()) {
                    val ro = rArr.getJSONObject(i)
                    val exArr = ro.optJSONArray("exercises") ?: JSONArray()
                    val exList = mutableListOf<ExerciseItem>()
                    for (j in 0 until exArr.length()) {
                        val eo = exArr.getJSONObject(j)
                        val sArr = eo.optJSONArray("sets") ?: JSONArray()
                        val sets = mutableListOf<ExerciseSet>()
                        for (k in 0 until sArr.length()) {
                            val so = sArr.getJSONObject(k)
                            sets.add(
                                ExerciseSet(
                                    id = so.optString("id", "s-$k"),
                                    reps = so.optInt("reps", 10),
                                    weight = so.optDouble("weight", 20.0).toFloat(),
                                    done = so.optBoolean("done", false)
                                )
                            )
                        }
                        exList.add(
                            ExerciseItem(
                                id = eo.optString("id", "ex-$j"),
                                name = eo.optString("name", "Exercise"),
                                muscle = eo.optString("muscle", "Strength"),
                                superset = eo.optString("superset", ""),
                                restSec = eo.optInt("restSec", 60),
                                sets = sets
                            )
                        )
                    }
                    routines.add(
                        WorkoutRoutine(
                            id = ro.optString("id", "rt-$i"),
                            name = ro.optString("name", "Routine"),
                            focus = ro.optString("focus", "Custom Split"),
                            exercises = exList
                        )
                    )
                }
            }
            val photoPath = o.optString("profilePhotoPath", "").ifBlank { null }
            AppState(
                profileName = o.optString("profileName", "Aarav"),
                profileTagline = o.optString("profileTagline", "Daily Kinetic"),
                profilePhotoPath = photoPath,
                animSpeed = o.optDouble("animSpeed", 1.0).toFloat().coerceIn(0.3f, 2.0f),
                curve = runCatching { MotionCurveId.valueOf(o.optString("curve", "BOUNCY")) }.getOrDefault(MotionCurveId.BOUNCY),
                theme = runCatching { AccentThemeId.valueOf(o.optString("theme", "ESPRESSO")) }.getOrDefault(AccentThemeId.ESPRESSO),
                soundEnabled = o.optBoolean("soundEnabled", true),
                hapticEnabled = o.optBoolean("hapticEnabled", true),
                unit = o.optString("unit", "kg"),
                stepGoal = o.optInt("stepGoal", 10000),
                waterGoal = o.optInt("waterGoal", 2500),
                stepCount = o.optInt("stepCount", 6420),
                auraOrbX = o.optDouble("auraOrbX", 0.30).toFloat(),
                auraOrbY = o.optDouble("auraOrbY", -0.25).toFloat(),
                waterMl = o.optInt("waterMl", 1250),
                waterReminderOn = o.optBoolean("waterReminderOn", true),
                waterReminderMins = o.optInt("waterReminderMins", 45),
                routines = if (routines.isNotEmpty()) routines else defaultRoutines()
            )
        } catch (_: Exception) {
            AppState()
        }
    }
}
