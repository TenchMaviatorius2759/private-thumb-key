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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.ClipboardItem
import kotlin.math.ceil

/** How long the undo bar stays up after clips are deleted. */
const val CLIPBOARD_UNDO_TIMEOUT_MILLIS = 5_000

/**
 * Clips deleted from the clipboard history that can still be put back.
 *
 * Each deletion makes a new one, with a new [token], so the undo bar's countdown starts over.
 */
data class ClipboardUndo(
    val items: List<ClipboardItem>,
    val token: Long = System.nanoTime(),
) {
    /**
     * Adds clips deleted while this one's bar is still up, so Undo puts back all of them.
     */
    fun plus(more: List<ClipboardItem>): ClipboardUndo {
        val ids = items.map { it.id }.toSet()
        return ClipboardUndo(items + more.filter { it.id !in ids })
    }
}

/**
 * The bar that offers to undo the deletion of one clip, or of all of them by Clear all, in the
 * style of Telegram's: a countdown ring with the seconds left, the message, and Undo.
 * It hides itself after [CLIPBOARD_UNDO_TIMEOUT_MILLIS], when the deletion stays.
 */
@Composable
fun ClipboardUndoBar(
    undo: ClipboardUndo?,
    onUndo: (ClipboardUndo) -> Unit,
    onTimeout: (ClipboardUndo) -> Unit,
    keyPadding: Int,
    modifier: Modifier = Modifier,
) {
    // Keeps the last deletion to show while the bar animates out. Not state: it only
    // changes along with `undo`, which already recomposes this.
    val last = remember { LastUndo() }
    if (undo != null) last.value = undo

    AnimatedVisibility(
        visible = undo != null,
        modifier = modifier,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
    ) {
        val current = last.value ?: return@AnimatedVisibility
        val remaining = remember { Animatable(1f) }

        LaunchedEffect(current.token) {
            remaining.snapTo(1f)
            remaining.animateTo(
                targetValue = 0f,
                animationSpec = tween(CLIPBOARD_UNDO_TIMEOUT_MILLIS, easing = LinearEasing),
            )
            onTimeout(current)
        }

        val count = current.items.size
        val message =
            if (count == 1) {
                stringResource(R.string.clipboard_item_deleted)
            } else {
                pluralStringResource(R.plurals.clipboard_items_deleted, count, count)
            }

        // A bar a bit lighter than the keyboard in a dark theme, as in Telegram, and a dark
        // one in a light theme, so it stands out either way
        val colors = MaterialTheme.colorScheme
        val dark = colors.surface.luminance() < 0.5f
        val background = if (dark) colors.surfaceContainerHighest else colors.inverseSurface
        val content = if (dark) colors.onSurface else colors.inverseOnSurface
        val accent = if (dark) colors.primary else colors.inversePrimary

        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(keyPadding.dp + 4.dp)
                    .clip(RoundedCornerShape(12.dp)),
            color = background,
            contentColor = content,
            shadowElevation = 6.dp,
        ) {
            Row(
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UndoCountdown(
                    remaining = { remaining.value },
                    color = content,
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { onUndo(current) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Undo,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.clipboard_undo),
                        color = accent,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}

/** A ring that empties as the time to undo runs out, with the seconds left in it. */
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
            // Empties counterclockwise from the top, as in Telegram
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
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private class LastUndo {
    var value: ClipboardUndo? = null
}
