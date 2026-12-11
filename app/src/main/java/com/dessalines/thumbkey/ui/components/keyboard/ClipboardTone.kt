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

    /** Sits above the keys while a query is typed. The field is the bottom row, so matches stay above it. */
    val SearchMinHeight = 232.dp

    /** Long-press blur. A no-op before Android 12, where the scrim still dims the panel. */
    val Blur = 16.dp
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

/**
 * Fills for the clipboard's icons and pins, all taken from the selected theme.
 *
 * [control] is the one fill for search, back, paste, pin and unpin, and for pins that are
 * not selected. [danger] is the theme error color, the only fill that stays distinct.
 * [accent] marks a pinned match in search. [selected] is a different theme color, so the
 * selected pin does not look like the other pins.
 */
internal data class ClipboardPalette(
    val control: Color,
    val onControl: Color,
    val accent: Color,
    val onAccent: Color,
    val selected: Color,
    val onSelected: Color,
    val danger: Color,
    val onDanger: Color,
)

internal fun ColorScheme.clipboardPalette(): ClipboardPalette {
    val backdrop = panel()
    val entry = entrySurface().color
    val danger = chipFill(backdrop, listOf(errorContainer, error))
    val control =
        firstChip(
            backdrop,
            listOf(secondaryContainer, secondary, tertiaryContainer, surfaceVariant, primaryContainer),
        ) { it.distinctFrom(entry) && it.distinctFrom(danger) }
            ?: chipFill(backdrop, listOf(secondary, primary))
    val accent =
        firstChip(
            backdrop,
            listOf(primaryContainer, tertiary, tertiaryContainer, primary, inversePrimary),
        ) { it.standsApart(control) && it.distinctFrom(danger) }
            ?: control.mixWith(primary, 0.62f)
    val selected =
        firstChip(
            backdrop,
            listOf(primary, tertiary, inversePrimary, onSecondary, primaryContainer, tertiaryContainer, inverseSurface),
        ) { it.standsApart(control) && it.standsApart(accent) && it.distinctFrom(danger) }
            ?: accent.mixWith(tertiary, 0.7f)
    return ClipboardPalette(
        control = control,
        onControl = readableOn(control, onSecondaryContainer, minimum = 3.0),
        accent = accent,
        onAccent = readableOn(accent, onPrimaryContainer, minimum = 3.0),
        selected = selected,
        onSelected = readableOn(selected, onPrimary, minimum = 3.0),
        danger = danger,
        onDanger = readableOn(danger, onError, minimum = 3.0),
    )
}

/**
 * The theme's error color that still reads on [background]. The panel often wants
 * [ColorScheme.errorContainer]; a lighter sheet wants [ColorScheme.error] instead.
 */
internal fun ColorScheme.errorChip(background: Color): Pair<Color, Color> {
    val fill =
        listOf(errorContainer, error).firstOrNull { candidate ->
            candidate.isSolid() && candidate.contrastAgainst(background) >= 1.6
        } ?: error
    return fill to readableOn(fill, onError, minimum = 3.0)
}

private fun ColorScheme.firstChip(
    backdrop: Color,
    preferred: List<Color>,
    accept: (Color) -> Boolean,
): Color? =
    preferred.firstOrNull { candidate ->
        candidate.isSolid() && candidate.contrastAgainst(backdrop) >= 1.4 && accept(candidate)
    }

/** Light against dark, or a clear hue shift, so two pins do not read as the same chip. */
private fun Color.standsApart(other: Color): Boolean {
    if (!isSolid() || !other.isSolid()) return true
    val delta = abs(red - other.red) + abs(green - other.green) + abs(blue - other.blue)
    return abs(luminance() - other.luminance()) >= 0.18f || delta >= 0.35f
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
