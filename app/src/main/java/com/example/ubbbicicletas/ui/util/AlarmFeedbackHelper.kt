package com.example.ubbbicicletas.ui.util

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Reproduce un pulso de alarma sonora + vibración corta para alertar al guardia más cercano.
 */
object AlarmFeedbackHelper {

    private val mainHandler = Handler(Looper.getMainLooper())

    fun triggerAlarmPulse(context: Context) {
        // Pulso sonoro de alerta (sin requerir permisos especiales) y liberación segura del recurso
        runCatching {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 90)
            toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 420)
            mainHandler.postDelayed({ runCatching { toneGen.release() } }, 550L)
        }

        // Vibración de alerta
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return@runCatching

            if (!vibrator.hasVibrator()) return@runCatching

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0L, 260L, 120L, 260L)
                val amplitudes = intArrayOf(0, 220, 0, 220)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0L, 260L, 120L, 260L), -1)
            }
        }
    }
}
