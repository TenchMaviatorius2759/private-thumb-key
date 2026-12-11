package com.dessalines.thumbkey.ui.components.keyboard

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Shared sizes for the clipboard history. One gap is used between the action chips, between
 * those chips and the list, and between the rows, so the panel keeps a single rhythm.
 */
internal object ClipboardMetrics {
    val Chip = 40.dp
    val Gap = 8.dp
    val ChipCorner = 14.dp
    val Icon = 20.dp
    val RowMin = 44.dp

    /** Replaces the keyboard, so it can hold the context sheet. */
    val PanelMinHeight = 288.dp

    /** Sits above the keys while a query is typed. Grows to [PanelMinHeight] for the sheet. */
    val SearchMinHeight = 216.dp
}

internal data class TonedSurface(
    val color: Color,
    val border: Color?,
)

/**
 * A fill that belongs to this theme and is visibly separate from the keyboard background.
 *
 * `surfaceContainer*` is not used: most themes never set it, so it falls back to a stock
 * Material palette and text from `onSurface` can land as black on a dark fill.
 */
internal fun ColorScheme.entrySurface(): TonedSurface {
    val panel = panel()
    val fill =
        when {
            surface.isSolid() && surface.distinctFrom(panel) -> surface
            surfaceVariant.isSolid() && surfaceVariant.distinctFrom(panel) -> surfaceVariant
            else -> surface.mixWith(primary, 0.22f)
        }
    val border = if (fill.distinctFrom(panel)) null else outline
    return TonedSurface(fill, border)
}

internal fun ColorScheme.panel(): Color = background

/**
 * [preferred] when it can be read on [background], otherwise the theme color with the
 * strongest contrast. Black or white is used only when every theme color fails.
 */
internal fun ColorScheme.readableOn(
    background: Color,
    preferred: Color,
    minimum: Double = 4.5,
): Color {
    if (preferred.isSolid() && preferred.contrastAgainst(background) >= minimum) return preferred
    val candidates =
        listOf(
            onSurface,
            onSurfaceVariant,
            onBackground,
            inverseOnSurface,
            onPrimary,
            onPrimaryContainer,
            onSecondary,
            onSecondaryContainer,
            onError,
            onErrorContainer,
            primary,
            secondary,
            error,
            surface,
            background,
            inverseSurface,
        ).filter { it.isSolid() }
    val best = candidates.maxByOrNull { it.contrastAgainst(background) }
    if (best != null && best.contrastAgainst(background) >= minimum) return best
    val black = Color.Black.contrastAgainst(background)
    val white = Color.White.contrastAgainst(background)
    return if (black >= white) Color.Black else Color.White
}

/**
 * The first theme color that still reads as a control on [backdrop]. A pale container on a
 * pale panel is skipped, so a chip does not look disabled.
 */
internal fun ColorScheme.chipFill(
    backdrop: Color,
    preferred: List<Color>,
): Color {
    val options = preferred + listOf(primary, secondary, primaryContainer, secondaryContainer, inverseSurface)
    return options.firstOrNull { it.isSolid() && it.contrastAgainst(backdrop) >= 1.4 } ?: entrySurface().color
}

private fun Color.isSolid(): Boolean = alpha >= 0.9f

private fun Color.distinctFrom(other: Color): Boolean {
    if (!isSolid() || !other.isSolid()) return true
    val delta = abs(red - other.red) + abs(green - other.green) + abs(blue - other.blue)
    return delta > 0.12f
}

internal fun Color.contrastAgainst(other: Color): Double {
    val lighter = max(luminance(), other.luminance()).toDouble()
    val darker = min(luminance(), other.luminance()).toDouble()
    return (lighter + 0.05) / (darker + 0.05)
}

private fun Color.mixWith(
    other: Color,
    amount: Float,
): Color {
    val ratio = amount.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - ratio) + other.red * ratio,
        green = green * (1f - ratio) + other.green * ratio,
        blue = blue * (1f - ratio) + other.blue * ratio,
        alpha = 1f,
    )
}
