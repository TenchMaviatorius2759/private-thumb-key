package com.dessalines.thumbkey.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.hypot

private const val PRESS_ALPHA = 0.14f
private const val MIN_VISIBLE_ALPHA = 0.001f
private const val INITIAL_RADIUS_FRACTION = 0.22f
private const val EXPAND_DURATION_MS = 225
private const val FADE_DURATION_MS = 150

internal val DefaultComposeRipple: IndicationNodeFactory = composeRipple()

fun composeRipple(
    bounded: Boolean = true,
    color: Color = Color.Unspecified,
): IndicationNodeFactory = ComposeRippleIndication(bounded = bounded, color = color)

internal fun clampRippleOrigin(
    originX: Float,
    originY: Float,
    width: Float,
    height: Float,
): Pair<Float, Float> {
    if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) {
        return 0f to 0f
    }
    val safeX = if (originX.isFinite()) originX.coerceIn(0f, width) else width * 0.5f
    val safeY = if (originY.isFinite()) originY.coerceIn(0f, height) else height * 0.5f
    return safeX to safeY
}

internal fun rippleTargetRadius(
    width: Float,
    height: Float,
    originX: Float,
    originY: Float,
): Float {
    if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) {
        return 0f
    }
    val (cx, cy) = clampRippleOrigin(originX, originY, width, height)
    val dx = maxOf(cx, width - cx)
    val dy = maxOf(cy, height - cy)
    return hypot(dx, dy)
}

private class ComposeRippleIndication(
    private val bounded: Boolean,
    private val color: Color,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        ComposeRippleNode(
            interactionSource = interactionSource,
            bounded = bounded,
            color = color,
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ComposeRippleIndication) return false
        return bounded == other.bounded && color == other.color
    }

    override fun hashCode(): Int = 31 * bounded.hashCode() + color.hashCode()
}

private class ComposeRippleNode(
    private val interactionSource: InteractionSource,
    private val bounded: Boolean,
    private val color: Color,
) : Modifier.Node(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {
    private val radiusProgress = Animatable(0f)
    private val alpha = Animatable(0f)
    private var origin: Offset = Offset.Unspecified
    private var activePress: PressInteraction.Press? = null
    private var radiusJob: Job? = null
    private var alphaJob: Job? = null

    override fun onAttach() {
        activePress = null
        origin = Offset.Unspecified
        coroutineScope.launch {
            alpha.snapTo(0f)
            radiusProgress.snapTo(0f)
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> startPress(interaction)
                    is PressInteraction.Release -> endPress(interaction.press)
                    is PressInteraction.Cancel -> endPress(interaction.press)
                }
            }
        }
    }

    override fun onDetach() {
        activePress = null
        radiusJob = null
        alphaJob = null
    }

    private fun startPress(press: PressInteraction.Press) {
        activePress = press
        origin = press.pressPosition
        radiusJob?.cancel()
        alphaJob?.cancel()
        invalidateDraw()
        alphaJob =
            coroutineScope.launch {
                alpha.snapTo(PRESS_ALPHA)
            }
        radiusJob =
            coroutineScope.launch {
                radiusProgress.snapTo(INITIAL_RADIUS_FRACTION)
                radiusProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = EXPAND_DURATION_MS, easing = FastOutSlowInEasing),
                )
            }
    }

    private fun endPress(press: PressInteraction.Press) {
        if (activePress != null && activePress != press) return
        activePress = null
        alphaJob?.cancel()
        alphaJob =
            coroutineScope.launch {
                alpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = FADE_DURATION_MS),
                )
                if (activePress == null) {
                    radiusJob?.cancel()
                    radiusProgress.snapTo(0f)
                }
            }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val currentAlpha = alpha.value
        if (currentAlpha <= MIN_VISIBLE_ALPHA) return
        val currentProgress = radiusProgress.value
        if (currentProgress <= 0f) return
        val baseColor =
            if (color != Color.Unspecified) {
                color
            } else {
                currentValueOf(LocalContentColor)
            }
        val (cx, cy) = clampRippleOrigin(origin.x, origin.y, size.width, size.height)
        val targetRadius = rippleTargetRadius(size.width, size.height, cx, cy)
        if (targetRadius <= 0f) return
        val radius = targetRadius * currentProgress
        val rippleColor = baseColor.copy(alpha = baseColor.alpha * currentAlpha)
        if (bounded) {
            clipRect {
                drawCircle(
                    color = rippleColor,
                    radius = radius,
                    center = Offset(cx, cy),
                )
            }
        } else {
            drawCircle(
                color = rippleColor,
                radius = radius,
                center = Offset(cx, cy),
            )
        }
    }
}
