package com.dessalines.thumbkey.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.math.hypot

class ComposeRippleTest {
    @Test
    fun targetRadiusFromCenterCoversCorners() {
        val radius = rippleTargetRadius(width = 100f, height = 60f, originX = 50f, originY = 30f)
        assertEquals(hypot(50f, 30f), radius, 0.001f)
    }

    @Test
    fun targetRadiusFromCornerReachesOppositeCorner() {
        val radius = rippleTargetRadius(width = 120f, height = 50f, originX = 0f, originY = 0f)
        assertEquals(hypot(120f, 50f), radius, 0.001f)
    }

    @Test
    fun nonFiniteOriginFallsBackToCenter() {
        val (cx, cy) = clampRippleOrigin(Float.NaN, Float.POSITIVE_INFINITY, 80f, 40f)
        assertEquals(40f, cx, 0.001f)
        assertEquals(20f, cy, 0.001f)
        assertEquals(
            hypot(40f, 20f),
            rippleTargetRadius(80f, 40f, Float.NaN, Float.NEGATIVE_INFINITY),
            0.001f,
        )
    }

    @Test
    fun outOfBoundsOriginClampsToSurfaceEdges() {
        val (cx, cy) = clampRippleOrigin(-25f, 300f, 100f, 60f)
        assertEquals(0f, cx, 0.001f)
        assertEquals(60f, cy, 0.001f)
    }

    @Test
    fun nonPositiveOrNonFiniteBoundsReturnZero() {
        assertEquals(0f, rippleTargetRadius(0f, 50f, 10f, 10f), 0.001f)
        assertEquals(0f, rippleTargetRadius(50f, -1f, 10f, 10f), 0.001f)
        assertEquals(0f, rippleTargetRadius(Float.NaN, 50f, 10f, 10f), 0.001f)
        assertEquals(0f, rippleTargetRadius(Float.POSITIVE_INFINITY, 50f, 10f, 10f), 0.001f)
        assertEquals(0f to 0f, clampRippleOrigin(10f, 10f, 0f, 50f))
    }

    @Test
    fun composeRippleIndicationEqualityFollowsBoundedAndColor() {
        val a = composeRipple(bounded = true, color = Color.Red)
        val b = composeRipple(bounded = true, color = Color.Red)
        val c = composeRipple(bounded = false, color = Color.Red)
        val d = composeRipple(bounded = true, color = Color.Blue)

        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
        assertNotEquals(a, c)
        assertNotEquals(a, d)
    }
}
