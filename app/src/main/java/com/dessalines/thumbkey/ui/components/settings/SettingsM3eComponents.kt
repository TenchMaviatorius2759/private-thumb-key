package com.dessalines.thumbkey.ui.components.settings

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.KeyboardAlt
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.ui.components.keyboard.ClipboardMotion
import com.dessalines.thumbkey.ui.components.keyboard.TonedSurface
import com.dessalines.thumbkey.ui.components.keyboard.clipboardPalette
import com.dessalines.thumbkey.ui.components.keyboard.errorChip
import com.dessalines.thumbkey.ui.components.keyboard.mixWith
import com.dessalines.thumbkey.ui.components.keyboard.panel
import com.dessalines.thumbkey.ui.components.keyboard.readableOn
import com.dessalines.thumbkey.ui.theme.composeRipple
import kotlin.math.abs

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

internal fun ColorScheme.settingsSurface(): TonedSurface {
    val backdrop = panel()
    val surfDelta = rgbDelta(surface, backdrop)
    val variantDelta = rgbDelta(surfaceVariant, backdrop)
    val fill =
        when {
            surface.alpha >= 0.9f && surfDelta in 0.06f..0.18f -> surface
            surfaceVariant.alpha >= 0.9f && variantDelta in 0.06f..0.18f -> surfaceVariant
            surfaceVariant.alpha >= 0.9f && variantDelta > 0.18f -> backdrop.mixWith(surfaceVariant, 0.36f)
            surface.alpha >= 0.9f && surfDelta > 0.18f -> backdrop.mixWith(surface, 0.30f)
            else -> backdrop.mixWith(onBackground, 0.07f)
        }
    val needsBorder =
        rgbDelta(fill, backdrop) < 0.06f ||
            (backdrop.red < 0.02f && backdrop.green < 0.02f && backdrop.blue < 0.02f)
    val border = if (needsBorder) outline.copy(alpha = 0.24f) else null
    return TonedSurface(fill, border)
}

private fun rgbDelta(
    a: Color,
    b: Color,
): Float = abs(a.red - b.red) + abs(a.green - b.green) + abs(a.blue - b.blue)

@Composable
fun SettingsM3eScaffold(
    title: String,
    navController: NavController,
    showBack: Boolean = true,
    showTestFab: Boolean = false,
    statusBadge: String? = null,
    statusBadgeActive: Boolean = true,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    pinnedHeader: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val panel = scheme.panel()
    val surface = scheme.settingsSurface()
    val titleInk = scheme.readableOn(panel, scheme.onSurface)
    val activity = LocalActivity.current
    val scrollState = rememberScrollState()
    var showTestDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = panel,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showTestFab) {
                SettingsTestKeyboardFab(onClick = { showTestDialog = true })
            }
        },
        topBar = {
            if (showBack || title.isNotBlank()) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(panel)
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showBack) {
                        SettingsBackButton(
                            container = surface.color,
                            border = surface.border,
                            ink = titleInk,
                            onClick = {
                                if (navController.previousBackStackEntry == null) {
                                    activity?.finish()
                                } else {
                                    navController.popBackStack()
                                }
                            },
                        )
                    } else {
                        Spacer(Modifier.size(40.dp))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = titleInk,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (statusBadge != null && !statusBadgeActive) {
                        M3eMonoPill(text = statusBadge, tone = M3eTone.DANGER)
                    } else {
                        Spacer(Modifier.size(40.dp))
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding(),
        ) {
            if (pinnedHeader != null) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(panel)
                            .padding(start = 14.dp, top = 4.dp, end = 14.dp, bottom = 10.dp),
                ) {
                    pinnedHeader()
                }
            }
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .navigationBarsPadding()
                        .padding(
                            start = 14.dp,
                            top = if (pinnedHeader != null) 4.dp else 8.dp,
                            end = 14.dp,
                            bottom = if (showTestFab) 88.dp else 14.dp,
                        ),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                content = content,
            )
        }
    }

    if (showTestDialog) {
        SettingsTestKeyboardDialog(onDismiss = { showTestDialog = false })
    }
}

@Composable
private fun SettingsTestKeyboardFab(onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val surfaceFill = scheme.settingsSurface().color
    val container = surfaceFill.mixWith(scheme.primary, 0.30f)
    val ink = scheme.readableOn(container, scheme.primary, minimum = 3.0)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "testFabScale",
    )
    val corner by animateDpAsState(
        targetValue = if (pressed) 28.dp else 18.dp,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "testFabCorner",
    )
    val shape = RoundedCornerShape(corner)

    Box(
        modifier =
            Modifier
                .navigationBarsPadding()
                .size(56.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(shape)
                .background(container)
                .border(1.dp, ink.copy(alpha = 0.24f), shape)
                .clickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = ink),
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Keyboard,
            contentDescription = stringResource(R.string.test_out_thumbkey),
            modifier = Modifier.size(24.dp),
            tint = ink,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTestKeyboardDialog(onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.settingsSurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = surface.color,
            contentColor = ink,
            border = surface.border?.let { BorderStroke(1.dp, it) },
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Keyboard,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = scheme.readableOn(surface.color, scheme.primary, minimum = 3.0),
                    )
                    Text(
                        text = stringResource(R.string.test_out_thumbkey),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ink,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    value = text,
                    onValueChange = { text = it },
                    shape = RoundedCornerShape(16.dp),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.test_out_thumbkey),
                            color = muted,
                        )
                    },
                    trailingIcon =
                        if (text.isNotEmpty()) {
                            {
                                IconButton(onClick = { text = "" }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = null,
                                    )
                                }
                            }
                        } else {
                            null
                        },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(android.R.string.ok))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsBackButton(
    container: Color,
    border: Color?,
    ink: Color,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "settingsBackScale",
    )
    Box(
        modifier =
            Modifier
                .size(40.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(CircleShape)
                .background(container)
                .then(
                    if (border != null) {
                        Modifier.border(1.dp, border, CircleShape)
                    } else {
                        Modifier
                    },
                ).clickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = ink),
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.settings),
            modifier = Modifier.size(24.dp),
            tint = ink,
        )
    }
}

@Composable
fun SettingsHeroHeader(
    title: String,
    version: String,
    icon: ImageVector = Icons.Outlined.KeyboardAlt,
    hint: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val panel = scheme.panel()
    val surface = scheme.settingsSurface()
    val badgeFill = surface.color.mixWith(scheme.primary, 0.20f)
    val badgeInk = scheme.readableOn(badgeFill, scheme.primary, minimum = 3.0)
    val titleInk = scheme.readableOn(panel, scheme.onSurface)
    val mutedInk = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)
    val accentInk = scheme.readableOn(panel, scheme.primary, minimum = 3.0)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.96f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "heroScale",
    )

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(24.dp))
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interaction,
                            indication = composeRipple(color = titleInk),
                            role = Role.Button,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ).padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(badgeFill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = badgeInk,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            color = titleInk,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = version,
                style = MaterialTheme.typography.bodyMedium,
                color = mutedInk,
            )
            if (!hint.isNullOrBlank()) {
                Text(
                    text = "·",
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedInk,
                )
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentInk,
                )
            }
        }
    }
}

@Composable
fun SettingsM3eSection(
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = accent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (meta != null) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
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
    val surface = scheme.settingsSurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val isInteractive = enabled && onClick != null
    val scale by animateFloatAsState(
        targetValue = if (isInteractive && pressed) 0.99f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "segmentScale",
    )
    val targetTop =
        when (position) {
            SegmentPosition.SINGLE, SegmentPosition.TOP -> 22.dp
            SegmentPosition.MIDDLE, SegmentPosition.BOTTOM -> if (isInteractive && pressed) 12.dp else 4.dp
        }
    val targetBottom =
        when (position) {
            SegmentPosition.SINGLE, SegmentPosition.BOTTOM -> 22.dp
            SegmentPosition.TOP, SegmentPosition.MIDDLE -> if (isInteractive && pressed) 12.dp else 4.dp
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
                            indication = composeRipple(color = ink),
                            enabled = enabled,
                            role = Role.Button,
                            onClick = onClick,
                        )
                    } else {
                        Modifier
                    },
                ).padding(horizontal = 18.dp, vertical = 14.dp),
        content = content,
    )
}

@Composable
fun M3eMonoPill(
    text: String,
    tone: M3eTone = M3eTone.NEUTRAL,
) {
    val scheme = MaterialTheme.colorScheme
    val surfaceFill = scheme.settingsSurface().color
    val (bg, fg) = resolveToneColors(surfaceFill, scheme, tone)
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(7.dp))
                .background(bg)
                .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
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
    accentSubtitle: String? = null,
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
    val fill = scheme.settingsSurface().color
    val titleInk = scheme.readableOn(fill, scheme.onSurface)
    val mutedInk = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val accentInk = scheme.readableOn(fill, scheme.primary, minimum = 3.0)
    val iconTint =
        when (iconTone) {
            M3eTone.DANGER -> scheme.readableOn(fill, scheme.error, minimum = 3.0)
            else -> mutedInk
        }
    val valueTint =
        when (badgeTone) {
            M3eTone.DANGER -> scheme.readableOn(fill, scheme.error, minimum = 3.0)
            else -> accentInk
        }

    M3eSegmentCard(position = position, enabled = enabled, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = iconTint,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = titleInk,
                )
                if (!accentSubtitle.isNullOrBlank()) {
                    Text(
                        text = accentSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = accentInk,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!badgeText.isNullOrBlank()) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = valueTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else if (showChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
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
    checked: Boolean,
    enabled: Boolean = true,
    position: SegmentPosition = SegmentPosition.SINGLE,
    onCheckedChange: (Boolean) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.settingsSurface().color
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
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = mutedInk,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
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
            )
        }
    }
}

@Composable
fun M3eSliderRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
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
    val fill = scheme.settingsSurface().color
    val titleInk = scheme.readableOn(fill, scheme.onSurface)
    val mutedInk = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val displayTitle =
        if (title.contains(':')) {
            title.substringBefore(':').trim()
        } else {
            title
        }
    val showBadge = title.contains(':') || !title.contains(valueBadge)

    M3eSegmentCard(position = position, enabled = enabled) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = mutedInk,
            )
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.bodyLarge,
                color = titleInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (showBadge) {
                M3eMonoPill(text = valueBadge, tone = M3eTone.PRIMARY)
            }
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = mutedInk,
            )
        }
        Spacer(Modifier.height(4.dp))
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            steps = steps,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun <T> M3eConnectedOptionRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    options: List<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    optionIcon: ((T) -> ImageVector)? = null,
    enabled: Boolean = true,
    position: SegmentPosition = SegmentPosition.SINGLE,
    onSelect: (T) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.settingsSurface().color
    val panel = scheme.panel()
    val titleInk = scheme.readableOn(fill, scheme.onSurface)
    val mutedInk = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val accentInk = scheme.readableOn(fill, scheme.primary, minimum = 3.0)
    val activeFill = fill.mixWith(scheme.primary, 0.24f)
    val activeInk = scheme.readableOn(activeFill, scheme.onSurface)
    val inactiveInk = scheme.readableOn(panel, scheme.onSurface)
    val outlineColor = mutedInk.copy(alpha = 0.40f)
    val pillShape = RoundedCornerShape(50)

    M3eSegmentCard(position = position, enabled = enabled) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = mutedInk,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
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
            if (optionIcon != null) {
                Text(
                    text = optionLabel(selected),
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(pillShape)
                    .border(1.dp, outlineColor, pillShape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = option == selected
                val segBg by animateColorAsState(
                    targetValue = if (isSelected) activeFill else panel,
                    animationSpec = ClipboardMotion.effectsColor(),
                    label = "segBg",
                )
                val segInk by animateColorAsState(
                    targetValue = if (isSelected) activeInk else inactiveInk,
                    animationSpec = ClipboardMotion.effectsColor(),
                    label = "segInk",
                )
                if (index > 0) {
                    Box(
                        modifier =
                            Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(outlineColor),
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(segBg)
                            .clickable(enabled = enabled, role = Role.RadioButton) { onSelect(option) }
                            .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (optionIcon != null) {
                        Icon(
                            imageVector = optionIcon(option),
                            contentDescription = optionLabel(option),
                            modifier = Modifier.size(20.dp),
                            tint = segInk,
                        )
                    } else {
                        Text(
                            text = optionLabel(option),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = segInk,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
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
    val placeBelow = selectedLabel.length > 16 || !subtitle.isNullOrBlank()

    M3eNavigationRow(
        title = title,
        subtitle = subtitle,
        accentSubtitle = if (placeBelow) selectedLabel else null,
        icon = icon,
        iconTone = iconTone,
        badgeText = if (placeBelow) null else selectedLabel,
        badgeTone = M3eTone.PRIMARY,
        position = position,
        enabled = enabled,
        showChevron = placeBelow,
        onClick = { open = true },
    )

    if (open) {
        val scheme = MaterialTheme.colorScheme
        val surface = scheme.settingsSurface()
        val ink = scheme.readableOn(surface.color, scheme.onSurface)
        val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)

        BasicAlertDialog(onDismissRequest = { open = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = surface.color,
                contentColor = ink,
                border = surface.border?.let { BorderStroke(1.dp, it) },
                tonalElevation = 6.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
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
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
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
    val surfaceFill = scheme.settingsSurface().color
    val (bg, fg) =
        when (tone) {
            M3eTone.PRIMARY -> {
                scheme.primary to scheme.readableOn(scheme.primary, scheme.onPrimary)
            }

            M3eTone.TERTIARY -> {
                val fill = surfaceFill.mixWith(scheme.tertiary, 0.24f)
                fill to scheme.readableOn(fill, scheme.onSurface)
            }

            M3eTone.DANGER -> {
                scheme.errorChip(scheme.panel())
            }

            M3eTone.NEUTRAL -> {
                val fill = surfaceFill.mixWith(scheme.onSurface, 0.09f)
                fill to scheme.readableOn(fill, scheme.onSurface)
            }
        }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.96f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "ctaScale",
    )

    Row(
        modifier =
            modifier
                .heightIn(min = 46.dp)
                .alpha(if (enabled) 1f else 0.45f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(23.dp))
                .background(bg)
                .clickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = fg),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ).padding(horizontal = 16.dp, vertical = 10.dp),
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
            fontWeight = FontWeight.SemiBold,
            color = fg,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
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
    val palette = scheme.clipboardPalette()
    val tileFill = palette.control
    val tileInk = palette.onControl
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
        Column(
            modifier = Modifier.fillMaxWidth().alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(gapDp),
        ) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gapDp)) {
                    row.forEach { (letter, symbol) ->
                        val tileShape = RoundedCornerShape(radiusDp)
                        Box(
                            modifier =
                                Modifier
                                    .size(width = 48.dp, height = 38.dp)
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
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = tileInk.copy(alpha = 0.72f),
                                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 4.dp),
                                )
                            }
                            if (!hideLetters) {
                                Text(
                                    text = letter,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tileInk,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveToneColors(
    surfaceFill: Color,
    scheme: ColorScheme,
    tone: M3eTone,
): Pair<Color, Color> =
    when (tone) {
        M3eTone.PRIMARY -> {
            val fill = surfaceFill.mixWith(scheme.primary, 0.16f)
            fill to scheme.readableOn(fill, scheme.primary, minimum = 3.0)
        }

        M3eTone.TERTIARY -> {
            val fill = surfaceFill.mixWith(scheme.tertiary, 0.16f)
            fill to scheme.readableOn(fill, scheme.tertiary, minimum = 3.0)
        }

        M3eTone.DANGER -> {
            scheme.errorChip(surfaceFill)
        }

        M3eTone.NEUTRAL -> {
            val fill = surfaceFill.mixWith(scheme.onSurface, 0.08f)
            fill to scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
        }
    }
