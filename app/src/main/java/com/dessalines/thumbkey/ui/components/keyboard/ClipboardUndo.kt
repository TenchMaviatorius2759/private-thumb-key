package com.dessalines.thumbkey.ui.components.keyboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.ClipboardItem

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
 * The bar that offers to undo the deletion of one clip, or of all of them by Clear all.
 * It hides itself after [CLIPBOARD_UNDO_TIMEOUT_MILLIS], when the deletion stays.
 */
@Composable
fun ClipboardUndoBar(
    undo: ClipboardUndo?,
    onUndo: (ClipboardUndo) -> Unit,
    onTimeout: (ClipboardUndo) -> Unit,
    keyPadding: Int,
    cornerRadius: Float,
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

        Surface(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(keyPadding.dp)
                    .clip(RoundedCornerShape(cornerRadius.dp)),
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shadowElevation = 6.dp,
        ) {
            Column {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onUndo(current) }) {
                        Text(
                            text = stringResource(R.string.clipboard_undo),
                            color = MaterialTheme.colorScheme.inversePrimary,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                // Time left to undo
                LinearProgressIndicator(
                    progress = { remaining.value },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp),
                    color = MaterialTheme.colorScheme.inversePrimary,
                    trackColor = MaterialTheme.colorScheme.inverseSurface,
                    strokeCap = StrokeCap.Butt,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
            }
        }
    }
}

private class LastUndo {
    var value: ClipboardUndo? = null
}
