package com.dessalines.thumbkey.utils

import android.view.HapticFeedbackConstants
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The precise slide mode of this fork: the spacebar and backspace slides move one character
// per fixed step of the finger, in dp so it's the same on every screen, and tick on each.

/** Finger travel per character: 16 dp at the lowest sensitivity, 4 dp at the highest. */
fun preciseSlideStep(sensitivity: Int): Dp = (16f - 0.24f * (sensitivity - 1)).coerceIn(4f, 16f).dp

/** The whole characters `offsetX` covers, toward zero. The rest carries over to the next move. */
fun preciseSlideSteps(
    offsetX: Float,
    stepPx: Float,
): Int = (offsetX / stepPx).toInt()

/** A short, crisp tick, felt more clearly than the text handle's. */
const val PRECISE_SLIDE_HAPTIC = HapticFeedbackConstants.CLOCK_TICK
