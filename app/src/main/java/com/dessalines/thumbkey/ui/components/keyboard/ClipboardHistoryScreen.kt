package com.dessalines.thumbkey.ui.components.keyboard

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.ClipboardClassification
import com.dessalines.thumbkey.db.ClipboardContentKind
import com.dessalines.thumbkey.db.ClipboardFilter
import com.dessalines.thumbkey.db.ClipboardItem
import com.dessalines.thumbkey.db.classifyClipboardItem
import com.dessalines.thumbkey.db.clipboardMetadataLine
import com.dessalines.thumbkey.db.isFullSpanClipboardCard
import com.dessalines.thumbkey.db.matchesClipboardFilter
import com.dessalines.thumbkey.ui.theme.composeRipple
import com.dessalines.thumbkey.utils.KeyboardFieldConnection

private const val CHIP_PRESSED_SCALE = 0.90f
private const val CARD_PRESSED_SCALE = 0.97f
private const val MASKED_BULLETS = "••••••••••"

@Composable
fun ClipboardHistoryScreen(
    clipboardItems: List<ClipboardItem>,
    isEnabled: Boolean,
    onItemClick: (ClipboardItem) -> Unit,
    onPasteText: (String, ClipboardItem?) -> Unit,
    onItemDelete: (ClipboardItem) -> Unit,
    onItemsDelete: (List<Int>) -> Unit,
    onItemTogglePin: (ClipboardItem) -> Unit,
    onItemsPin: (List<Int>) -> Unit,
    onItemToggleSensitive: (ClipboardItem) -> Unit,
    onCreateTemplate: () -> Unit,
    onEditItem: (ClipboardItem) -> Unit,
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
    overlay: Boolean = false,
    modifier: Modifier = Modifier,
    undoBar: @Composable () -> Unit = {},
) {
    val searched = remember(clipboardItems, query) { searchClipboardItems(clipboardItems, query) }
    val classifications =
        remember(clipboardItems) {
            clipboardItems.associate { it.id to classifyClipboardItem(it) }
        }
    var activeFilter by remember { mutableStateOf(ClipboardFilter.ALL) }
    var selectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Int>()) }
    var revealedIds by remember { mutableStateOf(emptySet<Int>()) }
    var previewId by remember(query, isEnabled) { mutableStateOf<Int?>(null) }

    LaunchedEffect(clipboardItems) {
        val validIds = clipboardItems.map { it.id }.toSet()
        selectedIds = selectedIds.intersect(validIds)
        revealedIds = revealedIds.intersect(validIds)
        if (clipboardItems.isEmpty()) selectMode = false
    }

    val filtered =
        remember(searched, classifications, activeFilter) {
            searched.filter { item ->
                val cls = classifications[item.id] ?: classifyClipboardItem(item)
                matchesClipboardFilter(item, cls, activeFilter)
            }
        }
    val preview = searched.firstOrNull { it.id == previewId }
    var lastPreview by remember { mutableStateOf<ClipboardItem?>(null) }
    if (preview != null) lastPreview = preview

    LaunchedEffect(preview) {
        if (preview == null) previewId = null
    }

    val dismissPreview = { previewId = null }
    val typing = searchField != null
    val searching = typing || query.isNotEmpty()
    val scheme = MaterialTheme.colorScheme
    val palette = scheme.clipboardPalette()
    val panel = scheme.panel()
    val headerInk = scheme.readableOn(panel, scheme.onSurface)
    val muted = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)
    val inset = maxOf(keyPadding, 8).dp
    val panelHeight =
        when {
            !overlay -> null
            preview != null -> ClipboardMetrics.panelMinHeight
            else -> ClipboardMetrics.searchMinHeight
        }
    val blurRadiusState =
        animateDpAsState(
            targetValue = if (preview != null) ClipboardMetrics.blur else 0.dp,
            animationSpec = ClipboardMotion.effectsDp(),
            label = "clipboardBlur",
        )

    val counts =
        remember(searched, classifications) {
            mapOf(
                ClipboardFilter.ALL to searched.size,
                ClipboardFilter.PINNED to searched.count { it.isPinned },
                ClipboardFilter.SMART to
                    searched.count { item ->
                        val cls = classifications[item.id] ?: classifyClipboardItem(item)
                        matchesClipboardFilter(item, cls, ClipboardFilter.SMART)
                    },
                ClipboardFilter.SENSITIVE to searched.count { it.isSensitive },
            )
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
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val radiusPx = blurRadiusState.value.toPx()
                            renderEffect =
                                if (radiusPx > 0.5f) {
                                    BlurEffect(radiusPx, radiusPx, TileMode.Clamp)
                                } else {
                                    null
                                }
                        }
                    }.then(
                        if (preview != null) {
                            Modifier.clearAndSetSemantics {}
                        } else {
                            Modifier
                        },
                    ).padding(horizontal = inset, vertical = ClipboardMetrics.gap),
            verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.gap),
        ) {
            if (!searching) {
                if (selectMode) {
                    ClipboardBatchBar(
                        selectedCount = selectedIds.size,
                        palette = palette,
                        vibrateOnTap = vibrateOnTap,
                        onPinSelected = {
                            onItemsPin(selectedIds.toList())
                            selectMode = false
                            selectedIds = emptySet()
                        },
                        onDeleteSelected = {
                            val ids = selectedIds.toList()
                            selectMode = false
                            selectedIds = emptySet()
                            onItemsDelete(ids)
                        },
                        onClose = {
                            selectMode = false
                            selectedIds = emptySet()
                        },
                    )
                } else {
                    ClipboardTopBar(
                        itemCount = clipboardItems.size,
                        headerInk = headerInk,
                        palette = palette,
                        isEnabled = isEnabled,
                        hasItems = clipboardItems.isNotEmpty(),
                        hasUnpinned = clipboardItems.any { !it.isPinned },
                        vibrateOnTap = vibrateOnTap,
                        onCreateTemplate = {
                            dismissPreview()
                            onCreateTemplate()
                        },
                        onSearch = {
                            dismissPreview()
                            onSearch()
                        },
                        onEnterSelectMode = {
                            dismissPreview()
                            selectMode = true
                            selectedIds = emptySet()
                        },
                        onClearAll = {
                            if (preview?.isPinned != true) dismissPreview()
                            onClearAll()
                        },
                        onBack = onBack,
                    )
                }
            }

            if (isEnabled && clipboardItems.isNotEmpty()) {
                ClipboardFilterBar(
                    activeFilter = activeFilter,
                    counts = counts,
                    palette = palette,
                    vibrateOnTap = vibrateOnTap,
                    onSelectFilter = { activeFilter = it },
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    !isEnabled -> {
                        ClipboardDisabledView(onGoToClipboardSettings, muted, palette)
                    }

                    clipboardItems.isEmpty() -> {
                        ClipboardMessage(
                            text = stringResource(R.string.clipboard_empty),
                            color = muted,
                        )
                    }

                    filtered.isEmpty() -> {
                        ClipboardEmptyFilterMessage(
                            text =
                                if (query.isNotEmpty()) {
                                    stringResource(R.string.clipboard_search_no_matches)
                                } else {
                                    stringResource(R.string.clipboard_filter_empty)
                                },
                            showReset = activeFilter != ClipboardFilter.ALL,
                            color = muted,
                            palette = palette,
                            onReset = { activeFilter = ClipboardFilter.ALL },
                        )
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 58.dp),
                            horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.gridGap),
                            verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.gridGap),
                            userScrollEnabled = preview == null,
                        ) {
                            items(
                                items = filtered,
                                key = { it.id },
                                span = { item ->
                                    val cls = classifications[item.id] ?: classifyClipboardItem(item)
                                    GridItemSpan(if (isFullSpanClipboardCard(item, cls)) maxLineSpan else 1)
                                },
                            ) { item ->
                                val cls = classifications[item.id] ?: classifyClipboardItem(item)
                                val isRevealed = !item.isSensitive || item.id in revealedIds
                                val isSelected = item.id in selectedIds
                                ClipboardGridCard(
                                    item = item,
                                    classification = cls,
                                    isRevealed = isRevealed,
                                    selectMode = selectMode,
                                    isSelected = isSelected,
                                    showCharacterCount = showCharacterCount,
                                    showCopiedAt = showCopiedAt,
                                    palette = palette,
                                    vibrateOnTap = vibrateOnTap,
                                    onClick = {
                                        if (selectMode) {
                                            selectedIds =
                                                if (item.id in selectedIds) {
                                                    selectedIds - item.id
                                                } else {
                                                    selectedIds + item.id
                                                }
                                        } else {
                                            onItemClick(item)
                                        }
                                    },
                                    onLongClick = {
                                        if (!selectMode) previewId = item.id
                                    },
                                    onOtpPaste = { code -> onPasteText(code, item) },
                                    onTogglePin = { onItemTogglePin(item) },
                                    onToggleReveal = {
                                        revealedIds =
                                            if (item.id in revealedIds) {
                                                revealedIds - item.id
                                            } else {
                                                revealedIds + item.id
                                            }
                                    },
                                    onOpenSheet = { previewId = item.id },
                                    modifier =
                                        Modifier.animateItem(
                                            fadeInSpec = ClipboardMotion.effectsFloat(),
                                            placementSpec = ClipboardMotion.spatialIntOffset(),
                                            fadeOutSpec = tween(150),
                                        ),
                                )
                            }
                        }
                    }
                }
            }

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

        if (preview == null) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(
                            start = inset,
                            end = inset,
                            bottom = if (searching) ClipboardMetrics.chip + ClipboardMetrics.gap * 2 else ClipboardMetrics.gap,
                        ),
            ) {
                undoBar()
            }
        }

        AnimatedVisibility(
            visible = preview != null,
            enter = fadeIn(animationSpec = ClipboardMotion.effectsFloat()),
            exit = fadeOut(animationSpec = tween(150)),
            modifier = Modifier.matchParentSize(),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(scheme.scrim.copy(alpha = 0.42f))
                        .clickable(interactionSource = null, indication = null, onClick = dismissPreview),
            )
        }

        AnimatedVisibility(
            visible = preview != null,
            enter =
                slideInVertically(animationSpec = ClipboardMotion.spatialIntOffset()) { it / 3 } +
                    scaleIn(initialScale = 0.96f, animationSpec = ClipboardMotion.spatialFloat()) +
                    fadeIn(animationSpec = ClipboardMotion.effectsFloat()),
            exit =
                slideOutVertically(animationSpec = tween(150)) { it / 5 } +
                    scaleOut(targetScale = 0.96f, animationSpec = tween(150)) +
                    fadeOut(animationSpec = tween(150)),
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(ClipboardMetrics.gap)
                    .fillMaxWidth()
                    .fillMaxHeight(0.78f),
        ) {
            val shownPreview = preview ?: lastPreview
            if (shownPreview != null) {
                val isRevealed = !shownPreview.isSensitive || shownPreview.id in revealedIds
                ClipboardContextSheet(
                    item = shownPreview,
                    isRevealed = isRevealed,
                    cornerRadius = cornerRadius,
                    vibrateOnTap = vibrateOnTap,
                    showCharacterCount = showCharacterCount,
                    showCopiedAt = showCopiedAt,
                    palette = palette,
                    onPaste = {
                        dismissPreview()
                        onPasteText(shownPreview.text, shownPreview)
                    },
                    onEdit = {
                        dismissPreview()
                        onEditItem(shownPreview)
                    },
                    onTogglePin = { onItemTogglePin(shownPreview) },
                    onToggleProtect = {
                        if (!shownPreview.isSensitive) {
                            revealedIds = revealedIds - shownPreview.id
                            onItemToggleSensitive(shownPreview)
                        } else if (!isRevealed) {
                            revealedIds = revealedIds + shownPreview.id
                        } else {
                            revealedIds = revealedIds - shownPreview.id
                            onItemToggleSensitive(shownPreview)
                        }
                    },
                    onDelete = {
                        dismissPreview()
                        onItemDelete(shownPreview)
                    },
                    onClose = dismissPreview,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
fun ClipboardEditorOverlay(
    text: String,
    isEditingExisting: Boolean,
    selection: TextRange?,
    keyPadding: Int,
    vibrateOnTap: Boolean,
    onClear: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = scheme.clipboardPalette()
    val panel = scheme.panel()
    val surface = scheme.entrySurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val headerInk = scheme.readableOn(panel, scheme.onSurface)
    val muted = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)
    val cursor = scheme.readableOn(surface.color, palette.selected, minimum = 3.0)
    val inset = maxOf(keyPadding, 8).dp
    val title =
        stringResource(
            if (isEditingExisting) {
                R.string.clipboard_edit_title
            } else {
                R.string.clipboard_new_template_title
            },
        )
    val canSave = text.isNotBlank()

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .height(ClipboardMetrics.editorMinHeight)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(panel)
                .padding(horizontal = inset, vertical = ClipboardMetrics.gap),
        verticalArrangement = Arrangement.spacedBy(ClipboardMetrics.gap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = headerInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (text.isNotEmpty()) {
                    Text(
                        text = text.length.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = muted,
                    )
                }
            }
            if (text.isNotEmpty()) {
                MicroIconButton(
                    icon = Icons.Outlined.Close,
                    label = stringResource(R.string.sketch_clear_search),
                    tint = muted,
                    background = Color.Transparent,
                    vibrateOnTap = vibrateOnTap,
                    onClick = onClear,
                )
            }
        }

        val boxShape = RoundedCornerShape(16.dp)
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(boxShape)
                    .background(surface.color)
                    .border(1.5.dp, palette.selected, boxShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (text.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QueryCursor(cursor)
                    Text(
                        text = stringResource(R.string.clipboard_editor_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                QueryGlyphs(query = text, selection = selection, ink = ink, cursor = cursor)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SheetActionIconButton(
                icon = Icons.Outlined.Check,
                label = stringResource(R.string.clipboard_save),
                container = palette.selected,
                ink = palette.onSelected,
                cornerRadius = 21.dp,
                enabled = canSave,
                vibrateOnTap = vibrateOnTap,
                onClick = onSave,
                modifier = Modifier.weight(1.45f),
            )
            SheetActionIconButton(
                icon = Icons.Outlined.Close,
                label = stringResource(R.string.clipboard_cancel),
                container = palette.control,
                ink = palette.onControl,
                cornerRadius = 14.dp,
                enabled = true,
                vibrateOnTap = vibrateOnTap,
                onClick = onCancel,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ClipboardTopBar(
    itemCount: Int,
    headerInk: Color,
    palette: ClipboardPalette,
    isEnabled: Boolean,
    hasItems: Boolean,
    hasUnpinned: Boolean,
    vibrateOnTap: Boolean,
    onCreateTemplate: () -> Unit,
    onSearch: () -> Unit,
    onEnterSelectMode: () -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(ClipboardMetrics.chip),
        horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text =
                if (isEnabled) {
                    "${stringResource(R.string.clipboard_history)} · $itemCount"
                } else {
                    stringResource(R.string.clipboard_history)
                },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = headerInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConnectedIconButton(
                icon = Icons.Outlined.Add,
                label = stringResource(R.string.clipboard_new_template_title),
                container = palette.control,
                ink = palette.onControl,
                position = ConnectedPosition.START,
                enabled = isEnabled,
                vibrateOnTap = vibrateOnTap,
                onClick = onCreateTemplate,
            )
            ConnectedIconButton(
                icon = Icons.Outlined.Search,
                label = stringResource(R.string.clipboard_search_hint),
                container = palette.control,
                ink = palette.onControl,
                position = ConnectedPosition.MIDDLE,
                enabled = isEnabled && hasItems,
                vibrateOnTap = vibrateOnTap,
                onClick = onSearch,
            )
            ConnectedIconButton(
                icon = Icons.Outlined.Checklist,
                label = stringResource(R.string.clipboard_select_mode),
                container = palette.control,
                ink = palette.onControl,
                position = ConnectedPosition.MIDDLE,
                enabled = isEnabled && hasItems,
                vibrateOnTap = vibrateOnTap,
                onClick = onEnterSelectMode,
            )
            ConnectedIconButton(
                icon = Icons.Outlined.DeleteSweep,
                label = stringResource(R.string.clipboard_clear_unpinned),
                container = palette.danger,
                ink = palette.onDanger,
                position = ConnectedPosition.MIDDLE,
                enabled = isEnabled && hasUnpinned,
                vibrateOnTap = vibrateOnTap,
                onClick = onClearAll,
            )
            ConnectedIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                label = stringResource(R.string.clipboard_back),
                container = palette.control,
                ink = palette.onControl,
                position = ConnectedPosition.END,
                enabled = true,
                vibrateOnTap = vibrateOnTap,
                onClick = onBack,
            )
        }
    }
}

@Composable
private fun ClipboardBatchBar(
    selectedCount: Int,
    palette: ClipboardPalette,
    vibrateOnTap: Boolean,
    onPinSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(ClipboardMetrics.chip)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.accent)
                .padding(start = 14.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.clipboard_selected_count, selectedCount),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = palette.onAccent,
            maxLines = 1,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConnectedIconButton(
                icon = Icons.Outlined.PushPin,
                label = stringResource(R.string.clipboard_pin),
                container = palette.control,
                ink = palette.onControl,
                position = ConnectedPosition.START,
                enabled = selectedCount > 0,
                vibrateOnTap = vibrateOnTap,
                onClick = onPinSelected,
            )
            ConnectedIconButton(
                icon = Icons.Outlined.Delete,
                label = stringResource(R.string.clipboard_delete),
                container = palette.danger,
                ink = palette.onDanger,
                position = ConnectedPosition.MIDDLE,
                enabled = selectedCount > 0,
                vibrateOnTap = vibrateOnTap,
                onClick = onDeleteSelected,
            )
            ConnectedIconButton(
                icon = Icons.Outlined.Close,
                label = stringResource(R.string.clipboard_cancel),
                container = palette.control,
                ink = palette.onControl,
                position = ConnectedPosition.END,
                enabled = true,
                vibrateOnTap = vibrateOnTap,
                onClick = onClose,
            )
        }
    }
}

@Composable
private fun ClipboardFilterBar(
    activeFilter: ClipboardFilter,
    counts: Map<ClipboardFilter, Int>,
    palette: ClipboardPalette,
    vibrateOnTap: Boolean,
    onSelectFilter: (ClipboardFilter) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)

    Row(
        modifier = Modifier.fillMaxWidth().height(30.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val entries =
            listOf(
                Triple(ClipboardFilter.ALL, Icons.Outlined.GridView, R.string.clipboard_filter_all),
                Triple(ClipboardFilter.PINNED, Icons.Outlined.PushPin, R.string.clipboard_filter_pinned),
                Triple(ClipboardFilter.SMART, Icons.Outlined.Link, R.string.clipboard_filter_smart),
                Triple(ClipboardFilter.SENSITIVE, Icons.Outlined.Shield, R.string.clipboard_filter_sensitive),
            )
        entries.forEach { (filter, icon, labelRes) ->
            val active = activeFilter == filter
            val count = counts[filter] ?: 0
            val corner by animateDpAsState(
                targetValue = if (active) 16.dp else 11.dp,
                animationSpec = ClipboardMotion.spatialDp(),
                label = "filterCorner",
            )
            val bg by animateColorAsState(
                targetValue = if (active) palette.accent else surface.color,
                animationSpec = ClipboardMotion.effectsColor(),
                label = "filterBg",
            )
            val ink by animateColorAsState(
                targetValue = if (active) palette.onAccent else muted,
                animationSpec = ClipboardMotion.effectsColor(),
                label = "filterInk",
            )
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.93f else 1f,
                animationSpec = ClipboardMotion.spatialFloat(),
                label = "filterScale",
            )
            val shape = RoundedCornerShape(corner)
            Row(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }.clip(shape)
                        .background(bg)
                        .then(
                            if (surface.border != null && !active) {
                                Modifier.border(1.dp, surface.border, shape)
                            } else {
                                Modifier
                            },
                        ).combinedClickable(
                            interactionSource = interaction,
                            indication = composeRipple(color = ink),
                            onClickLabel = stringResource(labelRes),
                            role = Role.Tab,
                            hapticFeedbackEnabled = vibrateOnTap,
                            onClick = { onSelectFilter(filter) },
                        ),
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = stringResource(labelRes),
                    modifier = Modifier.size(15.dp),
                    tint = ink,
                )
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = ink,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ClipboardGridCard(
    item: ClipboardItem,
    classification: ClipboardClassification,
    isRevealed: Boolean,
    selectMode: Boolean,
    isSelected: Boolean,
    showCharacterCount: Boolean,
    showCopiedAt: Boolean,
    palette: ClipboardPalette,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onOtpPaste: (String) -> Unit,
    onTogglePin: () -> Unit,
    onToggleReveal: () -> Unit,
    onOpenSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) CARD_PRESSED_SCALE else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "cardScale",
    )
    val corner by animateDpAsState(
        targetValue =
            when {
                pressed -> 22.dp
                isSelected -> 20.dp
                else -> ClipboardMetrics.cardCorner
            },
        animationSpec = ClipboardMotion.spatialDp(),
        label = "cardCorner",
    )
    val fill by animateColorAsState(
        targetValue =
            when {
                isSelected -> palette.accent
                item.isPinned -> palette.pinnedSurface
                else -> surface.color
            },
        animationSpec = ClipboardMotion.effectsColor(),
        label = "cardFill",
    )
    val ink =
        if (isSelected) {
            palette.onAccent
        } else {
            scheme.readableOn(fill, scheme.onSurface)
        }
    val muted = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val shape = RoundedCornerShape(corner)
    val isMono =
        classification.kind == ClipboardContentKind.URL ||
            classification.kind == ClipboardContentKind.EMAIL ||
            !isRevealed
    val displayText = if (isRevealed) item.text else MASKED_BULLETS
    val meta =
        clipboardMetadataLine(
            if (showCopiedAt) formatTimestamp(item.timestamp) else null,
            if (showCharacterCount) item.text.length.toString() else null,
        )

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(shape)
                .background(fill)
                .then(
                    when {
                        isSelected -> Modifier.border(1.5.dp, palette.selected, shape)
                        surface.border != null -> Modifier.border(1.dp, surface.border, shape)
                        else -> Modifier
                    },
                ).combinedClickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = ink),
                    onClickLabel = stringResource(R.string.clipboard_paste),
                    onLongClickLabel = stringResource(R.string.clipboard_preview),
                    hapticFeedbackEnabled = vibrateOnTap,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ).padding(horizontal = 11.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top,
        ) {
            if (selectMode) {
                SelectionIndicator(
                    selected = isSelected,
                    palette = palette,
                    muted = muted,
                )
            }
            Text(
                text = displayText,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                fontSize = if (isMono) 12.sp else 12.5.sp,
                lineHeight = 17.sp,
                fontFamily = if (isMono) FontFamily.Monospace else FontFamily.Default,
                color = if (!isRevealed) palette.onSensitive else ink,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (!selectMode) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MicroIconButton(
                        icon = if (item.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        label = stringResource(if (item.isPinned) R.string.clipboard_unpin else R.string.clipboard_pin),
                        tint = if (item.isPinned) palette.onPin else muted,
                        background = if (item.isPinned) palette.pin else Color.Transparent,
                        vibrateOnTap = vibrateOnTap,
                        onClick = onTogglePin,
                    )
                    MicroIconButton(
                        icon = Icons.Outlined.MoreHoriz,
                        label = stringResource(R.string.clipboard_preview),
                        tint = muted,
                        background = Color.Transparent,
                        vibrateOnTap = vibrateOnTap,
                        onClick = onOpenSheet,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(contentAlignment = Alignment.CenterStart) {
                when (classification.kind) {
                    ClipboardContentKind.OTP -> {
                        val code = classification.otpCode
                        if (code != null) {
                            OtpQuickPill(
                                code = code,
                                container = palette.otp,
                                ink = palette.onOtp,
                                vibrateOnTap = vibrateOnTap,
                                onClick = { onOtpPaste(code) },
                            )
                        }
                    }

                    ClipboardContentKind.URL -> {
                        BadgeIconBox(
                            icon = Icons.Outlined.Link,
                            label = classification.host ?: stringResource(R.string.clipboard_filter_smart),
                            container = palette.control,
                            ink = palette.onControl,
                        )
                    }

                    ClipboardContentKind.EMAIL -> {
                        BadgeIconBox(
                            icon = Icons.Outlined.Email,
                            label = stringResource(R.string.clipboard_filter_smart),
                            container = palette.control,
                            ink = palette.onControl,
                        )
                    }

                    ClipboardContentKind.SENSITIVE -> {
                        MicroIconButton(
                            icon = if (isRevealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            label =
                                stringResource(
                                    if (isRevealed) {
                                        R.string.clipboard_hide_sensitive
                                    } else {
                                        R.string.clipboard_reveal_sensitive
                                    },
                                ),
                            tint = palette.onSensitive,
                            background = palette.sensitive,
                            vibrateOnTap = vibrateOnTap,
                            onClick = onToggleReveal,
                        )
                    }

                    ClipboardContentKind.TEXT -> {}
                }
            }
            if (meta != null) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.5.sp,
                    color = muted,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SelectionIndicator(
    selected: Boolean,
    palette: ClipboardPalette,
    muted: Color,
) {
    val corner by animateDpAsState(
        targetValue = if (selected) 9.dp else 5.dp,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "selectDotCorner",
    )
    val shape = RoundedCornerShape(corner)
    Box(
        modifier =
            Modifier
                .padding(top = 1.dp)
                .size(18.dp)
                .clip(shape)
                .background(if (selected) palette.selected else Color.Transparent)
                .border(2.dp, if (selected) palette.selected else muted, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = palette.onSelected,
            )
        }
    }
}

@Composable
private fun OtpQuickPill(
    code: String,
    container: Color,
    ink: Color,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "otpScale",
    )
    Row(
        modifier =
            Modifier
                .height(24.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(9.dp))
                .background(container)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = ink),
                    onClickLabel = stringResource(R.string.clipboard_paste),
                    role = Role.Button,
                    hapticFeedbackEnabled = vibrateOnTap,
                    onClick = onClick,
                ).padding(horizontal = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Key,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = ink,
        )
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = ink,
            maxLines = 1,
        )
    }
}

@Composable
private fun BadgeIconBox(
    icon: ImageVector,
    label: String,
    container: Color,
    ink: Color,
) {
    Box(
        modifier =
            Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(13.dp),
            tint = ink,
        )
    }
}

@Composable
private fun MicroIconButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    background: Color,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.85f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "microBtnScale",
    )
    Box(
        modifier =
            Modifier
                .size(26.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(9.dp))
                .background(background)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = tint),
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
            modifier = Modifier.size(14.dp),
            tint = tint,
        )
    }
}

private enum class ConnectedPosition {
    START,
    MIDDLE,
    END,
}

@Composable
private fun ConnectedIconButton(
    icon: ImageVector,
    label: String,
    container: Color,
    ink: Color,
    position: ConnectedPosition,
    enabled: Boolean,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) CHIP_PRESSED_SCALE else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "connectedScale",
    )
    val innerCorner by animateDpAsState(
        targetValue = if (enabled && pressed) 19.dp else 8.dp,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "connectedCorner",
    )
    val shape =
        when (position) {
            ConnectedPosition.START -> {
                RoundedCornerShape(
                    topStart = 19.dp,
                    bottomStart = 19.dp,
                    topEnd = innerCorner,
                    bottomEnd = innerCorner,
                )
            }

            ConnectedPosition.MIDDLE -> {
                RoundedCornerShape(innerCorner)
            }

            ConnectedPosition.END -> {
                RoundedCornerShape(
                    topStart = innerCorner,
                    bottomStart = innerCorner,
                    topEnd = 19.dp,
                    bottomEnd = 19.dp,
                )
            }
        }
    Box(
        modifier =
            Modifier
                .size(ClipboardMetrics.chip)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(shape)
                .background(if (enabled) container else container.copy(alpha = 0.36f))
                .combinedClickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = ink),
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
            modifier = Modifier.size(ClipboardMetrics.icon),
            tint = if (enabled) ink else ink.copy(alpha = 0.38f),
        )
    }
}

@Composable
private fun ClipboardContextSheet(
    item: ClipboardItem,
    isRevealed: Boolean,
    cornerRadius: Float,
    vibrateOnTap: Boolean,
    showCharacterCount: Boolean,
    showCopiedAt: Boolean,
    palette: ClipboardPalette,
    onPaste: () -> Unit,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleProtect: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val fill = surface.color
    val panel = scheme.panel()
    val ink = scheme.readableOn(fill, scheme.onSurface)
    val muted = scheme.readableOn(fill, scheme.onSurfaceVariant, minimum = 3.0)
    val shape = RoundedCornerShape(cornerRadius.coerceAtLeast(22f).dp)
    val title = stringResource(R.string.clipboard_preview)
    val (deleteFill, deleteInk) = scheme.errorChip(fill)
    val meta =
        clipboardMetadataLine(
            if (showCopiedAt) formatTimestamp(item.timestamp) else null,
            if (showCharacterCount) stringResource(R.string.clipboard_characters, item.text.length) else null,
        )
    val pinCorner by animateDpAsState(
        targetValue = if (item.isPinned) 21.dp else 14.dp,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "sheetPinCorner",
    )
    val shieldCorner by animateDpAsState(
        targetValue = if (item.isSensitive) 21.dp else 14.dp,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "sheetShieldCorner",
    )

    Surface(
        modifier =
            modifier
                .clickable(interactionSource = null, indication = null, onClick = {})
                .semantics { paneTitle = title },
        color = fill,
        contentColor = ink,
        shape = shape,
        border = surface.border?.let { BorderStroke(1.dp, it) },
        shadowElevation = 10.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = meta ?: title,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = if (meta != null) FontFamily.Monospace else FontFamily.Default,
                    color = muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                MicroIconButton(
                    icon = Icons.Outlined.Close,
                    label = stringResource(R.string.clipboard_preview_close),
                    tint = muted,
                    background = Color.Transparent,
                    vibrateOnTap = vibrateOnTap,
                    onClick = onClose,
                )
            }

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(panel)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = if (isRevealed) item.text else MASKED_BULLETS,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = if (!isRevealed) FontFamily.Monospace else FontFamily.Default,
                    color = if (!isRevealed) palette.onSensitive else scheme.readableOn(panel, scheme.onSurface),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SheetActionIconButton(
                    icon = Icons.Outlined.ContentPaste,
                    label = stringResource(R.string.clipboard_paste),
                    container = palette.selected,
                    ink = palette.onSelected,
                    cornerRadius = 21.dp,
                    enabled = true,
                    vibrateOnTap = vibrateOnTap,
                    onClick = onPaste,
                    modifier = Modifier.weight(1.45f),
                )
                SheetActionIconButton(
                    icon = Icons.Outlined.Edit,
                    label = stringResource(R.string.clipboard_edit_title),
                    container = palette.control,
                    ink = palette.onControl,
                    cornerRadius = 14.dp,
                    enabled = true,
                    vibrateOnTap = vibrateOnTap,
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                )
                SheetActionIconButton(
                    icon = if (item.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    label = stringResource(if (item.isPinned) R.string.clipboard_unpin else R.string.clipboard_pin),
                    container = if (item.isPinned) palette.pin else palette.control,
                    ink = if (item.isPinned) palette.onPin else palette.onControl,
                    cornerRadius = pinCorner,
                    enabled = true,
                    vibrateOnTap = vibrateOnTap,
                    onClick = onTogglePin,
                    modifier = Modifier.weight(1f),
                )
                SheetActionIconButton(
                    icon =
                        when {
                            !item.isSensitive -> Icons.Outlined.Shield
                            isRevealed -> Icons.Outlined.Visibility
                            else -> Icons.Outlined.VisibilityOff
                        },
                    label =
                        stringResource(
                            if (item.isSensitive && !isRevealed) {
                                R.string.clipboard_reveal_sensitive
                            } else {
                                R.string.clipboard_hide_sensitive
                            },
                        ),
                    container = if (item.isSensitive) palette.sensitive else palette.control,
                    ink = if (item.isSensitive) palette.onSensitive else palette.onControl,
                    cornerRadius = shieldCorner,
                    enabled = true,
                    vibrateOnTap = vibrateOnTap,
                    onClick = onToggleProtect,
                    modifier = Modifier.weight(1f),
                )
                SheetActionIconButton(
                    icon = Icons.Outlined.Delete,
                    label = stringResource(R.string.clipboard_delete),
                    container = deleteFill,
                    ink = deleteInk,
                    cornerRadius = 14.dp,
                    enabled = true,
                    vibrateOnTap = vibrateOnTap,
                    onClick = onDelete,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SheetActionIconButton(
    icon: ImageVector,
    label: String,
    container: Color,
    ink: Color,
    cornerRadius: Dp,
    enabled: Boolean,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed) 0.91f else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "sheetActionScale",
    )
    val animatedCorner by animateDpAsState(
        targetValue = if (enabled && pressed) 21.dp else cornerRadius,
        animationSpec = ClipboardMotion.spatialDp(),
        label = "sheetActionCorner",
    )
    Box(
        modifier =
            modifier
                .height(42.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(RoundedCornerShape(animatedCorner))
                .background(if (enabled) container else container.copy(alpha = 0.36f))
                .combinedClickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = ink),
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
            modifier = Modifier.size(20.dp),
            tint = if (enabled) ink else ink.copy(alpha = 0.38f),
        )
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
        modifier = Modifier.fillMaxWidth().height(ClipboardMetrics.chip),
        horizontalArrangement = Arrangement.spacedBy(ClipboardMetrics.gap),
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
        ClipboardRoundIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            label = stringResource(R.string.clipboard_back),
            container = palette.control,
            ink = palette.onControl,
            vibrateOnTap = vibrateOnTap,
            onClick = onBack,
        )
    }
}

@Composable
private fun ClipboardRoundIconButton(
    icon: ImageVector,
    label: String,
    container: Color,
    ink: Color,
    vibrateOnTap: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) CHIP_PRESSED_SCALE else 1f,
        animationSpec = ClipboardMotion.spatialFloat(),
        label = "roundBtnScale",
    )
    Box(
        modifier =
            Modifier
                .size(ClipboardMetrics.chip)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(CircleShape)
                .background(container)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = composeRipple(color = ink),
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
            modifier = Modifier.size(ClipboardMetrics.icon),
            tint = ink,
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
                .height(ClipboardMetrics.chip)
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
            MicroIconButton(
                icon = Icons.Outlined.Close,
                label = stringResource(R.string.sketch_clear_search),
                tint = ink,
                background = Color.Transparent,
                vibrateOnTap = vibrateOnTap,
                onClick = onClear,
            )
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
private fun ClipboardMessage(
    text: String,
    color: Color,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = color,
        )
    }
}

@Composable
private fun ClipboardEmptyFilterMessage(
    text: String,
    showReset: Boolean,
    color: Color,
    palette: ClipboardPalette,
    onReset: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = color,
            )
            if (showReset) {
                Button(
                    onClick = onReset,
                    shape = RoundedCornerShape(18.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent,
                        ),
                ) {
                    Text(text = stringResource(R.string.clipboard_filter_all))
                }
            }
        }
    }
}

@Composable
private fun ClipboardDisabledView(
    onGoToClipboardSettings: () -> Unit,
    muted: Color,
    palette: ClipboardPalette,
) {
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.clipboard_disabled),
                style = MaterialTheme.typography.bodyMedium,
                color = muted,
            )
            Button(
                onClick = onGoToClipboardSettings,
                shape = RoundedCornerShape(18.dp),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent,
                    ),
            ) {
                Text(text = stringResource(R.string.clipboard_go_to_settings))
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String =
    android.text.format.DateUtils
        .getRelativeTimeSpanString(
            timestamp,
            System.currentTimeMillis(),
            android.text.format.DateUtils.SECOND_IN_MILLIS,
            android.text.format.DateUtils.FORMAT_ABBREV_RELATIVE,
        ).toString()
