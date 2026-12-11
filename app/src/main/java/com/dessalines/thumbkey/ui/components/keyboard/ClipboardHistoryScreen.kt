package com.dessalines.thumbkey.ui.components.keyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.dessalines.thumbkey.utils.KeyboardFieldConnection

/**
 * Clipboard history. Pinned clips scroll on the left of the top row; Search, delete-all
 * (unpinned only) and Back stay on the right. A long press opens the full text with the
 * same icon chips on the sheet's right edge.
 *
 * While [searchField] is set, the layout's keys type the query into the pill under that row.
 * The pill is the only search chrome: it replaces the old bar of back, field and back again.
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
    val showQuery = typing || query.isNotEmpty()
    val scheme = MaterialTheme.colorScheme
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

    Column(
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
                .background(panel)
                .padding(horizontal = inset, vertical = ClipboardMetrics.Gap),
        verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
    ) {
        ClipboardTopRow(
            pinned = if (isEnabled) pinned else emptyList(),
            searchEnabled = isEnabled && (clipboardItems.isNotEmpty() || showQuery),
            searchActive = showQuery,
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
            onBack = if (preview == null) onBack else dismissPreview,
            onPinnedClick = onItemClick,
            onPinnedPreview = { previewId = it.id },
        )

        if (showQuery) {
            ClipboardQueryPill(
                query = query,
                typing = typing,
                selection = searchField?.selection,
                vibrateOnTap = vibrateOnTap,
                onClear = { searchField?.clear() ?: onClearQuery() },
                onEdit = {
                    dismissPreview()
                    onSearch()
                },
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxSize().then(if (preview != null) Modifier.clearAndSetSemantics {} else Modifier)) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        !isEnabled -> {
                            ClipboardDisabledView(onGoToClipboardSettings, muted)
                        }

                        clipboardItems.isEmpty() -> {
                            ClipboardMessage(stringResource(R.string.clipboard_empty), muted)
                        }

                        shown.isEmpty() -> {
                            ClipboardMessage(stringResource(R.string.clipboard_search_no_matches), muted)
                        }

                        else -> {
                            ClipboardItemsList(
                                clips = recent,
                                rowShape = rowShape,
                                vibrateOnTap = vibrateOnTap,
                                scrollEnabled = preview == null,
                                onItemClick = onItemClick,
                                onItemPreview = { previewId = it.id },
                            )
                        }
                    }
                }
                if (preview == null) undoBar()
            }

            if (preview != null) {
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .background(scheme.scrim.copy(alpha = 0.45f))
                            .clickable(interactionSource = null, indication = null, onClick = dismissPreview),
                )
                ClipboardContextSheet(
                    item = preview,
                    cornerRadius = cornerRadius,
                    vibrateOnTap = vibrateOnTap,
                    onPaste = {
                        dismissPreview()
                        onItemPaste(preview)
                    },
                    onTogglePin = { onItemTogglePin(preview) },
                    onDelete = {
                        dismissPreview()
                        onItemDelete(preview)
                    },
                    modifier = Modifier.padding(ClipboardMetrics.Gap).fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun ClipboardTopRow(
    pinned: List<ClipboardItem>,
    searchEnabled: Boolean,
    searchActive: Boolean,
    clearEnabled: Boolean,
    vibrateOnTap: Boolean,
    onSearch: () -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
    onPinnedClick: (ClipboardItem) -> Unit,
    onPinnedPreview: (ClipboardItem) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val backdrop = scheme.panel()
    val searchFill =
        if (searchActive) {
            scheme.chipFill(backdrop, listOf(scheme.primary))
        } else {
            scheme.chipFill(backdrop, listOf(scheme.secondaryContainer, scheme.secondary))
        }
    val searchInk =
        scheme.readableOn(
            searchFill,
            if (searchActive) scheme.onPrimary else scheme.onSecondaryContainer,
            minimum = 3.0,
        )
    val clearFill = scheme.chipFill(backdrop, listOf(scheme.errorContainer, scheme.error))
    val clearInk = scheme.readableOn(clearFill, scheme.onErrorContainer, minimum = 3.0)
    val backFill = scheme.chipFill(backdrop, listOf(scheme.primaryContainer, scheme.primary))
    val backInk = scheme.readableOn(backFill, scheme.onPrimaryContainer, minimum = 3.0)

    Row(
        modifier = Modifier.fillMaxWidth().height(ClipboardMetrics.Chip),
        horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LazyRow(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.Gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(pinned, key = { it.id }) { item ->
                PinnedClipboardChip(
                    item = item,
                    vibrateOnTap = vibrateOnTap,
                    onClick = { onPinnedClick(item) },
                    onPreview = { onPinnedPreview(item) },
                )
            }
        }
        ClipboardIconChip(
            icon = Icons.Outlined.Search,
            label = stringResource(R.string.clipboard_search_hint),
            container = searchFill,
            ink = searchInk,
            enabled = searchEnabled,
            vibrateOnTap = vibrateOnTap,
            onClick = onSearch,
        )
        ClipboardIconChip(
            icon = Icons.Outlined.DeleteSweep,
            label = stringResource(R.string.clipboard_clear_unpinned),
            container = clearFill,
            ink = clearInk,
            enabled = clearEnabled,
            vibrateOnTap = vibrateOnTap,
            onClick = onClearAll,
        )
        ClipboardIconChip(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            label = stringResource(R.string.clipboard_back),
            container = backFill,
            ink = backInk,
            vibrateOnTap = vibrateOnTap,
            onClick = onBack,
        )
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
) {
    val shape = RoundedCornerShape(ClipboardMetrics.ChipCorner)
    Box(
        modifier =
            Modifier
                .size(ClipboardMetrics.Chip)
                .clip(shape)
                .background(if (enabled) container else container.copy(alpha = 0.38f))
                .combinedClickable(
                    enabled = enabled,
                    onClickLabel = label,
                    role = Role.Button,
                    hapticFeedbackEnabled = vibrateOnTap,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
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
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
    onPreview: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.chipFill(scheme.panel(), listOf(scheme.primaryContainer, scheme.primary))
    val ink = scheme.readableOn(fill, scheme.onPrimaryContainer)
    val shape = RoundedCornerShape(ClipboardMetrics.ChipCorner)
    Row(
        modifier =
            Modifier
                .widthIn(max = 108.dp)
                .height(ClipboardMetrics.Chip)
                .clip(shape)
                .background(fill)
                .combinedClickable(
                    onClickLabel = stringResource(R.string.clipboard_paste),
                    onLongClickLabel = stringResource(R.string.clipboard_preview),
                    role = Role.Button,
                    hapticFeedbackEnabled = vibrateOnTap,
                    onClick = onClick,
                    onLongClick = onPreview,
                ).padding(horizontal = 10.dp),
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

@Composable
private fun ClipboardQueryPill(
    query: String,
    typing: Boolean,
    selection: TextRange?,
    vibrateOnTap: Boolean,
    onClear: () -> Unit,
    onEdit: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val fill = surface.color
    val ink = scheme.readableOn(fill, scheme.onSurface)
    val muted = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val cursor = scheme.readableOn(fill, scheme.primary, minimum = 3.0)
    val shape = RoundedCornerShape(percent = 50)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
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
    val deleteFill = scheme.chipFill(fill, listOf(scheme.errorContainer, scheme.error))
    val deleteInk = scheme.readableOn(deleteFill, scheme.onErrorContainer, minimum = 3.0)
    val actionFill = scheme.chipFill(fill, listOf(scheme.secondaryContainer, scheme.secondary))
    val actionInk = scheme.readableOn(actionFill, scheme.onSecondaryContainer, minimum = 3.0)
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
            container = actionFill,
            ink = actionInk,
            vibrateOnTap = vibrateOnTap,
            onClick = onTogglePin,
        )
        ClipboardIconChip(
            icon = Icons.Outlined.ContentPaste,
            label = stringResource(R.string.clipboard_paste),
            container = actionFill,
            ink = actionInk,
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
                    ClipboardSheetText(item, ink, muted, Modifier.weight(1f).fillMaxHeight())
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
                    ClipboardSheetText(item, ink, muted, Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ClipboardSheetText(
    item: ClipboardItem,
    ink: Color,
    muted: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = item.text,
            style = MaterialTheme.typography.bodyLarge,
            color = ink,
        )
        Text(
            text = clipboardMeta(item),
            style = MaterialTheme.typography.labelSmall,
            color = muted,
        )
    }
}

@Composable
private fun clipboardMeta(item: ClipboardItem): String {
    val whenText = formatTimestamp(item.timestamp)
    val countText = stringResource(R.string.clipboard_characters, item.text.length)
    return "$whenText · $countText"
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
) {
    val scheme = MaterialTheme.colorScheme
    val fill = scheme.chipFill(scheme.panel(), listOf(scheme.primary))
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
                        contentColor = scheme.readableOn(fill, scheme.onPrimary),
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
