package com.dessalines.thumbkey.ui.components.keyboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.ClipboardItem
import kotlin.math.ceil

const val CLIPBOARD_UNDO_TIMEOUT_MILLIS = 5_000

data class ClipboardUndo(
    val items: List<ClipboardItem>,
    val token: Long = System.nanoTime(),
) {
    fun remainingMillis(): Long = (CLIPBOARD_UNDO_TIMEOUT_MILLIS - (System.nanoTime() - token) / 1_000_000).coerceAtLeast(0)

    fun plus(more: List<ClipboardItem>): ClipboardUndo {
        val ids = items.map { it.id }.toSet()
        return ClipboardUndo(items + more.filter { it.id !in ids })
    }
}

@Composable
fun ClipboardUndoBar(
    undo: ClipboardUndo?,
    onUndo: (ClipboardUndo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val last = remember { LastUndoCount() }
    if (undo != null) last.value = undo.items.size

    AnimatedVisibility(
        visible = undo != null,
        modifier = modifier,
        enter =
            slideInVertically(animationSpec = ClipboardMotion.spatialIntOffset()) { it / 2 } +
                fadeIn(animationSpec = ClipboardMotion.effectsFloat()),
        exit =
            slideOutVertically(animationSpec = tween(150)) { it / 3 } +
                fadeOut(animationSpec = tween(150)),
    ) {
        val remaining = remember { Animatable(0f) }

        LaunchedEffect(undo?.token) {
            val duration = undo?.remainingMillis() ?: 0L
            remaining.snapTo(duration.toFloat() / CLIPBOARD_UNDO_TIMEOUT_MILLIS)
            remaining.animateTo(
                targetValue = 0f,
                animationSpec = tween(duration.toInt(), easing = LinearEasing),
            )
        }

        val count = last.value
        val message =
            if (count == 1) {
                stringResource(R.string.clipboard_item_deleted)
            } else {
                pluralStringResource(R.plurals.clipboard_items_deleted, count, count)
            }

        val colors = MaterialTheme.colorScheme
        val background = colors.inverseSurface
        val content = colors.readableOn(background, colors.inverseOnSurface)
        val accent = colors.readableOn(background, colors.inversePrimary, minimum = 3.0)

        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
            color = background,
            contentColor = content,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier =
                    Modifier
                        .heightIn(min = 46.dp)
                        .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UndoCountdown(
                    remaining = { remaining.value },
                    color = content,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { undo?.let(onUndo) }, enabled = undo != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Undo,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.clipboard_undo),
                        color = accent,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun UndoCountdown(
    remaining: () -> Float,
    color: Color,
) {
    val fraction = remaining()
    val seconds = ceil(fraction * CLIPBOARD_UNDO_TIMEOUT_MILLIS / 1000f).toInt().coerceAtLeast(1)
    Box(
        modifier = Modifier.size(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val stroke = 2.dp.toPx()
            drawArc(
                color = color.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = -360f * fraction,
                useCenter = false,
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = seconds.toString(),
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private class LastUndoCount {
    var value: Int = 0
}
