package com.dessalines.thumbkey.ui.components.settings.behavior

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.RotateLeft
import androidx.compose.material.icons.automirrored.outlined.RotateRight
import androidx.compose.material.icons.outlined.Abc
import androidx.compose.material.icons.outlined.BorderInner
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.SpaceBar
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material.icons.outlined.SwipeRight
import androidx.compose.material.icons.outlined.UTurnRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.AppSettingsViewModel
import com.dessalines.thumbkey.db.BehaviorUpdate
import com.dessalines.thumbkey.db.DEFAULT_AUTO_CAPITALIZE
import com.dessalines.thumbkey.db.DEFAULT_CIRCULAR_DRAG_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_CLOCKWISE_DRAG_ACTION
import com.dessalines.thumbkey.db.DEFAULT_COUNTERCLOCKWISE_DRAG_ACTION
import com.dessalines.thumbkey.db.DEFAULT_DRAG_RETURN_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_GHOST_KEYS_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_MIN_SWIPE_LENGTH
import com.dessalines.thumbkey.db.DEFAULT_SLIDE_BACKSPACE_DEADZONE_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_SLIDE_CURSOR_MOVEMENT_MODE
import com.dessalines.thumbkey.db.DEFAULT_SLIDE_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_SLIDE_HOLD_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_SLIDE_SENSITIVITY
import com.dessalines.thumbkey.db.DEFAULT_SLIDE_SPACEBAR_DEADZONE_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_SPACEBAR_MULTITAPS
import com.dessalines.thumbkey.db.DEFAULT_SWITCH_IME_MODE
import com.dessalines.thumbkey.db.DEFAULT_SWITCH_TO_LETTERS_AFTER_SPACE
import com.dessalines.thumbkey.ui.components.settings.M3eChoiceDialogRow
import com.dessalines.thumbkey.ui.components.settings.M3eConnectedOptionRow
import com.dessalines.thumbkey.ui.components.settings.M3eSliderRow
import com.dessalines.thumbkey.ui.components.settings.M3eSwitchRow
import com.dessalines.thumbkey.ui.components.settings.M3eTestSandboxCard
import com.dessalines.thumbkey.ui.components.settings.M3eTone
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eAccordionSection
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.utils.CircularDragAction
import com.dessalines.thumbkey.utils.CursorAccelerationMode
import com.dessalines.thumbkey.utils.ImeSwitchMode
import com.dessalines.thumbkey.utils.toBool
import com.dessalines.thumbkey.utils.toInt

@Composable
fun BehaviorScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
) {
    val settings by appSettingsViewModel.appSettings.observeAsState()

    var minSwipeLengthState = (settings?.minSwipeLength ?: DEFAULT_MIN_SWIPE_LENGTH).toFloat()
    var minSwipeLengthSliderState by remember { mutableFloatStateOf(minSwipeLengthState) }

    var slideSensitivityState = (settings?.slideSensitivity ?: DEFAULT_SLIDE_SENSITIVITY).toFloat()
    var slideSensitivitySliderState by remember { mutableFloatStateOf(slideSensitivityState) }

    var slideCursorMovementModeState =
        CursorAccelerationMode.entries.getOrElse(
            settings?.slideCursorMovementMode ?: DEFAULT_SLIDE_CURSOR_MOVEMENT_MODE,
        ) { CursorAccelerationMode.LINEAR }

    var slideEnabledState = (settings?.slideEnabled ?: DEFAULT_SLIDE_ENABLED).toBool()
    var slideSpacebarDeadzoneEnabledState =
        (settings?.slideSpacebarDeadzoneEnabled ?: DEFAULT_SLIDE_SPACEBAR_DEADZONE_ENABLED).toBool()
    var slideBackspaceDeadzoneEnabledState =
        (settings?.slideBackspaceDeadzoneEnabled ?: DEFAULT_SLIDE_BACKSPACE_DEADZONE_ENABLED).toBool()
    var autoCapitalizeState = (settings?.autoCapitalize ?: DEFAULT_AUTO_CAPITALIZE).toBool()
    var spacebarMultiTapsState = (settings?.spacebarMultiTaps ?: DEFAULT_SPACEBAR_MULTITAPS).toBool()
    var switchToLettersAfterSpaceState =
        (settings?.switchToLettersAfterSpace ?: DEFAULT_SWITCH_TO_LETTERS_AFTER_SPACE).toBool()
    var dragReturnEnabledState = (settings?.dragReturnEnabled ?: DEFAULT_DRAG_RETURN_ENABLED).toBool()
    var circularDragEnabledState = (settings?.circularDragEnabled ?: DEFAULT_CIRCULAR_DRAG_ENABLED).toBool()
    var clockwiseDragActionState =
        CircularDragAction.entries.getOrElse(
            settings?.clockwiseDragAction ?: DEFAULT_CLOCKWISE_DRAG_ACTION,
        ) { CircularDragAction.OppositeCase }
    var counterclockwiseDragActionState =
        CircularDragAction.entries.getOrElse(
            settings?.counterclockwiseDragAction ?: DEFAULT_COUNTERCLOCKWISE_DRAG_ACTION,
        ) { CircularDragAction.Numeric }
    var ghostKeysEnabledState = (settings?.ghostKeysEnabled ?: DEFAULT_GHOST_KEYS_ENABLED).toBool()
    var slideHoldEnabledState = (settings?.slideHoldEnabled ?: DEFAULT_SLIDE_HOLD_ENABLED).toBool()
    var switchImeModeState =
        ImeSwitchMode.entries.getOrElse(
            settings?.switchImeMode ?: DEFAULT_SWITCH_IME_MODE,
        ) { ImeSwitchMode.Picker }

    LaunchedEffect(settings) {
        val current = settings ?: return@LaunchedEffect
        minSwipeLengthSliderState = current.minSwipeLength.toFloat()
        slideSensitivitySliderState = current.slideSensitivity.toFloat()
    }

    fun updateBehavior() {
        appSettingsViewModel.updateBehavior(
            BehaviorUpdate(
                id = 1,
                minSwipeLength = minSwipeLengthState.toInt(),
                slideSensitivity = slideSensitivityState.toInt(),
                slideEnabled = slideEnabledState.toInt(),
                slideCursorMovementMode = slideCursorMovementModeState.ordinal,
                slideSpacebarDeadzoneEnabled = slideSpacebarDeadzoneEnabledState.toInt(),
                slideBackspaceDeadzoneEnabled = slideBackspaceDeadzoneEnabledState.toInt(),
                autoCapitalize = autoCapitalizeState.toInt(),
                spacebarMultiTaps = spacebarMultiTapsState.toInt(),
                switchToLettersAfterSpace = switchToLettersAfterSpaceState.toInt(),
                dragReturnEnabled = dragReturnEnabledState.toInt(),
                circularDragEnabled = circularDragEnabledState.toInt(),
                clockwiseDragAction = clockwiseDragActionState.ordinal,
                counterclockwiseDragAction = counterclockwiseDragActionState.ordinal,
                ghostKeysEnabled = ghostKeysEnabledState.toInt(),
                slideHoldEnabled = slideHoldEnabledState.toInt(),
                switchImeMode = switchImeModeState.ordinal,
            ),
        )
    }

    SettingsM3eScaffold(
        title = stringResource(R.string.behavior),
        subtitle = "SWIPE ${minSwipeLengthSliderState.toInt()} · SLIDE ${slideSensitivitySliderState.toInt()}",
        navController = navController,
    ) {
        SettingsM3eAccordionSection(
            index = "01",
            title = stringResource(R.string.settings_section_typing),
            summary = "${minSwipeLengthSliderState.toInt()} px",
            initiallyExpanded = true,
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.auto_capitalize),
                icon = Icons.Outlined.Abc,
                iconTone = M3eTone.PRIMARY,
                checked = autoCapitalizeState,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    autoCapitalizeState = it
                    updateBehavior()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.spacebar_multitaps),
                icon = Icons.Outlined.SpaceBar,
                checked = spacebarMultiTapsState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    spacebarMultiTapsState = it
                    updateBehavior()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.switch_to_letters_after_space),
                subtitle = stringResource(R.string.switch_to_letters_after_space_description),
                icon = Icons.Outlined.Abc,
                checked = switchToLettersAfterSpaceState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    switchToLettersAfterSpaceState = it
                    updateBehavior()
                },
            )
            M3eSliderRow(
                title = stringResource(R.string.min_swipe_length, minSwipeLengthSliderState.toInt().toString()),
                icon = Icons.Outlined.Swipe,
                value = minSwipeLengthSliderState,
                valueRange = 0f..200f,
                valueBadge = "${minSwipeLengthSliderState.toInt()} px",
                position = SegmentPosition.BOTTOM,
                onValueChange = { minSwipeLengthSliderState = it },
                onValueChangeFinished = {
                    minSwipeLengthState = minSwipeLengthSliderState
                    updateBehavior()
                },
            )
        }

        SettingsM3eAccordionSection(
            index = "02",
            title = stringResource(R.string.settings_section_sliding),
            summary =
                if (slideEnabledState) {
                    slideCursorMovementModeState.name
                } else {
                    stringResource(R.string.settings_off_short)
                },
            initiallyExpanded = true,
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.slide_enable),
                subtitle = stringResource(R.string.slide_enable_description),
                icon = Icons.Outlined.SpaceBar,
                iconTone = M3eTone.TERTIARY,
                checked = slideEnabledState,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    slideEnabledState = it
                    if (slideHoldEnabledState) slideHoldEnabledState = false
                    updateBehavior()
                },
            )
            M3eChoiceDialogRow(
                title = stringResource(R.string.slide_cursor_movement_mode),
                subtitle = stringResource(slideModeDescriptionRes(slideCursorMovementModeState)),
                icon = Icons.Outlined.SwapHoriz,
                iconTone = M3eTone.PRIMARY,
                options = CursorAccelerationMode.entries,
                selected = slideCursorMovementModeState,
                optionLabel = { stringResource(it.resId) },
                optionDescription = { stringResource(slideModeDescriptionRes(it)) },
                enabled = slideEnabledState,
                position = SegmentPosition.MIDDLE,
                onSelect = {
                    slideCursorMovementModeState = it
                    updateBehavior()
                },
            )
            M3eSliderRow(
                title = stringResource(R.string.slide_sensitivity, slideSensitivitySliderState.toInt().toString()),
                subtitle = stringResource(R.string.slide_sensitivity_description),
                icon = Icons.Outlined.SwapHoriz,
                value = slideSensitivitySliderState,
                valueRange = 1f..50f,
                valueBadge = slideSensitivitySliderState.toInt().toString(),
                enabled = slideEnabledState,
                position = SegmentPosition.MIDDLE,
                onValueChange = { slideSensitivitySliderState = it },
                onValueChangeFinished = {
                    slideSensitivityState = slideSensitivitySliderState
                    updateBehavior()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.slide_spacebar_deadzone_enable),
                subtitle = stringResource(R.string.slide_spacebar_deadzone_description),
                icon = Icons.Outlined.SpaceBar,
                checked = slideSpacebarDeadzoneEnabledState,
                enabled = slideEnabledState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    slideSpacebarDeadzoneEnabledState = it
                    updateBehavior()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.slide_backspace_deadzone_enable),
                subtitle = stringResource(R.string.slide_backspace_deadzone_description),
                icon = Icons.AutoMirrored.Outlined.Backspace,
                checked = slideBackspaceDeadzoneEnabledState,
                enabled = slideEnabledState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    slideBackspaceDeadzoneEnabledState = it
                    updateBehavior()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.slide_hold_enable),
                subtitle = stringResource(R.string.slide_hold_description),
                icon = Icons.Outlined.SwipeRight,
                checked = slideHoldEnabledState,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    slideHoldEnabledState = it
                    if (slideEnabledState) slideEnabledState = false
                    updateBehavior()
                },
            )
        }

        SettingsM3eAccordionSection(
            index = "03",
            title = stringResource(R.string.settings_section_gestures),
            summary = if (circularDragEnabledState) "360°" else stringResource(R.string.settings_off_short),
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.drag_return_enable),
                icon = Icons.Outlined.UTurnRight,
                checked = dragReturnEnabledState,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    dragReturnEnabledState = it
                    updateBehavior()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.circular_drag_enable),
                icon = Icons.Outlined.Circle,
                checked = circularDragEnabledState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    circularDragEnabledState = it
                    updateBehavior()
                },
            )
            M3eConnectedOptionRow(
                title = stringResource(R.string.clockwise_drag_action),
                icon = Icons.AutoMirrored.Outlined.RotateRight,
                options = CircularDragAction.entries,
                selected = clockwiseDragActionState,
                optionLabel = { stringResource(it.resId) },
                enabled = circularDragEnabledState,
                position = SegmentPosition.MIDDLE,
                onSelect = {
                    clockwiseDragActionState = it
                    updateBehavior()
                },
            )
            M3eConnectedOptionRow(
                title = stringResource(R.string.counterclockwise_drag_action),
                icon = Icons.AutoMirrored.Outlined.RotateLeft,
                options = CircularDragAction.entries,
                selected = counterclockwiseDragActionState,
                optionLabel = { stringResource(it.resId) },
                enabled = circularDragEnabledState,
                position = SegmentPosition.MIDDLE,
                onSelect = {
                    counterclockwiseDragActionState = it
                    updateBehavior()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.ghost_keys_enable),
                subtitle = stringResource(R.string.ghost_keys_description),
                icon = Icons.Outlined.BorderInner,
                checked = ghostKeysEnabledState,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    ghostKeysEnabledState = it
                    updateBehavior()
                },
            )
        }

        SettingsM3eAccordionSection(
            index = "04",
            title = stringResource(R.string.settings_section_ime),
            summary = stringResource(switchImeModeState.resId),
        ) {
            M3eConnectedOptionRow(
                title = stringResource(R.string.ime_switch_mode),
                icon = Icons.Outlined.Keyboard,
                iconTone = M3eTone.PRIMARY,
                options = ImeSwitchMode.entries,
                selected = switchImeModeState,
                optionLabel = { stringResource(it.resId) },
                position = SegmentPosition.SINGLE,
                onSelect = {
                    switchImeModeState = it
                    updateBehavior()
                },
            )
        }

        M3eTestSandboxCard()
    }
}

private fun slideModeDescriptionRes(mode: CursorAccelerationMode): Int =
    when (mode) {
        CursorAccelerationMode.LINEAR -> R.string.slide_mode_linear_description
        CursorAccelerationMode.QUADRATIC -> R.string.slide_mode_quadratic_description
        CursorAccelerationMode.THRESHOLD -> R.string.slide_mode_threshold_description
        CursorAccelerationMode.CONSTANT -> R.string.slide_mode_constant_description
        CursorAccelerationMode.PRECISE -> R.string.slide_mode_precise_description
    }
