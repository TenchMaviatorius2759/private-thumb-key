package com.dessalines.thumbkey.utils

import android.view.HapticFeedbackConstants
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun preciseSlideStep(sensitivity: Int): Dp = (16f - 0.24f * (sensitivity - 1)).coerceIn(4f, 16f).dp

fun preciseSlideSteps(
    offsetX: Float,
    stepPx: Float,
): Int = (offsetX / stepPx).toInt()

const val PRECISE_SLIDE_HAPTIC = HapticFeedbackConstants.CLOCK_TICK
