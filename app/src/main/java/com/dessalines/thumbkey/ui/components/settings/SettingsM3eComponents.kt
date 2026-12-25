package com.dessalines.thumbkey.ui.components.settings

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardAlt
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.ui.components.keyboard.ClipboardMotion
import com.dessalines.thumbkey.ui.components.keyboard.ClipboardPalette
import com.dessalines.thumbkey.ui.components.keyboard.clipboardPalette
import com.dessalines.thumbkey.ui.components.keyboard.entrySurface
import com.dessalines.thumbkey.ui.components.keyboard.errorChip
import com.dessalines.thumbkey.ui.components.keyboard.panel
import com.dessalines.thumbkey.ui.components.keyboard.readableOn

enum class SegmentPosition {
    SINGLE,
    TOP,
    MIDDLE,
    BOTTOM,
}

enum class M3eTone {
    NEUTRAL,
    PRIMARY,
    TERTIARY,
    DANGER,
}

@Composable
fun SettingsM3eScaffold(
    title: String,
    subtitle: String,
    navController: NavController,
    showBack: Boolean = true,
    statusBadge: String? = null,
    statusBadgeActive: Boolean = true,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val panel = scheme.panel()
    val palette = scheme.clipboardPalette()
    val titleInk = scheme.readableOn(panel, scheme.onSurface)
    val mutedInk = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)
    val activity = LocalActivity.current
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = panel,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(panel)
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (showBack) {
                    M3eBackButton(
                        container = palette.control,
                        ink = palette.onControl,
                        onClick = {
                            if (navController.previousBackStackEntry == null) {
                                activity?.finish()
                            } else {
                                navController.popBackStack()
                            }
                        },
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = titleInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (statusBadge != null) {
                    M3eMonoPill(
                        text = statusBadge,
                        tone = if (statusBadgeActive) M3eTone.TERTIARY else M3eTone.DANGER,
                    )
                }
            }
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@Composable
private fun M3eBackButton(
    container: Color,
    ink: Color,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "settingsBackScale",
    )
    val corner by animateDpAsState(
        targetValue = if (pressed) 19.dp else 13.dp,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "settingsBackCorner",
    )
    Box(
        modifier =
            Modifier
                .size(38.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(corner))
                .background(container)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(color = ink),
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(R.string.settings),
            modifier = Modifier.size(19.dp),
            tint = ink,
        )
    }
}

@Composable
fun SettingsM3eSection(
    index: String,
    title: String,
    meta: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val panel = scheme.panel()
    val accent = scheme.readableOn(panel, scheme.primary, minimum = 3.0)
    val muted = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = index,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (meta != null) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = muted,
                    maxLines = 1,
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            content = content,
        )
    }
}

@Composable
fun M3eSegmentCard(
    position: SegmentPosition,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val isInteractive = enabled && onClick != null
    val scale by animateFloatAsState(
        targetValue = if (isInteractive && pressed) 0.985f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "segmentScale",
    )
    val targetTop =
        when (position) {
            SegmentPosition.SINGLE, SegmentPosition.TOP -> 22.dp
            SegmentPosition.MIDDLE, SegmentPosition.BOTTOM -> if (isInteractive && pressed) 16.dp else 6.dp
        }
    val targetBottom =
        when (position) {
            SegmentPosition.SINGLE, SegmentPosition.BOTTOM -> 22.dp
            SegmentPosition.TOP, SegmentPosition.MIDDLE -> if (isInteractive && pressed) 16.dp else 6.dp
        }
    val topRadius by animateDpAsState(
        targetValue = targetTop,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "segmentTopRadius",
    )
    val bottomRadius by animateDpAsState(
        targetValue = targetBottom,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "segmentBottomRadius",
    )
    val shape =
        RoundedCornerShape(
            topStart = topRadius,
            topEnd = topRadius,
            bottomStart = bottomRadius,
            bottomEnd = bottomRadius,
        )

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.48f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(shape)
                .background(surface.color)
                .then(
                    if (surface.border != null) {
                        Modifier.border(1.dp, surface.border, shape)
                    } else {
                        Modifier
                    },
                ).then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = ripple(color = ink),
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ).padding(horizontal = 14.dp, vertical = 12.dp),
        content = content,
    )
}

@Composable
fun M3eIconBadge(
    icon: ImageVector,
    tone: M3eTone = M3eTone.NEUTRAL,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = scheme.clipboardPalette()
    val (bg, fg) = resolveToneColors(palette, scheme.entrySurface().color, scheme, tone)
    Box(
        modifier =
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(19.dp),
            tint = fg,
        )
    }
}

@Composable
fun M3eMonoPill(
    text: String,
    tone: M3eTone = M3eTone.NEUTRAL,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = scheme.clipboardPalette()
    val (bg, fg) = resolveToneColors(palette, scheme.entrySurface().color, scheme, tone)
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(bg)
                .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun M3eNavigationRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTone: M3eTone = M3eTone.NEUTRAL,
    badgeText: String? = null,
    badgeTone: M3eTone = M3eTone.NEUTRAL,
    position: SegmentPosition = SegmentPosition.SINGLE,
    enabled: Boolean = true,
    showChevron: Boolean = true,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.entrySurface().color
    val titleInk = scheme.readableOn(fill, scheme.onSurface)
    val mutedInk = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)

    M3eSegmentCard(position = position, enabled = enabled, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            M3eIconBadge(icon = icon, tone = iconTone)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = titleInk,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!badgeText.isNullOrBlank()) {
                M3eMonoPill(text = badgeText, tone = badgeTone)
            }
            if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = mutedInk,
                )
            }
        }
    }
}

@Composable
fun M3eSwitchRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTone: M3eTone = M3eTone.NEUTRAL,
    checked: Boolean,
    enabled: Boolean = true,
    position: SegmentPosition = SegmentPosition.SINGLE,
    onCheckedChange: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.entrySurface().color
    val titleInk = scheme.readableOn(fill, scheme.onSurface)
    val mutedInk = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)

    M3eSegmentCard(
        position = position,
        enabled = enabled,
        onClick = { onCheckedChange(!checked) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            M3eIconBadge(icon = icon, tone = iconTone)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = titleInk,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk,
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = if (enabled) onCheckedChange else null,
                enabled = enabled,
                thumbContent = {
                    Icon(
                        imageVector = if (checked) Icons.Outlined.Check else Icons.Outlined.Remove,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                },
            )
        }
    }
}

@Composable
fun M3eSliderRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTone: M3eTone = M3eTone.NEUTRAL,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    valueBadge: String,
    enabled: Boolean = true,
    position: SegmentPosition = SegmentPosition.SINGLE,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.entrySurface().color
    val titleInk = scheme.readableOn(fill, scheme.onSurface)
    val mutedInk = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)

    M3eSegmentCard(position = position, enabled = enabled) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            M3eIconBadge(icon = icon, tone = iconTone)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = titleInk,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk,
                    )
                }
            }
            M3eMonoPill(text = valueBadge, tone = M3eTone.PRIMARY)
        }
        Spacer(Modifier.height(4.dp))
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().padding(start = 50.dp),
        )
    }
}

@Composable
fun <T> M3eConnectedOptionRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTone: M3eTone = M3eTone.NEUTRAL,
    options: List<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    enabled: Boolean = true,
    position: SegmentPosition = SegmentPosition.SINGLE,
    onSelect: (T) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.entrySurface().color
    val panel = scheme.panel()
    val palette = scheme.clipboardPalette()
    val titleInk = scheme.readableOn(fill, scheme.onSurface)
    val mutedInk = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)

    M3eSegmentCard(position = position, enabled = enabled) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            M3eIconBadge(icon = icon, tone = iconTone)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = titleInk,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = option == selected
                val startCorner by animateDpAsState(
                    targetValue = if (index == 0 || isSelected) 18.dp else 8.dp,
                    animationSpec = ClipboardMotion.spatialDp(),
                    label = "connStart",
                )
                val endCorner by animateDpAsState(
                    targetValue = if (index == options.lastIndex || isSelected) 18.dp else 8.dp,
                    animationSpec = ClipboardMotion.spatialDp(),
                    label = "connEnd",
                )
                val bg by animateColorAsState(
                    targetValue = if (isSelected) palette.selected else panel,
                    animationSpec = ClipboardMotion.effectsColor(),
                    label = "connBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) palette.onSelected else scheme.readableOn(panel, scheme.onSurfaceVariant, 3.0),
                    animationSpec = ClipboardMotion.effectsColor(),
                    label = "connFg",
                )
                val shape =
                    RoundedCornerShape(
                        topStart = startCorner,
                        bottomStart = startCorner,
                        topEnd = endCorner,
                        bottomEnd = endCorner,
                    )
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(shape)
                            .background(bg)
                            .clickable(enabled = enabled, role = Role.RadioButton) { onSelect(option) }
                            .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = optionLabel(option),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> M3eChoiceDialogRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    iconTone: M3eTone = M3eTone.NEUTRAL,
    options: List<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    optionDescription: (@Composable (T) -> String)? = null,
    enabled: Boolean = true,
    position: SegmentPosition = SegmentPosition.SINGLE,
    onSelect: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val selectedLabel = optionLabel(selected)

    M3eNavigationRow(
        title = title,
        subtitle = subtitle ?: selectedLabel,
        icon = icon,
        iconTone = iconTone,
        badgeText = selectedLabel,
        badgeTone = M3eTone.NEUTRAL,
        position = position,
        enabled = enabled,
        onClick = { open = true },
    )

    if (open) {
        val scheme = MaterialTheme.colorScheme
        val surface = scheme.entrySurface()
        val ink = scheme.readableOn(surface.color, scheme.onSurface)
        val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)

        BasicAlertDialog(onDismissRequest = { open = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = surface.color,
                contentColor = ink,
                border = surface.border?.let { BorderStroke(1.dp, it) },
                tonalElevation = 6.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ink,
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(options) { option ->
                            val isSelected = option == selected
                            val label = optionLabel(option)
                            val desc = optionDescription?.invoke(option)
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .selectable(
                                            selected = isSelected,
                                            role = Role.RadioButton,
                                            onClick = {
                                                onSelect(option)
                                                open = false
                                            },
                                        ).padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                RadioButton(selected = isSelected, onClick = null)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = ink,
                                    )
                                    if (!desc.isNullOrBlank()) {
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = muted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { open = false }) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun M3eCtaButton(
    text: String,
    icon: ImageVector,
    tone: M3eTone = M3eTone.PRIMARY,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = scheme.clipboardPalette()
    val (bg, fg) =
        when (tone) {
            M3eTone.PRIMARY -> palette.selected to palette.onSelected
            M3eTone.TERTIARY -> palette.pin to palette.onPin
            M3eTone.DANGER -> scheme.errorChip(scheme.panel())
            M3eTone.NEUTRAL -> palette.control to palette.onControl
        }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.95f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "ctaScale",
    )

    Row(
        modifier =
            modifier
                .height(46.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(23.dp))
                .background(bg)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(color = fg),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = fg,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun M3eBentoTile(
    title: String,
    spec: String,
    badge: String,
    icon: ImageVector,
    iconTone: M3eTone = M3eTone.NEUTRAL,
    badgeTone: M3eTone = M3eTone.NEUTRAL,
    accented: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val palette = scheme.clipboardPalette()
    val fill = if (accented) palette.selected else surface.color
    val borderColor = if (accented) null else surface.border
    val titleInk = if (accented) palette.onSelected else scheme.readableOn(fill, scheme.onSurface)
    val specInk =
        if (accented) {
            palette.onSelected.copy(alpha = 0.80f)
        } else {
            scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
        }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "bentoScale",
    )
    val corner by animateDpAsState(
        targetValue = if (pressed) 16.dp else 22.dp,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "bentoCorner",
    )
    val shape = RoundedCornerShape(corner)

    Column(
        modifier =
            modifier
                .heightIn(min = 114.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(shape)
                .background(fill)
                .then(
                    if (borderColor != null) {
                        Modifier.border(1.dp, borderColor, shape)
                    } else {
                        Modifier
                    },
                ).clickable(
                    interactionSource = interaction,
                    indication = ripple(color = titleInk),
                    role = Role.Button,
                    onClick = onClick,
                ).padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (accented) {
                Box(
                    modifier =
                        Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(titleInk.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                        tint = titleInk,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(titleInk.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = titleInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                M3eIconBadge(icon = icon, tone = iconTone)
                M3eMonoPill(text = badge, tone = badgeTone)
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = titleInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = spec,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = specInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SettingsM3eAccordionSection(
    index: String,
    title: String,
    summary: String? = null,
    initiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val accent = scheme.readableOn(surface.color, scheme.primary, minimum = 3.0)
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    var expanded by rememberSaveable(index, title) { mutableStateOf(initiallyExpanded) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "accordionScale",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "accordionChevron",
    )
    val headerShape = RoundedCornerShape(if (expanded) 18.dp else 20.dp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }.clip(headerShape)
                    .background(surface.color)
                    .then(
                        if (surface.border != null) {
                            Modifier.border(1.dp, surface.border, headerShape)
                        } else {
                            Modifier
                        },
                    ).clickable(
                        interactionSource = interaction,
                        indication = ripple(color = ink),
                        role = Role.Button,
                        onClick = { expanded = !expanded },
                    ).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = index,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (!summary.isNullOrBlank()) {
                M3eMonoPill(
                    text = summary,
                    tone = if (expanded) M3eTone.PRIMARY else M3eTone.NEUTRAL,
                )
            }
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                modifier =
                    Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = chevronRotation },
                tint = accent,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter =
                expandVertically(
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                ) + fadeIn(animationSpec = ClipboardMotion.effectsFloat()),
            exit =
                shrinkVertically(
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                ) + fadeOut(animationSpec = ClipboardMotion.effectsFloat()),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                content = content,
            )
        }
    }
}

@Composable
fun KeyGeometryLivePreview(
    keyRadius: Int,
    keyPadding: Int,
    keyBorderWidth: Int,
    keyboardOpacity: Int,
    hideLetters: Boolean,
    hideSymbols: Boolean,
) {
    val scheme = MaterialTheme.colorScheme
    val panel = scheme.panel()
    val palette = scheme.clipboardPalette()
    val tileFill = palette.control
    val tileInk = palette.onControl
    val muted = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)
    val valueInk = scheme.readableOn(panel, scheme.onSurface)
    val radiusDp = ((keyRadius / 100f) * 18f).dp
    val borderDp = (keyBorderWidth / 10f).dp
    val gapDp = keyPadding.coerceIn(0, 10).dp
    val alpha = (keyboardOpacity / 100f).coerceIn(0.15f, 1f)
    val rows =
        listOf(
            listOf("A" to "1", "N" to "2", "I" to "3"),
            listOf("T" to "4", "E" to "5", "O" to "6"),
        )

    M3eSegmentCard(position = SegmentPosition.SINGLE) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.alpha(alpha),
                verticalArrangement = Arrangement.spacedBy(gapDp),
            ) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gapDp)) {
                        row.forEach { (letter, symbol) ->
                            val tileShape = RoundedCornerShape(radiusDp)
                            Box(
                                modifier =
                                    Modifier
                                        .size(width = 40.dp, height = 36.dp)
                                        .clip(tileShape)
                                        .background(tileFill)
                                        .then(
                                            if (keyBorderWidth > 0) {
                                                Modifier.border(borderDp, scheme.outline, tileShape)
                                            } else {
                                                Modifier
                                            },
                                        ),
                            ) {
                                if (!hideSymbols) {
                                    Text(
                                        text = symbol,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = tileInk.copy(alpha = 0.72f),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 4.dp),
                                    )
                                }
                                if (!hideLetters) {
                                    Text(
                                        text = letter,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = tileInk,
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PreviewReadoutRow("RADIUS", "$keyRadius%", muted, valueInk)
                PreviewReadoutRow("GAP", "$keyPadding dp", muted, valueInk)
                PreviewReadoutRow("BORDER", "${keyBorderWidth / 10f} dp", muted, valueInk)
                PreviewReadoutRow("ALPHA", "$keyboardOpacity%", muted, valueInk)
            }
        }
    }
}

@Composable
private fun PreviewReadoutRow(
    key: String,
    value: String,
    keyColor: Color,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = key,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = keyColor,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = valueColor,
        )
    }
}

@Composable
fun M3eTestSandboxCard() {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)
    var text by remember { mutableStateOf("") }

    M3eSegmentCard(position = SegmentPosition.SINGLE) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            M3eIconBadge(icon = Icons.Outlined.KeyboardAlt, tone = M3eTone.PRIMARY)
            TextField(
                modifier = Modifier.weight(1f),
                value = text,
                onValueChange = { text = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.test_out_thumbkey),
                        color = muted,
                    )
                },
                colors =
                    TextFieldDefaults.colors(
                        focusedTextColor = ink,
                        unfocusedTextColor = ink,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        }
    }
}

private fun resolveToneColors(
    palette: ClipboardPalette,
    surfaceFill: Color,
    scheme: ColorScheme,
    tone: M3eTone,
): Pair<Color, Color> =
    when (tone) {
        M3eTone.PRIMARY -> palette.accent to palette.onAccent
        M3eTone.TERTIARY -> palette.pin to palette.onPin
        M3eTone.DANGER -> scheme.errorChip(surfaceFill)
        M3eTone.NEUTRAL -> palette.control to palette.onControl
    }
