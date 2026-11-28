package com.kinetic.fit.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class NativeFeedback(private val context: Context) {
    private val toneGen: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_SYSTEM, 35)
    }.getOrNull()

    fun vibrate(enabled: Boolean, ms: Long = 16L) {
        if (!enabled) return
        try {
            val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(ms.coerceIn(8L, 80L), VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(ms.coerceIn(8L, 80L))
            }
        } catch (_: Exception) {}
    }

    fun playClick(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 28) }
    }

    fun playComplete(enabled: Boolean) {
        if (!enabled) return
        runCatching { toneGen?.startTone(ToneGenerator.TONE_PROP_ACK, 70) }
    }

    fun release() {
        runCatching { toneGen?.release() }
    }
}
