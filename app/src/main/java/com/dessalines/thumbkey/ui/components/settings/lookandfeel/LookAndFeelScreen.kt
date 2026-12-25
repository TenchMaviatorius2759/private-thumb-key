package com.dessalines.thumbkey.ui.components.settings.lookandfeel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.BorderBottom
import androidx.compose.material.icons.outlined.BorderOuter
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Crop75
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.HideImage
import androidx.compose.material.icons.outlined.LinearScale
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Padding
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.ViewDay
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WebAssetOff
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
import com.dessalines.thumbkey.db.DEFAULT_ANIMATION_HELPER_SPEED
import com.dessalines.thumbkey.db.DEFAULT_ANIMATION_SPEED
import com.dessalines.thumbkey.db.DEFAULT_AUTO_SIZE_KEYS
import com.dessalines.thumbkey.db.DEFAULT_BACKDROP_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_DISABLE_FULLSCREEN_EDITOR
import com.dessalines.thumbkey.db.DEFAULT_FLOATING_HANDLE_POSITION
import com.dessalines.thumbkey.db.DEFAULT_HIDE_LETTERS
import com.dessalines.thumbkey.db.DEFAULT_HIDE_SYMBOLS
import com.dessalines.thumbkey.db.DEFAULT_IGNORE_BOTTOM_PADDING
import com.dessalines.thumbkey.db.DEFAULT_KEYBOARD_OPACITY
import com.dessalines.thumbkey.db.DEFAULT_KEY_ANIMATION_TYPE
import com.dessalines.thumbkey.db.DEFAULT_KEY_BORDER_WIDTH
import com.dessalines.thumbkey.db.DEFAULT_KEY_HEIGHT
import com.dessalines.thumbkey.db.DEFAULT_KEY_PADDING
import com.dessalines.thumbkey.db.DEFAULT_KEY_RADIUS
import com.dessalines.thumbkey.db.DEFAULT_KEY_WIDTH
import com.dessalines.thumbkey.db.DEFAULT_NON_SQUARE_KEYS
import com.dessalines.thumbkey.db.DEFAULT_POSITION
import com.dessalines.thumbkey.db.DEFAULT_POSITION_PADDING
import com.dessalines.thumbkey.db.DEFAULT_PUSHUP_SIZE
import com.dessalines.thumbkey.db.DEFAULT_SHOW_TOAST_ON_LAYOUT_SWITCH
import com.dessalines.thumbkey.db.DEFAULT_SOUND_ON_TAP
import com.dessalines.thumbkey.db.DEFAULT_SWIPE_TRAIL_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_THEME
import com.dessalines.thumbkey.db.DEFAULT_THEME_COLOR
import com.dessalines.thumbkey.db.DEFAULT_VIBRATE_ON_SLIDE
import com.dessalines.thumbkey.db.DEFAULT_VIBRATE_ON_TAP
import com.dessalines.thumbkey.db.LookAndFeelUpdate
import com.dessalines.thumbkey.db.MAX_KEYBOARD_OPACITY
import com.dessalines.thumbkey.db.MIN_KEYBOARD_OPACITY
import com.dessalines.thumbkey.ui.components.settings.KeyGeometryLivePreview
import com.dessalines.thumbkey.ui.components.settings.M3eChoiceDialogRow
import com.dessalines.thumbkey.ui.components.settings.M3eConnectedOptionRow
import com.dessalines.thumbkey.ui.components.settings.M3eSliderRow
import com.dessalines.thumbkey.ui.components.settings.M3eSwitchRow
import com.dessalines.thumbkey.ui.components.settings.M3eTestSandboxCard
import com.dessalines.thumbkey.ui.components.settings.M3eTone
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eAccordionSection
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.utils.FloatingHandlePosition
import com.dessalines.thumbkey.utils.KeyAnimationType
import com.dessalines.thumbkey.utils.KeyboardPosition
import com.dessalines.thumbkey.utils.ThemeColor
import com.dessalines.thumbkey.utils.ThemeMode
import com.dessalines.thumbkey.utils.toBool
import com.dessalines.thumbkey.utils.toInt
import kotlin.math.roundToInt

@Composable
fun LookAndFeelScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
) {
    val settings by appSettingsViewModel.appSettings.observeAsState()
    var themeState = ThemeMode.entries.getOrElse(settings?.theme ?: DEFAULT_THEME) { ThemeMode.System }
    var themeColorState = ThemeColor.entries.getOrElse(settings?.themeColor ?: DEFAULT_THEME_COLOR) { ThemeColor.Dynamic }
    var autoSizeKeysState = (settings?.autoSizeKeys ?: DEFAULT_AUTO_SIZE_KEYS).toBool()
    var nonSquareKeysState = (settings?.nonSquareKeys ?: DEFAULT_NON_SQUARE_KEYS).toBool()
    var keyHeightState = (settings?.keyHeight ?: DEFAULT_KEY_HEIGHT).toFloat()
    var keyHeightSliderState by remember { mutableFloatStateOf(keyHeightState) }
    var keyWidthState = (settings?.keyWidth ?: DEFAULT_KEY_WIDTH).toFloat()
    var keyWidthSliderState by remember { mutableFloatStateOf(keyWidthState) }
    var pushupSizeState = (settings?.pushupSize ?: DEFAULT_PUSHUP_SIZE).toFloat()
    var pushupSizeSliderState by remember { mutableFloatStateOf(pushupSizeState) }
    var animationSpeedState = (settings?.animationSpeed ?: DEFAULT_ANIMATION_SPEED).toFloat()
    var animationSpeedSliderState by remember { mutableFloatStateOf(animationSpeedState) }
    var animationHelperSpeedState = (settings?.animationHelperSpeed ?: DEFAULT_ANIMATION_HELPER_SPEED).toFloat()
    var animationHelperSpeedSliderState by remember { mutableFloatStateOf(animationHelperSpeedState) }
    var keyPaddingState = (settings?.keyPadding ?: DEFAULT_KEY_PADDING).toFloat()
    var keyPaddingSliderState by remember { mutableFloatStateOf(keyPaddingState) }
    var keyBorderWidthState = (settings?.keyBorderWidth ?: DEFAULT_KEY_BORDER_WIDTH).toFloat()
    var keyBorderWidthSliderState by remember { mutableFloatStateOf(keyBorderWidthState) }
    var keyRadiusState = (settings?.keyRadius ?: DEFAULT_KEY_RADIUS).toFloat()
    var keyRadiusSliderState by remember { mutableFloatStateOf(keyRadiusState) }
    var positionState =
        KeyboardPosition.entries.getOrElse(settings?.position ?: DEFAULT_POSITION) { KeyboardPosition.Center }
    val isFloating = positionState == KeyboardPosition.Floating
    var positionPaddingState = (settings?.positionPadding ?: DEFAULT_POSITION_PADDING).toFloat()
    var positionPaddingSliderState by remember { mutableFloatStateOf(positionPaddingState) }
    var vibrateOnTapState = (settings?.vibrateOnTap ?: DEFAULT_VIBRATE_ON_TAP).toBool()
    var vibrateOnSlideState = (settings?.vibrateOnSlide ?: DEFAULT_VIBRATE_ON_SLIDE).toBool()
    var soundOnTapState = (settings?.soundOnTap ?: DEFAULT_SOUND_ON_TAP).toBool()
    var hideLettersState = (settings?.hideLetters ?: DEFAULT_HIDE_LETTERS).toBool()
    var hideSymbolsState = (settings?.hideSymbols ?: DEFAULT_HIDE_SYMBOLS).toBool()
    var ignoreBottomPaddingState = (settings?.ignoreBottomPadding ?: DEFAULT_IGNORE_BOTTOM_PADDING).toBool()
    var showToastOnLayoutSwitchState = (settings?.showToastOnLayoutSwitch ?: DEFAULT_SHOW_TOAST_ON_LAYOUT_SWITCH).toBool()
    var backdropEnabledState = (settings?.backdropEnabled ?: DEFAULT_BACKDROP_ENABLED).toBool()
    var disableFullscreenEditorState = (settings?.disableFullscreenEditor ?: DEFAULT_DISABLE_FULLSCREEN_EDITOR).toBool()
    var keyboardOpacityState = (settings?.keyboardOpacity ?: DEFAULT_KEYBOARD_OPACITY).toFloat()
    var keyboardOpacitySliderState by remember { mutableFloatStateOf(keyboardOpacityState) }
    var floatingHandlePositionState =
        FloatingHandlePosition.entries.getOrElse(
            settings?.floatingHandlePosition ?: DEFAULT_FLOATING_HANDLE_POSITION,
        ) { FloatingHandlePosition.Bottom }
    var keyAnimationTypeState =
        KeyAnimationType.entries.getOrElse(
            settings?.keyAnimationType ?: DEFAULT_KEY_ANIMATION_TYPE,
        ) { KeyAnimationType.SlideFromTop }
    var swipeTrailEnabledState = (settings?.swipeTrailEnabled ?: DEFAULT_SWIPE_TRAIL_ENABLED).toBool()

    LaunchedEffect(settings) {
        val current = settings ?: return@LaunchedEffect
        keyHeightSliderState = current.keyHeight.toFloat()
        keyWidthSliderState = current.keyWidth.toFloat()
        pushupSizeSliderState = current.pushupSize.toFloat()
        animationSpeedSliderState = current.animationSpeed.toFloat()
        animationHelperSpeedSliderState = current.animationHelperSpeed.toFloat()
        keyPaddingSliderState = current.keyPadding.toFloat()
        keyBorderWidthSliderState = current.keyBorderWidth.toFloat()
        keyRadiusSliderState = current.keyRadius.toFloat()
        positionPaddingSliderState = current.positionPadding.toFloat()
        keyboardOpacitySliderState = current.keyboardOpacity.toFloat()
    }

    fun updateLookAndFeel() {
        appSettingsViewModel.updateLookAndFeel(
            LookAndFeelUpdate(
                id = 1,
                pushupSize = pushupSizeState.toInt(),
                animationSpeed = animationSpeedState.toInt(),
                animationHelperSpeed = animationHelperSpeedState.toInt(),
                position = positionState.ordinal,
                positionPadding = positionPaddingState.toInt(),
                vibrateOnTap = vibrateOnTapState.toInt(),
                vibrateOnSlide = vibrateOnSlideState.toInt(),
                soundOnTap = soundOnTapState.toInt(),
                hideLetters = hideLettersState.toInt(),
                hideSymbols = hideSymbolsState.toInt(),
                ignoreBottomPadding = ignoreBottomPaddingState.toInt(),
                theme = themeState.ordinal,
                themeColor = themeColorState.ordinal,
                backdropEnabled = backdropEnabledState.toInt(),
                keyPadding = keyPaddingState.toInt(),
                keyBorderWidth = keyBorderWidthState.toInt(),
                keyRadius = keyRadiusState.toInt(),
                autoSizeKeys = autoSizeKeysState.toInt(),
                nonSquareKeys = nonSquareKeysState.toInt(),
                keyWidth = keyWidthState.toInt(),
                keyHeight = keyHeightState.toInt(),
                showToastOnLayoutSwitch = showToastOnLayoutSwitchState.toInt(),
                disableFullscreenEditor = disableFullscreenEditorState.toInt(),
                keyboardOpacity = keyboardOpacityState.roundToInt(),
                floatingHandlePosition = floatingHandlePositionState.ordinal,
                keyAnimationType = keyAnimationTypeState.ordinal,
                swipeTrailEnabled = swipeTrailEnabledState.toInt(),
            ),
        )
    }

    SettingsM3eScaffold(
        title = stringResource(R.string.look_and_feel),
        subtitle = "R${keyRadiusSliderState.toInt()}% · ${keyboardOpacitySliderState.roundToInt()}%",
        navController = navController,
    ) {
        KeyGeometryLivePreview(
            keyRadius = keyRadiusSliderState.toInt(),
            keyPadding = keyPaddingSliderState.toInt(),
            keyBorderWidth = keyBorderWidthSliderState.toInt(),
            keyboardOpacity = keyboardOpacitySliderState.roundToInt(),
            hideLetters = hideLettersState,
            hideSymbols = hideSymbolsState,
        )

        SettingsM3eAccordionSection(
            index = "01",
            title = stringResource(R.string.settings_section_appearance),
            summary = stringResource(themeState.resId),
            initiallyExpanded = true,
        ) {
            M3eConnectedOptionRow(
                title = stringResource(R.string.theme),
                icon = Icons.Outlined.Palette,
                iconTone = M3eTone.PRIMARY,
                options = ThemeMode.entries,
                selected = themeState,
                optionLabel = { stringResource(it.resId) },
                position = SegmentPosition.TOP,
                onSelect = {
                    themeState = it
                    updateLookAndFeel()
                },
            )
            M3eChoiceDialogRow(
                title = stringResource(R.string.theme_color),
                icon = Icons.Outlined.Colorize,
                iconTone = M3eTone.PRIMARY,
                options = ThemeColor.entries,
                selected = themeColorState,
                optionLabel = { stringResource(it.resId) },
                position = SegmentPosition.MIDDLE,
                onSelect = {
                    themeColorState = it
                    updateLookAndFeel()
                },
            )
            M3eSliderRow(
                title =
                    stringResource(
                        R.string.keyboard_opacity,
                        keyboardOpacitySliderState.roundToInt().toString(),
                    ),
                icon = Icons.Outlined.Opacity,
                value = keyboardOpacitySliderState,
                valueRange = MIN_KEYBOARD_OPACITY.toFloat()..MAX_KEYBOARD_OPACITY.toFloat(),
                valueBadge = "${keyboardOpacitySliderState.roundToInt()}%",
                position = SegmentPosition.MIDDLE,
                onValueChange = { keyboardOpacitySliderState = it },
                onValueChangeFinished = {
                    keyboardOpacityState = keyboardOpacitySliderState
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.backdrop),
                icon = Icons.Outlined.ViewDay,
                checked = backdropEnabledState,
                enabled = !isFloating,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    backdropEnabledState = it
                    updateLookAndFeel()
                },
            )
        }

        SettingsM3eAccordionSection(
            index = "02",
            title = stringResource(R.string.settings_section_layout_visibility),
            summary = stringResource(positionState.resId),
        ) {
            M3eConnectedOptionRow(
                title = stringResource(R.string.position),
                icon = Icons.Outlined.LinearScale,
                iconTone = M3eTone.TERTIARY,
                options = KeyboardPosition.entries,
                selected = positionState,
                optionLabel = { stringResource(it.resId) },
                position = SegmentPosition.TOP,
                onSelect = {
                    positionState = it
                    updateLookAndFeel()
                },
            )
            if (isFloating) {
                M3eConnectedOptionRow(
                    title = stringResource(R.string.floating_handle_position),
                    icon = Icons.Outlined.DragHandle,
                    options = FloatingHandlePosition.entries,
                    selected = floatingHandlePositionState,
                    optionLabel = { stringResource(it.resId) },
                    position = SegmentPosition.MIDDLE,
                    onSelect = {
                        floatingHandlePositionState = it
                        updateLookAndFeel()
                    },
                )
            }
            M3eSliderRow(
                title =
                    stringResource(
                        R.string.position_padding,
                        positionPaddingSliderState.toInt().toString(),
                    ),
                icon = Icons.Outlined.LinearScale,
                value = positionPaddingSliderState,
                valueRange = -200f..200f,
                valueBadge = "${positionPaddingSliderState.toInt()} dp",
                enabled = !isFloating,
                position = SegmentPosition.MIDDLE,
                onValueChange = { positionPaddingSliderState = it },
                onValueChangeFinished = {
                    positionPaddingState = positionPaddingSliderState
                    updateLookAndFeel()
                },
            )
            M3eSliderRow(
                title = stringResource(R.string.bottom_offset, pushupSizeSliderState.toInt().toString()),
                icon = Icons.Outlined.VerticalAlignTop,
                value = pushupSizeSliderState,
                valueRange = 0f..250f,
                valueBadge = "${pushupSizeSliderState.toInt()} dp",
                enabled = !isFloating,
                position = SegmentPosition.MIDDLE,
                onValueChange = { pushupSizeSliderState = it },
                onValueChangeFinished = {
                    pushupSizeState = pushupSizeSliderState
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.ignore_bottom_padding),
                icon = Icons.Outlined.BorderBottom,
                checked = ignoreBottomPaddingState,
                enabled = !isFloating,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    ignoreBottomPaddingState = it
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.hide_letters),
                icon = Icons.Outlined.HideImage,
                checked = hideLettersState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    hideLettersState = it
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.hide_symbols),
                icon = Icons.Outlined.HideImage,
                checked = hideSymbolsState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    hideSymbolsState = it
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.show_toast_on_layout_switch),
                icon = Icons.Outlined.Mail,
                checked = showToastOnLayoutSwitchState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    showToastOnLayoutSwitchState = it
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.disable_fullscreen_editor),
                icon = Icons.Outlined.WebAssetOff,
                checked = disableFullscreenEditorState,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    disableFullscreenEditorState = it
                    updateLookAndFeel()
                },
            )
        }

        SettingsM3eAccordionSection(
            index = "03",
            title = stringResource(R.string.settings_section_geometry),
            summary = "R${keyRadiusSliderState.toInt()} · ${keyWidthSliderState.toInt()}×${keyHeightSliderState.toInt()}",
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.auto_size_keys),
                icon = Icons.Outlined.Fullscreen,
                checked = autoSizeKeysState,
                enabled = !isFloating,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    autoSizeKeysState = it
                    updateLookAndFeel()
                },
            )
            if (!autoSizeKeysState || isFloating) {
                M3eSliderRow(
                    title =
                        stringResource(
                            if (nonSquareKeysState) R.string.key_width else R.string.key_size,
                            keyWidthSliderState.toInt().toString(),
                        ),
                    icon = Icons.Outlined.FormatSize,
                    value = keyWidthSliderState,
                    valueRange = 10f..200f,
                    valueBadge = "${keyWidthSliderState.toInt()} dp",
                    position = SegmentPosition.MIDDLE,
                    onValueChange = { keyWidthSliderState = it },
                    onValueChangeFinished = {
                        keyWidthState = keyWidthSliderState
                        updateLookAndFeel()
                    },
                )
            }
            M3eSwitchRow(
                title = stringResource(R.string.key_non_square),
                icon = Icons.Outlined.Crop75,
                checked = nonSquareKeysState,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    nonSquareKeysState = it
                    updateLookAndFeel()
                },
            )
            if (nonSquareKeysState) {
                M3eSliderRow(
                    title = stringResource(R.string.key_height, keyHeightSliderState.toInt().toString()),
                    icon = Icons.Outlined.Crop75,
                    value = keyHeightSliderState,
                    valueRange = 10f..200f,
                    valueBadge = "${keyHeightSliderState.toInt()} dp",
                    position = SegmentPosition.MIDDLE,
                    onValueChange = { keyHeightSliderState = it },
                    onValueChangeFinished = {
                        keyHeightState = keyHeightSliderState
                        updateLookAndFeel()
                    },
                )
            }
            M3eSliderRow(
                title = stringResource(R.string.key_padding, keyPaddingSliderState.toInt().toString()),
                icon = Icons.Outlined.Padding,
                value = keyPaddingSliderState,
                valueRange = 0f..10f,
                valueBadge = "${keyPaddingSliderState.toInt()} dp",
                position = SegmentPosition.MIDDLE,
                onValueChange = { keyPaddingSliderState = it },
                onValueChangeFinished = {
                    keyPaddingState = keyPaddingSliderState
                    updateLookAndFeel()
                },
            )
            M3eSliderRow(
                title = stringResource(R.string.key_border_width, keyBorderWidthSliderState.toInt().toString()),
                icon = Icons.Outlined.BorderOuter,
                value = keyBorderWidthSliderState,
                valueRange = 0f..50f,
                valueBadge = "${keyBorderWidthSliderState.toInt() / 10f} dp",
                position = SegmentPosition.MIDDLE,
                onValueChange = { keyBorderWidthSliderState = it },
                onValueChangeFinished = {
                    keyBorderWidthState = keyBorderWidthSliderState
                    updateLookAndFeel()
                },
            )
            M3eSliderRow(
                title = stringResource(R.string.key_radius, keyRadiusSliderState.toInt().toString()),
                icon = Icons.Outlined.RoundedCorner,
                value = keyRadiusSliderState,
                valueRange = 0f..100f,
                valueBadge = "${keyRadiusSliderState.toInt()}%",
                position = SegmentPosition.BOTTOM,
                onValueChange = { keyRadiusSliderState = it },
                onValueChangeFinished = {
                    keyRadiusState = keyRadiusSliderState
                    updateLookAndFeel()
                },
            )
        }

        SettingsM3eAccordionSection(
            index = "04",
            title = stringResource(R.string.settings_section_animations),
            summary = "${animationSpeedSliderState.toInt()} ms",
        ) {
            M3eChoiceDialogRow(
                title = stringResource(R.string.key_animation),
                icon = Icons.Outlined.Animation,
                iconTone = M3eTone.PRIMARY,
                options = KeyAnimationType.entries,
                selected = keyAnimationTypeState,
                optionLabel = { stringResource(it.resId) },
                position = SegmentPosition.TOP,
                onSelect = {
                    keyAnimationTypeState = it
                    updateLookAndFeel()
                },
            )
            M3eSliderRow(
                title = stringResource(R.string.animation_speed, animationSpeedSliderState.toInt().toString()),
                icon = Icons.Outlined.Animation,
                value = animationSpeedSliderState,
                valueRange = 0f..500f,
                valueBadge = "${animationSpeedSliderState.toInt()} ms",
                position = SegmentPosition.MIDDLE,
                onValueChange = { animationSpeedSliderState = it },
                onValueChangeFinished = {
                    animationSpeedState = animationSpeedSliderState
                    updateLookAndFeel()
                },
            )
            M3eSliderRow(
                title =
                    stringResource(
                        R.string.animation_helper_speed,
                        animationHelperSpeedSliderState.toInt().toString(),
                    ),
                icon = Icons.Outlined.Visibility,
                value = animationHelperSpeedSliderState,
                valueRange = 0f..500f,
                valueBadge = "${animationHelperSpeedSliderState.toInt()} ms",
                position = SegmentPosition.MIDDLE,
                onValueChange = { animationHelperSpeedSliderState = it },
                onValueChangeFinished = {
                    animationHelperSpeedState = animationHelperSpeedSliderState
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.swipe_trail),
                subtitle = stringResource(R.string.swipe_trail_summary),
                icon = Icons.Outlined.Gesture,
                iconTone = M3eTone.TERTIARY,
                checked = swipeTrailEnabledState,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    swipeTrailEnabledState = it
                    updateLookAndFeel()
                },
            )
        }

        SettingsM3eAccordionSection(
            index = "05",
            title = stringResource(R.string.settings_section_feedback),
            summary =
                if (vibrateOnTapState || soundOnTapState) {
                    stringResource(R.string.settings_status_active)
                } else {
                    stringResource(R.string.settings_off_short)
                },
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.vibrate_on_tap),
                subtitle = stringResource(R.string.vibrate_warning),
                icon = Icons.Outlined.Vibration,
                checked = vibrateOnTapState,
                position = SegmentPosition.TOP,
                onCheckedChange = {
                    vibrateOnTapState = it
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.vibrate_on_slide),
                subtitle =
                    stringResource(
                        if (settings?.slideEnabled?.toBool() == true) {
                            R.string.vibrate_slide_note
                        } else {
                            R.string.vibrate_slide_warning
                        },
                    ),
                icon = Icons.Outlined.LinearScale,
                checked = vibrateOnSlideState,
                enabled = settings?.slideEnabled?.toBool() == true,
                position = SegmentPosition.MIDDLE,
                onCheckedChange = {
                    vibrateOnSlideState = it
                    updateLookAndFeel()
                },
            )
            M3eSwitchRow(
                title = stringResource(R.string.play_sound_on_tap),
                icon = Icons.Outlined.MusicNote,
                checked = soundOnTapState,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    soundOnTapState = it
                    updateLookAndFeel()
                },
            )
        }

        M3eTestSandboxCard()
    }
}
