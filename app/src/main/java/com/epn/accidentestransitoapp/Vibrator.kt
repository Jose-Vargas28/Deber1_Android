package com.epn.accidentestransitoapp

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

fun vibrarTelefono(context: Context) {

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager =
            context.getSystemService(VibratorManager::class.java)
        val vibrator = vibratorManager.defaultVibrator

        vibrator.vibrate(
            VibrationEffect.createOneShot(
                5000,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )
    } else {
        val vibrator = context.getSystemService(Vibrator::class.java)

        vibrator.vibrate(
            VibrationEffect.createOneShot(
                5000,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )
    }
}
