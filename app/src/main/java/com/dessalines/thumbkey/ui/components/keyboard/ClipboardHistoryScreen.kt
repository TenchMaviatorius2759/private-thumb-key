package com.dessalines.thumbkey.ui.components.keyboard

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.ClipboardItem
import com.dessalines.thumbkey.db.clipboardMetadataLine
import com.dessalines.thumbkey.utils.KeyboardFieldConnection

/**
 * Clipboard history. Pinned clips scroll on the left of the top row; Search, delete-all
 * (unpinned only) and Back stay on the right, in one theme palette. A long press blurs that
 * background and opens the full text. Holding a pin blurs the same background, including the
 * pin row. The selected pin uses a theme accent the other pins do not.
 *
 * While a query is open, matches are one list above the field. A pinned match is a chip in
 * that list, with a pin icon and the accent. The field is the bottom row, just above the
 * keys, with a round Back on its right.
 */
@Composable
fun ClipboardHistoryScreen(
    clipboardItems: List<ClipboardItem>,
    isEnabled: Boolean,
    onItemClick: (ClipboardItem) -> Unit,
    onItemPaste: (ClipboardItem) -> Unit,
    onItemDelete: (ClipboardItem) -> Unit,
    onItemTogglePin: (ClipboardItem) -> Unit,
    onBack: () -> Unit,
    onClearAll: () -> Unit,
    onGoToClipboardSettings: () -> Unit,
    onSearch: () -> Unit,
    onClearQuery: () -> Unit,
    query: String,
    searchField: KeyboardFieldConnection?,
    keyPadding: Int,
    cornerRadius: Float,
    vibrateOnTap: Boolean,
    showCharacterCount: Boolean = true,
    showCopiedAt: Boolean = true,
    selectedPinId: Int? = null,
    onSelectPin: (Int) -> Unit = {},
    overlay: Boolean = false,
    modifier: Modifier = Modifier,
    undoBar: @Composable () -> Unit = {},
) {
    val shown = remember(clipboardItems, query) { searchClipboardItems(clipboardItems, query) }
    val (pinned, recent) = remember(shown) { shown.partition { it.isPinned } }
    var previewId by remember(query, isEnabled) { mutableStateOf<Int?>(null) }
    val preview = shown.firstOrNull { it.id == previewId }
    LaunchedEffect(preview) {
        if (preview == null) previewId = null
    }
    val dismissPreview = { previewId = null }
    val typing = searchField != null
    val searching = typing || query.isNotEmpty()
    val scheme = MaterialTheme.colorScheme
    val palette = scheme.clipboardPalette()
    val panel = scheme.panel()
    val muted = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)
    val rowShape = RoundedCornerShape(cornerRadius.coerceAtLeast(12f).dp)
    val inset = maxOf(keyPadding, 8).dp
    val panelHeight =
        if (!overlay) {
            null
        } else if (preview != null) {
            ClipboardMetrics.PanelMinHeight
        } else {
            ClipboardMetrics.SearchMinHeight
        }
    val openPreview = { item: ClipboardItem ->
        if (item.isPinned) onSelectPin(item.id)
        previewId = item.id
    }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .then(
                    if (panelHeight != null) {
                        Modifier.height(panelHeight)
                    } else {
                        Modifier.fillMaxSize()
                    },
                ).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(panel),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .then(
                        if (preview != null) {
                            Modifier.blur(ClipboardMetrics.Blur).clearAndSetSemantics {}
                        } else {
                            Modifier
                        },
                    ).padding(horizontal = inset, vertical = ClipboardMetrics.Gap),
            verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
        ) {
            if (!searching) {
                ClipboardTopRow(
                    pinned = if (isEnabled) pinned else emptyList(),
                    selectedPinId = selectedPinId,
                    palette = palette,
                    searchEnabled = isEnabled && clipboardItems.isNotEmpty(),
                    clearEnabled = isEnabled && clipboardItems.any { !it.isPinned },
                    vibrateOnTap = vibrateOnTap,
                    onSearch = {
                        dismissPreview()
                        onSearch()
                    },
                    onClearAll = {
                        if (preview?.isPinned != true) dismissPreview()
                        onClearAll()
                    },
                    onBack = onBack,
                    onPinnedClick = onItemClick,
                    onPinnedPreview = openPreview,
                    onSelectPin = onSelectPin,
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    !isEnabled -> {
                        ClipboardDisabledView(onGoToClipboardSettings, muted, palette)
                    }

                    clipboardItems.isEmpty() -> {
                        ClipboardMessage(stringResource(R.string.clipboard_empty), muted)
                    }

                    shown.isEmpty() -> {
                        ClipboardMessage(stringResource(R.string.clipboard_search_no_matches), muted)
                    }

                    searching -> {
                        ClipboardMatches(
                            pinned = pinned,
                            recent = recent,
                            selectedPinId = selectedPinId,
                            palette = palette,
                            rowShape = rowShape,
                            vibrateOnTap = vibrateOnTap,
                            scrollEnabled = preview == null,
                            onItemClick = onItemClick,
                            onItemPreview = openPreview,
                            onSelectPin = onSelectPin,
                        )
                    }

                    else -> {
                        ClipboardItemsList(
                            clips = recent,
                            rowShape = rowShape,
                            vibrateOnTap = vibrateOnTap,
                            scrollEnabled = preview == null,
                            onItemClick = onItemClick,
                            onItemPreview = openPreview,
                        )
                    }
                }
            }

            if (preview == null) undoBar()

            if (searching) {
                ClipboardSearchBar(
                    query = query,
                    typing = typing,
                    selection = searchField?.selection,
                    palette = palette,
                    vibrateOnTap = vibrateOnTap,
                    onClear = { searchField?.clear() ?: onClearQuery() },
                    onEdit = {
                        dismissPreview()
                        onSearch()
                    },
                    onBack = onBack,
                )
            }
        }

        if (preview != null) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(scheme.scrim.copy(alpha = 0.22f))
                        .clickable(interactionSource = null, indication = null, onClick = dismissPreview),
            )
            ClipboardContextSheet(
                item = preview,
                cornerRadius = cornerRadius,
                vibrateOnTap = vibrateOnTap,
                showCharacterCount = showCharacterCount,
                showCopiedAt = showCopiedAt,
                palette = palette,
                onPaste = {
                    dismissPreview()
                    onItemPaste(preview)
                },
                onTogglePin = { onItemTogglePin(preview) },
                onDelete = {
                    dismissPreview()
                    onItemDelete(preview)
                },
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(ClipboardMetrics.Gap)
                        .fillMaxWidth()
                        .fillMaxHeight(0.72f),
            )
        }
    }
}

@Composable
private fun ClipboardTopRow(
    pinned: List<ClipboardItem>,
    selectedPinId: Int?,
    palette: ClipboardPalette,
    searchEnabled: Boolean,
    clearEnabled: Boolean,
    vibrateOnTap: Boolean,
    onSearch: () -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    onPinnedClick: (ClipboardItem) -> Unit,
    onPinnedPreview: (ClipboardItem) -> Unit,
    onSelectPin: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(ClipboardMetrics.Chip),
        horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The scroller is clipped to its slot, so a pin cannot draw under the action chips.
        Box(modifier = Modifier.weight(1f).fillMaxHeight().clipToBounds()) {
            LazyRow(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(pinned, key = { it.id }) { item ->
                    val selected = item.id == selectedPinId
                    PinnedClipboardChip(
                        item = item,
                        fill = if (selected) palette.selected else palette.control,
                        ink = if (selected) palette.onSelected else palette.onControl,
                        vibrateOnTap = vibrateOnTap,
                        onClick = {
                            onSelectPin(item.id)
                            onPinnedClick(item)
                        },
                        onPreview = { onPinnedPreview(item) },
                    )
                }
            }
        }
        ClipboardIconChip(
            icon = Icons.Outlined.Search,
            label = stringResource(R.string.clipboard_search_hint),
            container = palette.control,
            ink = palette.onControl,
            enabled = searchEnabled,
            vibrateOnTap = vibrateOnTap,
            onClick = onSearch,
        )
        ClipboardIconChip(
            icon = Icons.Outlined.DeleteSweep,
            label = stringResource(R.string.clipboard_clear_unpinned),
            container = palette.danger,
            ink = palette.onDanger,
            enabled = clearEnabled,
            vibrateOnTap = vibrateOnTap,
            onClick = onClearAll,
        )
        ClipboardIconChip(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            label = stringResource(R.string.clipboard_back),
            container = palette.control,
            ink = palette.onControl,
            vibrateOnTap = vibrateOnTap,
            onClick = onBack,
        )
    }
}

private const val CHIP_PRESSED_SCALE = 0.92f

@Composable
private fun ClipboardChipSurface(
    modifier: Modifier,
    shape: Shape,
    container: Color,
    rippleColor: Color,
    enabled: Boolean,
    hapticFeedbackEnabled: Boolean,
    onClickLabel: String,
    onClick: () -> Unit,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) CHIP_PRESSED_SCALE else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "clipboardChipPress",
    )
    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(shape)
                .background(if (enabled) container else container.copy(alpha = 0.38f))
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(color = rippleColor),
                    enabled = enabled,
                    onClickLabel = onClickLabel,
                    onLongClickLabel = onLongClickLabel,
                    role = Role.Button,
                    hapticFeedbackEnabled = hapticFeedbackEnabled,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun ClipboardIconChip(
    icon: ImageVector,
    label: String,
    container: Color,
    ink: Color,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(ClipboardMetrics.ChipCorner),
) {
    ClipboardChipSurface(
        modifier = Modifier.size(ClipboardMetrics.Chip),
        shape = shape,
        container = container,
        rippleColor = ink,
        enabled = enabled,
        hapticFeedbackEnabled = vibrateOnTap,
        onClickLabel = label,
        onClick = onClick,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(ClipboardMetrics.Icon),
            tint = if (enabled) ink else ink.copy(alpha = 0.38f),
        )
    }
}

@Composable
private fun PinnedClipboardChip(
    item: ClipboardItem,
    fill: Color,
    ink: Color,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
    onPreview: () -> Unit,
) {
    ClipboardChipSurface(
        modifier = Modifier.widthIn(max = 108.dp).height(ClipboardMetrics.Chip),
        shape = RoundedCornerShape(ClipboardMetrics.ChipCorner),
        container = fill,
        rippleColor = ink,
        enabled = true,
        hapticFeedbackEnabled = vibrateOnTap,
        onClickLabel = stringResource(R.string.clipboard_paste),
        onLongClickLabel = stringResource(R.string.clipboard_preview),
        onClick = onClick,
        onLongClick = onPreview,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.PushPin,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = ink,
            )
            Text(
                text = item.singleLinePreview(),
                modifier = Modifier.widthIn(max = 68.dp),
                style = MaterialTheme.typography.labelLarge,
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
        }
    }
}

@Composable
private fun ClipboardSearchBar(
    query: String,
    typing: Boolean,
    selection: TextRange?,
    palette: ClipboardPalette,
    vibrateOnTap: Boolean,
    onClear: () -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(ClipboardMetrics.Chip),
        horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClipboardQueryPill(
            query = query,
            typing = typing,
            selection = selection,
            palette = palette,
            vibrateOnTap = vibrateOnTap,
            onClear = onClear,
            onEdit = onEdit,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        ClipboardIconChip(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            label = stringResource(R.string.clipboard_back),
            container = palette.control,
            ink = palette.onControl,
            vibrateOnTap = vibrateOnTap,
            onClick = onBack,
            shape = CircleShape,
        )
    }
}

@Composable
private fun ClipboardQueryPill(
    query: String,
    typing: Boolean,
    selection: TextRange?,
    palette: ClipboardPalette,
    vibrateOnTap: Boolean,
    onClear: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val fill = surface.color
    val ink = scheme.readableOn(fill, scheme.onSurface)
    val muted = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val cursor = scheme.readableOn(fill, palette.selected, minimum = 3.0)
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier =
            modifier
                .height(ClipboardMetrics.Chip)
                .clip(shape)
                .background(fill)
                .then(
                    if (surface.border != null) {
                        Modifier.border(1.dp, surface.border, shape)
                    } else {
                        Modifier
                    },
                ).then(
                    if (typing) {
                        Modifier
                    } else {
                        Modifier.clickable(onClick = onEdit, role = Role.Button)
                    },
                ).padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = cursor,
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (typing) QueryCursor(cursor)
                    Text(
                        text = stringResource(R.string.clipboard_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                QueryGlyphs(query, if (typing) selection else null, ink, cursor)
            }
        }
        if (query.isNotEmpty()) {
            val clearLabel = stringResource(R.string.sketch_clear_search)
            Box(
                modifier =
                    Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(ClipboardMetrics.ChipCorner))
                        .combinedClickable(
                            onClickLabel = clearLabel,
                            role = Role.Button,
                            hapticFeedbackEnabled = vibrateOnTap,
                            onClick = onClear,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = clearLabel,
                    modifier = Modifier.size(18.dp),
                    tint = ink,
                )
            }
        }
    }
}

@Composable
private fun QueryGlyphs(
    query: String,
    selection: TextRange?,
    ink: Color,
    cursor: Color,
) {
    val scroll = rememberScrollState()
    val cursorAtEnd = selection == null || (selection.collapsed && selection.end >= query.length)
    LaunchedEffect(query, selection, scroll.maxValue) {
        if (cursorAtEnd) scroll.scrollTo(scroll.maxValue)
    }
    Row(
        modifier = Modifier.horizontalScroll(scroll),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val style = MaterialTheme.typography.bodyMedium
        if (selection == null || !selection.collapsed) {
            Text(text = query, style = style, color = ink, maxLines = 1, softWrap = false)
        } else {
            val index = selection.start.coerceIn(0, query.length)
            if (index > 0) {
                Text(
                    text = query.substring(0, index),
                    style = style,
                    color = ink,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            QueryCursor(cursor)
            if (index < query.length) {
                Text(
                    text = query.substring(index),
                    style = style,
                    color = ink,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun QueryCursor(color: Color) {
    Box(
        modifier =
            Modifier
                .padding(horizontal = 1.dp)
                .width(2.dp)
                .height(18.dp)
                .background(color),
    )
}

@Composable
private fun ClipboardMatches(
    pinned: List<ClipboardItem>,
    recent: List<ClipboardItem>,
    selectedPinId: Int?,
    palette: ClipboardPalette,
    rowShape: RoundedCornerShape,
    vibrateOnTap: Boolean,
    scrollEnabled: Boolean,
    onItemClick: (ClipboardItem) -> Unit,
    onItemPreview: (ClipboardItem) -> Unit,
    onSelectPin: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap, Alignment.Bottom),
        userScrollEnabled = scrollEnabled,
    ) {
        items(pinned, key = { it.id }) { item ->
            val selected = item.id == selectedPinId
            PinnedClipboardChip(
                item = item,
                fill = if (selected) palette.selected else palette.accent,
                ink = if (selected) palette.onSelected else palette.onAccent,
                vibrateOnTap = vibrateOnTap,
                onClick = {
                    onSelectPin(item.id)
                    onItemClick(item)
                },
                onPreview = { onItemPreview(item) },
            )
        }
        items(recent, key = { it.id }) { item ->
            ClipboardItemRow(
                item = item,
                shape = rowShape,
                vibrateOnTap = vibrateOnTap,
                onClick = { onItemClick(item) },
                onPreview = { onItemPreview(item) },
            )
        }
    }
}

@Composable
private fun ClipboardItemsList(
    clips: List<ClipboardItem>,
    rowShape: RoundedCornerShape,
    vibrateOnTap: Boolean,
    scrollEnabled: Boolean,
    onItemClick: (ClipboardItem) -> Unit,
    onItemPreview: (ClipboardItem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 2.dp),
        verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
        userScrollEnabled = scrollEnabled,
    ) {
        items(clips, key = { it.id }) { item ->
            ClipboardItemRow(
                item = item,
                shape = rowShape,
                vibrateOnTap = vibrateOnTap,
                onClick = { onItemClick(item) },
                onPreview = { onItemPreview(item) },
            )
        }
    }
}

@Composable
private fun ClipboardItemRow(
    item: ClipboardItem,
    shape: RoundedCornerShape,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
    onPreview: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = ClipboardMetrics.RowMin)
                .clip(shape)
                .background(surface.color)
                .then(
                    if (surface.border != null) {
                        Modifier.border(1.dp, surface.border, shape)
                    } else {
                        Modifier
                    },
                ).combinedClickable(
                    onClickLabel = stringResource(R.string.clipboard_paste),
                    onLongClickLabel = stringResource(R.string.clipboard_preview),
                    hapticFeedbackEnabled = vibrateOnTap,
                    onClick = onClick,
                    onLongClick = onPreview,
                ).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = item.singleLinePreview(),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = ink,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
        )
    }
}

@Composable
private fun ClipboardContextSheet(
    item: ClipboardItem,
    cornerRadius: Float,
    vibrateOnTap: Boolean,
    showCharacterCount: Boolean,
    showCopiedAt: Boolean,
    palette: ClipboardPalette,
    onPaste: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val fill = surface.color
    val ink = scheme.readableOn(fill, scheme.onSurface)
    val muted = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val shape = RoundedCornerShape(cornerRadius.coerceAtLeast(16f).dp)
    val title = stringResource(R.string.clipboard_preview)
    val pinLabel = stringResource(if (item.isPinned) R.string.clipboard_unpin else R.string.clipboard_pin)
    val (deleteFill, deleteInk) = scheme.errorChip(fill)
    val actions = @Composable {
        ClipboardIconChip(
            icon = Icons.Outlined.Delete,
            label = stringResource(R.string.clipboard_delete),
            container = deleteFill,
            ink = deleteInk,
            vibrateOnTap = vibrateOnTap,
            onClick = onDelete,
        )
        ClipboardIconChip(
            icon = if (item.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
            label = pinLabel,
            container = palette.control,
            ink = palette.onControl,
            vibrateOnTap = vibrateOnTap,
            onClick = onTogglePin,
        )
        ClipboardIconChip(
            icon = Icons.Outlined.ContentPaste,
            label = stringResource(R.string.clipboard_paste),
            container = palette.control,
            ink = palette.onControl,
            vibrateOnTap = vibrateOnTap,
            onClick = onPaste,
        )
    }
    Surface(
        modifier =
            modifier
                .clickable(interactionSource = null, indication = null, onClick = {})
                .semantics { paneTitle = title },
        color = fill,
        contentColor = ink,
        shape = shape,
        border = surface.border?.let { BorderStroke(1.dp, it) },
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(ClipboardMetrics.Gap)) {
            val stack = maxHeight >= ClipboardMetrics.Chip * 3 + ClipboardMetrics.Gap * 2
            if (stack) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
                ) {
                    ClipboardSheetText(
                        item,
                        showCharacterCount,
                        showCopiedAt,
                        ink,
                        muted,
                        Modifier.weight(1f).fillMaxHeight(),
                    )
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap, Alignment.CenterVertically),
                    ) {
                        actions()
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap, Alignment.End),
                    ) {
                        actions()
                    }
                    ClipboardSheetText(
                        item,
                        showCharacterCount,
                        showCopiedAt,
                        ink,
                        muted,
                        Modifier.weight(1f).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipboardSheetText(
    item: ClipboardItem,
    showCharacterCount: Boolean,
    showCopiedAt: Boolean,
    ink: Color,
    muted: Color,
    modifier: Modifier = Modifier,
) {
    val meta =
        clipboardMetadataLine(
            if (showCopiedAt) formatTimestamp(item.timestamp) else null,
            if (showCharacterCount) stringResource(R.string.clipboard_characters, item.text.length) else null,
        )
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = item.text,
            style = MaterialTheme.typography.bodyLarge,
            color = ink,
        )
        if (meta != null) {
            Text(
                text = meta,
                style = MaterialTheme.typography.labelSmall,
                color = muted,
            )
        }
    }
}

@Composable
private fun ClipboardMessage(
    text: String,
    color: Color,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = color,
        )
    }
}

@Composable
private fun ClipboardDisabledView(
    onGoToClipboardSettings: () -> Unit,
    muted: Color,
    palette: ClipboardPalette,
) {
    val fill = palette.control
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.clipboard_disabled),
                style = MaterialTheme.typography.bodyLarge,
                color = muted,
            )
            Button(
                onClick = onGoToClipboardSettings,
                shape = RoundedCornerShape(ClipboardMetrics.ChipCorner),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = fill,
                        contentColor = palette.onControl,
                    ),
            ) {
                Text(text = stringResource(R.string.clipboard_go_to_settings))
            }
        }
    }
}

private fun ClipboardItem.singleLinePreview(): String = text.replace('\n', ' ').replace('\r', ' ')

private fun formatTimestamp(timestamp: Long): String =
    android.text.format.DateUtils
        .getRelativeTimeSpanString(
            timestamp,
            System.currentTimeMillis(),
            android.text.format.DateUtils.SECOND_IN_MILLIS,
            android.text.format.DateUtils.FORMAT_ABBREV_RELATIVE,
        ).toString()
