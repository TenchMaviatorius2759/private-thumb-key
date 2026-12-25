package com.dessalines.thumbkey.ui.components.settings.clipboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DataArray
import androidx.compose.material.icons.outlined.DiscFull
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.AppSettingsViewModel
import com.dessalines.thumbkey.db.ClipboardRepository
import com.dessalines.thumbkey.db.ClipboardSettingsUpdate
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_AUTO_CLEANUP_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_CLEANUP_AFTER_MINUTES
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_HISTORY_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_MAX_SIZE
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_MOVE_TO_TOP_ON_PASTE
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_SHOW_CHARACTER_COUNT
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_SHOW_COPIED_AT
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_SIZE_LIMIT_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_USE_PRIVATE_CLIPBOARD
import com.dessalines.thumbkey.db.MAX_CLIPBOARD_MAX_SIZE
import com.dessalines.thumbkey.db.MIN_CLIPBOARD_MAX_SIZE
import com.dessalines.thumbkey.ui.components.settings.M3eSliderRow
import com.dessalines.thumbkey.ui.components.settings.M3eSwitchRow
import com.dessalines.thumbkey.ui.components.settings.M3eTone
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eSection
import com.dessalines.thumbkey.utils.PlusSettings
import com.dessalines.thumbkey.utils.toBool
import com.dessalines.thumbkey.utils.toInt

enum class CleanupDuration(
    val minutes: Int,
    val displayNameResId: Int,
) {
    MINUTES_5(5, R.string.duration_5_minutes),
    MINUTES_10(10, R.string.duration_10_minutes),
    MINUTES_30(30, R.string.duration_30_minutes),
    HOURS_1(60, R.string.duration_1_hour),
    HOURS_2(2 * 60, R.string.duration_2_hours),
    HOURS_4(4 * 60, R.string.duration_4_hours),
    HOURS_12(12 * 60, R.string.duration_12_hours),
    DAYS_1(24 * 60, R.string.duration_1_day),
    DAYS_2(2 * 24 * 60, R.string.duration_2_days),
    DAYS_4(4 * 24 * 60, R.string.duration_4_days),
    DAYS_7(7 * 24 * 60, R.string.duration_7_days),
    ;

    companion object {
        fun fromIndex(index: Int): CleanupDuration = entries.getOrElse(index) { HOURS_2 }

        fun fromMinutes(minutes: Int): CleanupDuration = entries.find { it.minutes == minutes } ?: HOURS_2
    }
}

@Composable
fun ClipboardSettingsScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
    clipboardRepository: ClipboardRepository?,
) {
    val ctx = LocalContext.current
    val settings by appSettingsViewModel.appSettings.observeAsState()
    var clipboardHistoryEnabledState =
        (settings?.clipboardHistoryEnabled ?: DEFAULT_CLIPBOARD_HISTORY_ENABLED).toBool()
    var clipboardAutoCleanupEnabledState =
        (settings?.clipboardAutoCleanupEnabled ?: DEFAULT_CLIPBOARD_AUTO_CLEANUP_ENABLED).toBool()
    val currentCleanupMinutes = settings?.clipboardCleanupAfterMinutes ?: DEFAULT_CLIPBOARD_CLEANUP_AFTER_MINUTES
    var clipboardCleanupDuration = CleanupDuration.fromMinutes(currentCleanupMinutes)
    var clipboardCleanupSliderState by remember {
        mutableFloatStateOf(clipboardCleanupDuration.ordinal.toFloat())
    }
    var clipboardSizeLimitEnabledState =
        (settings?.clipboardSizeLimitEnabled ?: DEFAULT_CLIPBOARD_SIZE_LIMIT_ENABLED).toBool()
    var clipboardMaxSizeState =
        (settings?.clipboardMaxSize ?: DEFAULT_CLIPBOARD_MAX_SIZE).toFloat()
    var clipboardMaxSizeSliderState by remember { mutableFloatStateOf(clipboardMaxSizeState) }
    var clipboardShowCharacterCountState =
        (settings?.clipboardShowCharacterCount ?: DEFAULT_CLIPBOARD_SHOW_CHARACTER_COUNT).toBool()
    var clipboardShowCopiedAtState =
        (settings?.clipboardShowCopiedAt ?: DEFAULT_CLIPBOARD_SHOW_COPIED_AT).toBool()
    var clipboardMoveToTopOnPasteState =
        (settings?.clipboardMoveToTopOnPaste ?: DEFAULT_CLIPBOARD_MOVE_TO_TOP_ON_PASTE).toBool()
    var usePrivateClipboardState =
        (settings?.usePrivateClipboard ?: DEFAULT_USE_PRIVATE_CLIPBOARD).toBool()
    var saveSensitiveClipsState by remember { mutableStateOf(PlusSettings.saveSensitiveClips(ctx)) }

    LaunchedEffect(settings) {
        val current = settings ?: return@LaunchedEffect
        clipboardCleanupSliderState = CleanupDuration.fromMinutes(current.clipboardCleanupAfterMinutes).ordinal.toFloat()
        clipboardMaxSizeSliderState = current.clipboardMaxSize.toFloat()
        saveSensitiveClipsState = PlusSettings.saveSensitiveClips(ctx)
    }

    fun updateClipboardSettings() {
        appSettingsViewModel.updateClipboardSettings(
            ClipboardSettingsUpdate(
                id = 1,
                clipboardHistoryEnabled = clipboardHistoryEnabledState.toInt(),
                clipboardAutoCleanupEnabled = clipboardAutoCleanupEnabledState.toInt(),
                clipboardCleanupAfterMinutes = clipboardCleanupDuration.minutes,
                clipboardSizeLimitEnabled = clipboardSizeLimitEnabledState.toInt(),
                clipboardMaxSize = clipboardMaxSizeState.toInt(),
                usePrivateClipboard = usePrivateClipboardState.toInt(),
                clipboardShowCharacterCount = clipboardShowCharacterCountState.toInt(),
                clipboardShowCopiedAt = clipboardShowCopiedAtState.toInt(),
                clipboardMoveToTopOnPaste = clipboardMoveToTopOnPasteState.toInt(),
            ),
        ) {
            clipboardRepository?.cleanUpHistory()
        }
    }

    val previewDuration = CleanupDuration.fromIndex(clipboardCleanupSliderState.toInt())

    SettingsM3eScaffold(
        title = stringResource(R.string.clipboard_history),
        subtitle = "M3E 2×N · MAX ${clipboardMaxSizeSliderState.toInt()}",
        navController = navController,
    ) {
        SettingsM3eSection(
            index = "01",
            title = stringResource(R.string.settings_section_clip_storage),
            meta =
                if (clipboardHistoryEnabledState) {
                    "MAX ${clipboardMaxSizeSliderState.toInt()}"
                } else {
                    stringResource(R.string.settings_off_short)
                },
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.clipboard_history_enabled),
                subtitle = stringResource(R.string.clipboard_history_enabled_description),
                icon = Icons.Outlined.ContentPaste,
                iconTone = M3eTone.TERTIARY,
                checked = clipboardHistoryEnabledState,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    clipboardHistoryEnabledState = it
                    updateClipboardSettings()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.clipboard_auto_cleanup),
                subtitle = stringResource(R.string.clipboard_auto_cleanup_description),
                icon = Icons.Outlined.CleaningServices,
                checked = clipboardAutoCleanupEnabledState,
                enabled = clipboardHistoryEnabledState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    clipboardAutoCleanupEnabledState = it
                    updateClipboardSettings()
                },
            )
            M3eSliderRow(
                title =
                    stringResource(
                        R.string.clipboard_cleanup_after,
                        stringResource(previewDuration.displayNameResId),
                    ),
                icon = Icons.Outlined.HourglassTop,
                value = clipboardCleanupSliderState,
                valueRange = 0f..(CleanupDuration.entries.size - 1).toFloat(),
                steps = CleanupDuration.entries.size - 2,
                valueBadge = stringResource(previewDuration.displayNameResId),
                enabled = clipboardHistoryEnabledState && clipboardAutoCleanupEnabledState,
                position = SegmentPosition.MIDDLE,
                onValueChange = { clipboardCleanupSliderState = it },
                onValueChangeFinished = {
                    clipboardCleanupDuration = CleanupDuration.fromIndex(clipboardCleanupSliderState.toInt())
                    updateClipboardSettings()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.clipboard_size_limit),
                subtitle = stringResource(R.string.clipboard_size_limit_description),
                icon = Icons.Outlined.DiscFull,
                checked = clipboardSizeLimitEnabledState,
                enabled = clipboardHistoryEnabledState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    clipboardSizeLimitEnabledState = it
                    updateClipboardSettings()
                },
            )
            M3eSliderRow(
                title = stringResource(R.string.clipboard_max_size, clipboardMaxSizeSliderState.toInt()),
                icon = Icons.Outlined.DataArray,
                value = clipboardMaxSizeSliderState,
                valueRange = MIN_CLIPBOARD_MAX_SIZE.toFloat()..MAX_CLIPBOARD_MAX_SIZE.toFloat(),
                valueBadge = clipboardMaxSizeSliderState.toInt().toString(),
                enabled = clipboardHistoryEnabledState && clipboardSizeLimitEnabledState,
                position = SegmentPosition.BOTTOM,
                onValueChange = { clipboardMaxSizeSliderState = it },
                onValueChangeFinished = {
                    clipboardMaxSizeState = clipboardMaxSizeSliderState
                    updateClipboardSettings()
                },
            )
        }

        SettingsM3eSection(
            index = "02",
            title = stringResource(R.string.settings_section_clip_interface),
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.clipboard_show_character_count),
                subtitle = stringResource(R.string.clipboard_show_character_count_description),
                icon = Icons.Outlined.Numbers,
                iconTone = M3eTone.PRIMARY,
                checked = clipboardShowCharacterCountState,
                enabled = clipboardHistoryEnabledState,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    clipboardShowCharacterCountState = it
                    updateClipboardSettings()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.clipboard_show_copied_at),
                subtitle = stringResource(R.string.clipboard_show_copied_at_description),
                icon = Icons.Outlined.AccessTime,
                iconTone = M3eTone.PRIMARY,
                checked = clipboardShowCopiedAtState,
                enabled = clipboardHistoryEnabledState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    clipboardShowCopiedAtState = it
                    updateClipboardSettings()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.clipboard_move_to_top_on_paste),
                subtitle = stringResource(R.string.clipboard_move_to_top_on_paste_description),
                icon = Icons.Outlined.VerticalAlignTop,
                checked = clipboardMoveToTopOnPasteState,
                enabled = clipboardHistoryEnabledState,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    clipboardMoveToTopOnPasteState = it
                    updateClipboardSettings()
                },
            )
        }

        SettingsM3eSection(
            index = "03",
            title = stringResource(R.string.settings_section_clip_privacy),
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.use_private_clipboard),
                subtitle = stringResource(R.string.use_private_clipboard_description),
                icon = Icons.Outlined.VisibilityOff,
                checked = usePrivateClipboardState,
                enabled = clipboardHistoryEnabledState,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    usePrivateClipboardState = it
                    updateClipboardSettings()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.save_sensitive_clips),
                subtitle = stringResource(R.string.save_sensitive_clips_description),
                icon = Icons.Outlined.Password,
                iconTone = M3eTone.TERTIARY,
                checked = saveSensitiveClipsState,
                enabled = clipboardHistoryEnabledState,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    saveSensitiveClipsState = it
                    PlusSettings.setSaveSensitiveClips(ctx, it)
                },
            )
        }
    }
}
