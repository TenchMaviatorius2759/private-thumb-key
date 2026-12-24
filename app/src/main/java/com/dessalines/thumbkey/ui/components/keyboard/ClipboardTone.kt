package com.dessalines.thumbkey.ui.components.keyboard

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

internal object ClipboardMetrics {
    val chip = 38.dp
    val gap = 8.dp
    val gridGap = 7.dp
    val cardCorner = 18.dp
    val icon = 19.dp
    val panelMinHeight = 304.dp
    val searchMinHeight = 236.dp
    val editorMinHeight = 164.dp
    val blur = 12.dp
}

internal object ClipboardMotion {
    fun spatialFloat(): FiniteAnimationSpec<Float> =
        spring(
            dampingRatio = 0.76f,
            stiffness = Spring.StiffnessMediumLow,
        )

    fun spatialDp(): FiniteAnimationSpec<Dp> =
        spring(
            dampingRatio = 0.76f,
            stiffness = Spring.StiffnessMediumLow,
        )

    fun spatialIntOffset(): FiniteAnimationSpec<IntOffset> =
        spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow,
        )

    fun effectsFloat(): FiniteAnimationSpec<Float> =
        spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        )

    fun effectsDp(): FiniteAnimationSpec<Dp> =
        spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        )

    fun effectsColor(): FiniteAnimationSpec<Color> =
        spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        )
}

internal data class TonedSurface(
    val color: Color,
    val border: Color?,
)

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
            onTertiary,
            onTertiaryContainer,
            onError,
            onErrorContainer,
            primary,
            secondary,
            tertiary,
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

internal data class ClipboardPalette(
    val control: Color,
    val onControl: Color,
    val accent: Color,
    val onAccent: Color,
    val selected: Color,
    val onSelected: Color,
    val pin: Color,
    val onPin: Color,
    val pinnedSurface: Color,
    val otp: Color,
    val onOtp: Color,
    val sensitive: Color,
    val onSensitive: Color,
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
            listOf(secondaryContainer, surfaceVariant, secondary, tertiaryContainer, primaryContainer),
        ) { it.distinctFrom(entry) && it.distinctFrom(danger) }
            ?: chipFill(backdrop, listOf(secondary, primary))
    val accent =
        firstChip(
            backdrop,
            listOf(primaryContainer, primary, tertiaryContainer, inversePrimary),
        ) { it.standsApart(control) && it.distinctFrom(danger) }
            ?: control.mixWith(primary, 0.55f)
    val selected =
        firstChip(
            backdrop,
            listOf(primary, inversePrimary, tertiary, primaryContainer, inverseSurface),
        ) { it.standsApart(control) && it.distinctFrom(danger) }
            ?: accent.mixWith(primary, 0.7f)
    val pin =
        firstChip(
            backdrop,
            listOf(tertiaryContainer, secondaryContainer, tertiary, primaryContainer),
        ) { it.distinctFrom(entry) && it.distinctFrom(danger) }
            ?: entry.mixWith(tertiary, 0.35f)
    val pinnedSurface = entry.mixWith(pin, 0.32f)
    val otp =
        firstChip(
            entry,
            listOf(tertiaryContainer, primaryContainer, secondaryContainer, tertiary),
        ) { it.distinctFrom(danger) }
            ?: entry.mixWith(primary, 0.28f)
    val sensitive =
        firstChip(
            entry,
            listOf(secondaryContainer, tertiaryContainer, primaryContainer, surfaceVariant),
        ) { it.distinctFrom(entry) && it.distinctFrom(danger) }
            ?: entry.mixWith(secondary, 0.34f)
    return ClipboardPalette(
        control = control,
        onControl = readableOn(control, onSecondaryContainer, minimum = 3.0),
        accent = accent,
        onAccent = readableOn(accent, onPrimaryContainer, minimum = 3.0),
        selected = selected,
        onSelected = readableOn(selected, onPrimary, minimum = 3.0),
        pin = pin,
        onPin = readableOn(pin, onTertiaryContainer, minimum = 3.0),
        pinnedSurface = pinnedSurface,
        otp = otp,
        onOtp = readableOn(otp, onTertiaryContainer, minimum = 4.5),
        sensitive = sensitive,
        onSensitive = readableOn(sensitive, onSecondaryContainer, minimum = 3.0),
        danger = danger,
        onDanger = readableOn(danger, onErrorContainer, minimum = 3.0),
    )
}

internal fun ColorScheme.errorChip(background: Color): Pair<Color, Color> {
    val fill =
        listOf(errorContainer, error).firstOrNull { candidate ->
            candidate.isSolid() && candidate.contrastAgainst(background) >= 1.6
        } ?: error
    return fill to readableOn(fill, onErrorContainer, minimum = 3.0)
}

private fun ColorScheme.firstChip(
    backdrop: Color,
    preferred: List<Color>,
    accept: (Color) -> Boolean,
): Color? =
    preferred.firstOrNull { candidate ->
        candidate.isSolid() && candidate.contrastAgainst(backdrop) >= 1.35 && accept(candidate)
    }

private fun Color.standsApart(other: Color): Boolean {
    if (!isSolid() || !other.isSolid()) return true
    val delta = abs(red - other.red) + abs(green - other.green) + abs(blue - other.blue)
    return abs(luminance() - other.luminance()) >= 0.16f || delta >= 0.32f
}

internal fun Color.mixWith(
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
