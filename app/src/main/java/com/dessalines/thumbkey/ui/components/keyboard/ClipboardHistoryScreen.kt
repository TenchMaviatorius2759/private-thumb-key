package com.dessalines.thumbkey.ui.components.keyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.ClipboardItem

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
    query: String,
    keyPadding: Int,
    cornerRadius: Float,
    vibrateOnTap: Boolean,
    modifier: Modifier = Modifier,
    undoBar: @Composable () -> Unit = {},
) {
    val shownItems = remember(clipboardItems, query) { searchClipboardItems(clipboardItems, query) }
    val (pinnedItems, unpinnedItems) = remember(shownItems) { shownItems.partition { it.isPinned } }
    var previewId by remember(query, isEnabled) { mutableStateOf<Int?>(null) }
    val preview = shownItems.firstOrNull { it.id == previewId }
    LaunchedEffect(preview) { if (preview == null) previewId = null }
    val dismissPreview = { previewId = null }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = keyPadding.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp)) {
            // Reserve room for the carousel even when the floating keyboard is narrow.
            val actionSize = ((maxWidth - 12.dp).coerceAtLeast(0.dp) / 4).coerceAtMost(44.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val carouselModifier = Modifier.weight(1f)
                if (isEnabled && pinnedItems.isNotEmpty()) {
                    LazyRow(
                        modifier = carouselModifier,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(pinnedItems, key = { it.id }) { item ->
                            PinnedClipboardChip(
                                item = item,
                                selected = preview?.id == item.id,
                                dimmed = preview != null && preview.id != item.id,
                                onClick = { onItemClick(item) },
                                onPreview = { previewId = item.id },
                                vibrateOnTap = vibrateOnTap,
                            )
                        }
                    }
                } else {
                    Box(modifier = carouselModifier)
                }

                val colors = MaterialTheme.colorScheme
                if (isEnabled) {
                    ClipboardActionChip(
                        icon = Icons.Outlined.Search,
                        modifier = Modifier.size(actionSize),
                        label = stringResource(R.string.clipboard_search_hint),
                        containerColor = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                        enabled = clipboardItems.isNotEmpty(),
                        onClick = onSearch,
                    )
                    ClipboardActionChip(
                        icon = Icons.Outlined.DeleteSweep,
                        modifier = Modifier.size(actionSize),
                        label = stringResource(R.string.clipboard_clear_all),
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                        enabled = clipboardItems.any { !it.isPinned },
                        onClick = {
                            dismissPreview()
                            onClearAll()
                        },
                    )
                }
                ClipboardActionChip(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    modifier = Modifier.size(actionSize),
                    label = stringResource(R.string.clipboard_back),
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                    onClick = if (preview == null) onBack else dismissPreview,
                )
            }
        }

        if (isEnabled && query.isNotBlank()) {
            Text(
                text = query,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        ClipboardPreviewLayout(
            item = preview,
            onDismiss = dismissPreview,
            onPaste = onItemPaste,
            onDelete = onItemDelete,
            onTogglePin = onItemTogglePin,
            modifier = Modifier.weight(1f),
            undoBar = undoBar,
        ) {
            when {
                !isEnabled -> {
                    ClipboardDisabledView(onGoToClipboardSettings, cornerRadius)
                }

                clipboardItems.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.clipboard_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                shownItems.isEmpty() -> {
                    NoMatches(stringResource(R.string.clipboard_search_no_matches))
                }

                else -> {
                    ClipboardItemsList(
                        clips = unpinnedItems,
                        onItemClick = onItemClick,
                        onItemPreview = { previewId = it.id },
                        cornerRadius = cornerRadius,
                        vibrateOnTap = vibrateOnTap,
                        scrollEnabled = preview == null,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipboardDisabledView(
    onGoToClipboardSettings: () -> Unit,
    cornerRadius: Float,
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.clipboard_disabled),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onGoToClipboardSettings,
                shape = RoundedCornerShape(cornerRadius.dp),
            ) {
                Text(stringResource(R.string.clipboard_go_to_settings))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClipboardActionChip(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = RoundedCornerShape(14.dp),
            colors =
                IconButtonDefaults.filledIconButtonColors(
                    containerColor = containerColor,
                    contentColor = contentColor,
                ),
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun PinnedClipboardChip(
    item: ClipboardItem,
    selected: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit,
    onPreview: () -> Unit,
    vibrateOnTap: Boolean,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier =
            Modifier
                .widthIn(max = 144.dp)
                .then(if (dimmed) Modifier.blur(4.dp) else Modifier)
                .heightIn(min = 40.dp)
                .clip(shape)
                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer)
                .combinedClickable(
                    onClickLabel = stringResource(R.string.clipboard_paste),
                    onLongClickLabel = stringResource(R.string.clipboard_preview),
                    onClick = onClick,
                    onLongClick = onPreview,
                    hapticFeedbackEnabled = vibrateOnTap,
                ).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            Icons.Outlined.PushPin,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
        )
        Text(
            text = item.singleLinePreview(),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
        )
    }
}

private fun ClipboardItem.singleLinePreview(): String = text.replace("\n", " ").replace("\r", "")

private fun formatTimestamp(timestamp: Long): String =
    android.text.format.DateUtils
        .getRelativeTimeSpanString(
            timestamp,
            System.currentTimeMillis(),
            android.text.format.DateUtils.SECOND_IN_MILLIS,
            android.text.format.DateUtils.FORMAT_ABBREV_RELATIVE,
        ).toString()

@Composable
private fun ClipboardPin() {
    Icon(
        imageVector = Icons.Outlined.PushPin,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun ClipboardMetadata(
    item: ClipboardItem,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val labels =
        listOf(
            formatTimestamp(item.timestamp),
            stringResource(R.string.clipboard_characters, item.text.length),
        )
    Column(modifier = modifier, horizontalAlignment = if (compact) Alignment.End else Alignment.Start) {
        for (label in labels) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = if (compact) TextAlign.End else TextAlign.Start,
                maxLines = if (compact) 1 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun ClipboardItemsList(
    clips: List<ClipboardItem>,
    onItemClick: (ClipboardItem) -> Unit,
    onItemPreview: (ClipboardItem) -> Unit,
    cornerRadius: Float,
    vibrateOnTap: Boolean,
    scrollEnabled: Boolean,
    listState: LazyListState = rememberLazyListState(),
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        userScrollEnabled = scrollEnabled,
    ) {
        items(clips.size, key = { clips[it].id }) { index ->
            val item = clips[index]
            ClipboardItemRow(
                item = item,
                onClick = { onItemClick(item) },
                onPreview = { onItemPreview(item) },
                cornerRadius = cornerRadius,
                first = index == 0,
                last = index == clips.lastIndex,
                vibrateOnTap = vibrateOnTap,
            )
        }
    }
}

@Composable
private fun ClipboardItemRow(
    item: ClipboardItem,
    onClick: () -> Unit,
    onPreview: () -> Unit,
    cornerRadius: Float,
    first: Boolean,
    last: Boolean,
    vibrateOnTap: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = if (first) cornerRadius.dp else 4.dp,
                        topEnd = if (first) cornerRadius.dp else 4.dp,
                        bottomStart = if (last) cornerRadius.dp else 4.dp,
                        bottomEnd = if (last) cornerRadius.dp else 4.dp,
                    ),
                ).background(colors.surfaceContainer)
                .combinedClickable(
                    onClickLabel = stringResource(R.string.clipboard_paste),
                    onLongClickLabel = stringResource(R.string.clipboard_preview),
                    onClick = onClick,
                    onLongClick = onPreview,
                    hapticFeedbackEnabled = vibrateOnTap,
                ).padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val metadataWidth = maxWidth * 0.42f
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (item.isPinned) ClipboardPin()
            Text(
                text = item.singleLinePreview(),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
                modifier = Modifier.weight(1f),
            )
            ClipboardMetadata(item, compact = true, modifier = Modifier.widthIn(max = metadataWidth))
        }
    }
}

@Composable
internal fun ClipboardPreviewLayout(
    item: ClipboardItem?,
    onDismiss: () -> Unit,
    onPaste: (ClipboardItem) -> Unit,
    onDelete: (ClipboardItem) -> Unit,
    onTogglePin: (ClipboardItem) -> Unit,
    modifier: Modifier = Modifier,
    undoBar: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val backdrop =
            if (item == null) {
                Modifier
            } else {
                Modifier.blur(4.dp).clearAndSetSemantics {}
            }
        Column(modifier = Modifier.matchParentSize().then(backdrop)) {
            Box(modifier = Modifier.weight(1f)) { content() }
            if (item == null) undoBar()
        }

        if (item != null) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.12f))
                        .clickable(interactionSource = null, indication = null, onClick = onDismiss)
                        .clearAndSetSemantics {},
            )
            key(item.id) {
                ClipboardPreviewCard(
                    item = item,
                    onDismiss = onDismiss,
                    onPaste = {
                        onDismiss()
                        onPaste(item)
                    },
                    onTogglePin = {
                        onDismiss()
                        onTogglePin(item)
                    },
                    onDelete = {
                        onDismiss()
                        onDelete(item)
                    },
                )
            }
        }
    }
}

@Composable
private fun ClipboardPreviewCard(
    item: ClipboardItem,
    onDismiss: () -> Unit,
    onPaste: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val title = stringResource(R.string.clipboard_preview)
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .semantics { paneTitle = title },
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.primary),
        shadowElevation = 4.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.clipboard_preview_close),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(
                modifier =
                    Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(text = item.text, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ClipboardMetadata(item, compact = false, modifier = Modifier.weight(1f))
                ClipboardActionChip(
                    Icons.Outlined.ContentPaste,
                    stringResource(R.string.clipboard_paste),
                    colors.secondaryContainer,
                    colors.onSecondaryContainer,
                    modifier = Modifier.size(40.dp),
                    onClick = onPaste,
                )
                ClipboardActionChip(
                    Icons.Outlined.PushPin,
                    stringResource(if (item.isPinned) R.string.clipboard_unpin else R.string.clipboard_pin),
                    colors.secondaryContainer,
                    colors.onSecondaryContainer,
                    modifier = Modifier.size(40.dp),
                    onClick = onTogglePin,
                )
                ClipboardActionChip(
                    Icons.Outlined.Delete,
                    stringResource(R.string.clipboard_delete),
                    colors.errorContainer,
                    colors.onErrorContainer,
                    modifier = Modifier.size(40.dp),
                    onClick = onDelete,
                )
            }
        }
    }
}
