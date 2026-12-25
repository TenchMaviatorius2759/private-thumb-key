package com.dessalines.thumbkey.db

const val BACKUP_FORMAT_VERSION = 2
const val BACKUP_JSON_ENTRY = "thumbkey-plus-settings.json"
const val BACKUP_BASE_FIELD_COUNT = 55
const val BACKUP_PLUS_FIELD_COUNT = 4
const val MAX_BACKUP_JSON_BYTES = 2 * 1024 * 1024
const val MAX_BACKUP_ZIP_UNCOMPRESSED_BYTES = 16 * 1024 * 1024
const val MAX_PINNED_IMPORT_COUNT = 200
const val MAX_PINNED_ITEM_CHARS = 32_768
const val MAX_KEY_MODIFICATIONS_CHARS = 256 * 1024

enum class BackupSourceKind {
    PLUS_JSON,
    PLUS_ZIP,
    LEGACY_ZIP,
}

data class BackupPayload(
    val formatVersion: Int = BACKUP_FORMAT_VERSION,
    val appVersion: String = "",
    val exportedAtMillis: Long = 0L,
    val appSettings: AppSettings,
    val saveSensitiveClips: Boolean = false,
    val pinnedClips: List<String> = emptyList(),
)

data class BackupValidationBounds(
    val maxThemeMode: Int = 2,
    val maxThemeColor: Int = 12,
    val maxPosition: Int = 4,
    val maxSlideCursorMode: Int = 4,
    val maxCircularDragAction: Int = 1,
    val maxImeSwitchMode: Int = 2,
    val maxFloatingHandlePosition: Int = 1,
    val maxKeyAnimationType: Int = 5,
    val maxLayoutIndex: Int = 512,
)

private val ALLOWED_ZIP_ENTRIES =
    setOf(
        "thumbkey",
        "thumbkey-wal",
        "thumbkey-shm",
        BACKUP_JSON_ENTRY,
    )

private val SQLITE_MAGIC = "SQLite format 3\u0000".encodeToByteArray()

fun isSafeZipEntryName(entryName: String): Boolean {
    if (entryName.isEmpty() || entryName.length > 128) return false
    if (entryName.contains("..") || entryName.contains('/') || entryName.contains('\\') || entryName.contains('\u0000')) {
        return false
    }
    return entryName in ALLOWED_ZIP_ENTRIES
}

fun hasSqliteMagicHeader(bytes: ByteArray): Boolean {
    if (bytes.size < SQLITE_MAGIC.size) return false
    for (i in SQLITE_MAGIC.indices) {
        if (bytes[i] != SQLITE_MAGIC[i]) return false
    }
    return true
}

fun buildDefaultAppSettings(current: AppSettings? = null): AppSettings =
    AppSettings(
        id = 1,
        animationHelperSpeed = DEFAULT_ANIMATION_HELPER_SPEED,
        autoCapitalize = DEFAULT_AUTO_CAPITALIZE,
        animationSpeed = DEFAULT_ANIMATION_SPEED,
        slideEnabled = DEFAULT_SLIDE_ENABLED,
        slideCursorMovementMode = DEFAULT_SLIDE_CURSOR_MOVEMENT_MODE,
        slideSpacebarDeadzoneEnabled = DEFAULT_SLIDE_SPACEBAR_DEADZONE_ENABLED,
        slideBackspaceDeadzoneEnabled = DEFAULT_SLIDE_BACKSPACE_DEADZONE_ENABLED,
        slideSensitivity = DEFAULT_SLIDE_SENSITIVITY,
        soundOnTap = DEFAULT_SOUND_ON_TAP,
        position = DEFAULT_POSITION,
        positionPadding = DEFAULT_POSITION_PADDING,
        pushupSize = DEFAULT_PUSHUP_SIZE,
        minSwipeLength = DEFAULT_MIN_SWIPE_LENGTH,
        keyboardLayout = DEFAULT_KEYBOARD_LAYOUT,
        keyboardLayouts = setOf(DEFAULT_KEYBOARD_LAYOUT).joinToString(),
        hideLetters = DEFAULT_HIDE_LETTERS,
        hideSymbols = DEFAULT_HIDE_SYMBOLS,
        keyBorders = DEFAULT_KEY_BORDERS,
        spacebarMultiTaps = DEFAULT_SPACEBAR_MULTITAPS,
        switchToLettersAfterSpace = DEFAULT_SWITCH_TO_LETTERS_AFTER_SPACE,
        theme = DEFAULT_THEME,
        themeColor = DEFAULT_THEME_COLOR,
        vibrateOnTap = DEFAULT_VIBRATE_ON_TAP,
        vibrateOnSlide = DEFAULT_VIBRATE_ON_SLIDE,
        lastVersionCodeViewed = current?.lastVersionCodeViewed ?: 0,
        viewedChangelog = current?.viewedChangelog ?: 1,
        backdropEnabled = DEFAULT_BACKDROP_ENABLED,
        keyPadding = DEFAULT_KEY_PADDING,
        keyBorderWidth = DEFAULT_KEY_BORDER_WIDTH,
        keyRadius = DEFAULT_KEY_RADIUS,
        dragReturnEnabled = DEFAULT_DRAG_RETURN_ENABLED,
        circularDragEnabled = DEFAULT_CIRCULAR_DRAG_ENABLED,
        clockwiseDragAction = DEFAULT_CLOCKWISE_DRAG_ACTION,
        counterclockwiseDragAction = DEFAULT_COUNTERCLOCKWISE_DRAG_ACTION,
        ghostKeysEnabled = DEFAULT_GHOST_KEYS_ENABLED,
        keyModifications = DEFAULT_KEY_MODIFICATIONS,
        autoSizeKeys = DEFAULT_AUTO_SIZE_KEYS,
        nonSquareKeys = DEFAULT_NON_SQUARE_KEYS,
        keyWidth = DEFAULT_KEY_WIDTH,
        keyHeight = DEFAULT_KEY_HEIGHT,
        ignoreBottomPadding = DEFAULT_IGNORE_BOTTOM_PADDING,
        showToastOnLayoutSwitch = DEFAULT_SHOW_TOAST_ON_LAYOUT_SWITCH,
        disableFullscreenEditor = DEFAULT_DISABLE_FULLSCREEN_EDITOR,
        clipboardHistoryEnabled = DEFAULT_CLIPBOARD_HISTORY_ENABLED,
        clipboardAutoCleanupEnabled = DEFAULT_CLIPBOARD_AUTO_CLEANUP_ENABLED,
        clipboardCleanupAfterMinutes = DEFAULT_CLIPBOARD_CLEANUP_AFTER_MINUTES,
        clipboardSizeLimitEnabled = DEFAULT_CLIPBOARD_SIZE_LIMIT_ENABLED,
        clipboardMaxSize = DEFAULT_CLIPBOARD_MAX_SIZE,
        clipboardShowCharacterCount = DEFAULT_CLIPBOARD_SHOW_CHARACTER_COUNT,
        clipboardShowCopiedAt = DEFAULT_CLIPBOARD_SHOW_COPIED_AT,
        clipboardMoveToTopOnPaste = DEFAULT_CLIPBOARD_MOVE_TO_TOP_ON_PASTE,
        usePrivateClipboard = DEFAULT_USE_PRIVATE_CLIPBOARD,
        showOnScreenKeyboard = DEFAULT_SHOW_ON_SCREEN_KEYBOARD,
        slideHoldEnabled = DEFAULT_SLIDE_HOLD_ENABLED,
        switchImeMode = DEFAULT_SWITCH_IME_MODE,
        keyboardOpacity = DEFAULT_KEYBOARD_OPACITY,
        floatingHandlePosition = DEFAULT_FLOATING_HANDLE_POSITION,
        floatingXFraction = DEFAULT_FLOATING_X_FRACTION,
        floatingYFraction = DEFAULT_FLOATING_Y_FRACTION,
        keyAnimationType = DEFAULT_KEY_ANIMATION_TYPE,
        swipeTrailEnabled = DEFAULT_SWIPE_TRAIL_ENABLED,
    )

fun sanitizeAppSettings(
    raw: AppSettings,
    current: AppSettings? = null,
    bounds: BackupValidationBounds = BackupValidationBounds(),
): AppSettings {
    val sanitizedLayouts =
        raw.keyboardLayouts
            .split(',')
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 0..bounds.maxLayoutIndex }
            .distinct()
            .ifEmpty { listOf(DEFAULT_KEYBOARD_LAYOUT) }
    val primaryLayout =
        if (raw.keyboardLayout in sanitizedLayouts) {
            raw.keyboardLayout
        } else {
            sanitizedLayouts.first()
        }
    return raw.copy(
        id = 1,
        keySizeDefunct = DEFAULT_KEY_WIDTH,
        keyWidthDefunct = null,
        animationSpeed = raw.animationSpeed.coerceIn(0, 500),
        animationHelperSpeed = raw.animationHelperSpeed.coerceIn(0, 500),
        position = raw.position.coerceIn(0, bounds.maxPosition),
        positionPadding = raw.positionPadding.coerceIn(-200, 200),
        autoCapitalize = raw.autoCapitalize.coerceFlag(),
        keyboardLayout = primaryLayout,
        keyboardLayouts = sanitizedLayouts.joinToString(", "),
        vibrateOnTap = raw.vibrateOnTap.coerceFlag(),
        vibrateOnSlide = raw.vibrateOnSlide.coerceFlag(),
        slideEnabled = raw.slideEnabled.coerceFlag(),
        slideCursorMovementMode = raw.slideCursorMovementMode.coerceIn(0, bounds.maxSlideCursorMode),
        slideSpacebarDeadzoneEnabled = raw.slideSpacebarDeadzoneEnabled.coerceFlag(),
        slideBackspaceDeadzoneEnabled = raw.slideBackspaceDeadzoneEnabled.coerceFlag(),
        slideSensitivity = raw.slideSensitivity.coerceIn(1, 50),
        slideHoldEnabled = if (raw.slideEnabled.coerceFlag() == 1) 0 else raw.slideHoldEnabled.coerceFlag(),
        soundOnTap = raw.soundOnTap.coerceFlag(),
        theme = raw.theme.coerceIn(0, bounds.maxThemeMode),
        themeColor = raw.themeColor.coerceIn(0, bounds.maxThemeColor),
        viewedChangelog = current?.viewedChangelog ?: 1,
        lastVersionCodeViewed = current?.lastVersionCodeViewed ?: raw.lastVersionCodeViewed.coerceAtLeast(0),
        minSwipeLength = raw.minSwipeLength.coerceIn(0, 200),
        pushupSize = raw.pushupSize.coerceIn(0, 250),
        hideLetters = raw.hideLetters.coerceFlag(),
        hideSymbols = raw.hideSymbols.coerceFlag(),
        keyBorders = raw.keyBorders.coerceFlag(),
        spacebarMultiTaps = raw.spacebarMultiTaps.coerceFlag(),
        switchToLettersAfterSpace = raw.switchToLettersAfterSpace.coerceFlag(),
        backdropEnabled = raw.backdropEnabled.coerceFlag(),
        keyPadding = raw.keyPadding.coerceIn(0, 10),
        keyBorderWidth = raw.keyBorderWidth.coerceIn(0, 50),
        keyRadius = raw.keyRadius.coerceIn(0, 100),
        dragReturnEnabled = raw.dragReturnEnabled.coerceFlag(),
        circularDragEnabled = raw.circularDragEnabled.coerceFlag(),
        clockwiseDragAction = raw.clockwiseDragAction.coerceIn(0, bounds.maxCircularDragAction),
        counterclockwiseDragAction = raw.counterclockwiseDragAction.coerceIn(0, bounds.maxCircularDragAction),
        ghostKeysEnabled = raw.ghostKeysEnabled.coerceFlag(),
        keyModifications = raw.keyModifications.take(MAX_KEY_MODIFICATIONS_CHARS),
        autoSizeKeys = raw.autoSizeKeys.coerceFlag(),
        nonSquareKeys = raw.nonSquareKeys.coerceFlag(),
        keyWidth = raw.keyWidth.coerceIn(10, 200),
        keyHeight = raw.keyHeight.coerceIn(10, 200),
        ignoreBottomPadding = raw.ignoreBottomPadding.coerceFlag(),
        showToastOnLayoutSwitch = raw.showToastOnLayoutSwitch.coerceFlag(),
        disableFullscreenEditor = raw.disableFullscreenEditor.coerceFlag(),
        clipboardHistoryEnabled = raw.clipboardHistoryEnabled.coerceFlag(),
        clipboardAutoCleanupEnabled = raw.clipboardAutoCleanupEnabled.coerceFlag(),
        clipboardCleanupAfterMinutes = raw.clipboardCleanupAfterMinutes.coerceIn(5, 7 * 24 * 60),
        clipboardSizeLimitEnabled = raw.clipboardSizeLimitEnabled.coerceFlag(),
        clipboardMaxSize = raw.clipboardMaxSize.coerceIn(MIN_CLIPBOARD_MAX_SIZE, MAX_CLIPBOARD_MAX_SIZE),
        clipboardShowCharacterCount = raw.clipboardShowCharacterCount.coerceFlag(),
        clipboardShowCopiedAt = raw.clipboardShowCopiedAt.coerceFlag(),
        clipboardMoveToTopOnPaste = raw.clipboardMoveToTopOnPaste.coerceFlag(),
        usePrivateClipboard = raw.usePrivateClipboard.coerceFlag(),
        showOnScreenKeyboard = raw.showOnScreenKeyboard.coerceFlag(),
        switchImeMode = raw.switchImeMode.coerceIn(0, bounds.maxImeSwitchMode),
        keyboardOpacity = raw.keyboardOpacity.coerceIn(MIN_KEYBOARD_OPACITY, MAX_KEYBOARD_OPACITY),
        floatingHandlePosition = raw.floatingHandlePosition.coerceIn(0, bounds.maxFloatingHandlePosition),
        floatingXFraction =
            if (raw.floatingXFraction.isFinite()) {
                raw.floatingXFraction.coerceIn(0f, 1f)
            } else {
                DEFAULT_FLOATING_X_FRACTION
            },
        floatingYFraction =
            if (raw.floatingYFraction.isFinite()) {
                raw.floatingYFraction.coerceIn(0f, 1f)
            } else {
                DEFAULT_FLOATING_Y_FRACTION
            },
        keyAnimationType = raw.keyAnimationType.coerceIn(0, bounds.maxKeyAnimationType),
        swipeTrailEnabled = raw.swipeTrailEnabled.coerceFlag(),
    )
}

fun encodeBackupJson(payload: BackupPayload): String {
    val s = payload.appSettings
    val appEntries =
        listOf(
            "animation_speed" to s.animationSpeed,
            "animation_helper_speed" to s.animationHelperSpeed,
            "position" to s.position,
            "position_padding" to s.positionPadding,
            "auto_capitalize" to s.autoCapitalize,
            "keyboard_layout" to s.keyboardLayout,
            "keyboard_layouts" to s.keyboardLayouts,
            "vibrate_on_tap" to s.vibrateOnTap,
            "vibrate_on_slide" to s.vibrateOnSlide,
            "slide_enabled" to s.slideEnabled,
            "slide_cursor_movement_mode" to s.slideCursorMovementMode,
            "slide_spacebar_deadzone_enabled" to s.slideSpacebarDeadzoneEnabled,
            "slide_backspace_deadzone_enabled" to s.slideBackspaceDeadzoneEnabled,
            "slide_sensitivity" to s.slideSensitivity,
            "slide_hold_enabled" to s.slideHoldEnabled,
            "sound_on_tap" to s.soundOnTap,
            "theme" to s.theme,
            "theme_color" to s.themeColor,
            "min_swipe_length" to s.minSwipeLength,
            "pushup_size" to s.pushupSize,
            "hide_letters" to s.hideLetters,
            "hide_symbols" to s.hideSymbols,
            "spacebar_multitaps" to s.spacebarMultiTaps,
            "switch_to_letters_after_space" to s.switchToLettersAfterSpace,
            "backdrop_enabled" to s.backdropEnabled,
            "key_padding" to s.keyPadding,
            "key_border_width" to s.keyBorderWidth,
            "key_radius" to s.keyRadius,
            "drag_return_enabled" to s.dragReturnEnabled,
            "circular_drag_enabled" to s.circularDragEnabled,
            "clockwise_drag_action" to s.clockwiseDragAction,
            "counterclockwise_drag_action" to s.counterclockwiseDragAction,
            "ghost_keys_enabled" to s.ghostKeysEnabled,
            "key_modifications" to s.keyModifications,
            "auto_size_keys" to s.autoSizeKeys,
            "non_square_keys" to s.nonSquareKeys,
            "key_width_v18" to s.keyWidth,
            "key_height_v18" to s.keyHeight,
            "ignore_bottom_padding" to s.ignoreBottomPadding,
            "show_toast_on_layout_switch" to s.showToastOnLayoutSwitch,
            "disable_fullscreen_editor" to s.disableFullscreenEditor,
            "clipboard_history_enabled" to s.clipboardHistoryEnabled,
            "clipboard_auto_cleanup_enabled" to s.clipboardAutoCleanupEnabled,
            "clipboard_cleanup_after_minutes" to s.clipboardCleanupAfterMinutes,
            "clipboard_size_limit_enabled" to s.clipboardSizeLimitEnabled,
            "clipboard_max_size" to s.clipboardMaxSize,
            "use_private_clipboard" to s.usePrivateClipboard,
            "show_on_screen_keyboard" to s.showOnScreenKeyboard,
            "switch_ime_mode" to s.switchImeMode,
            "keyboard_opacity" to s.keyboardOpacity,
            "floating_handle_position" to s.floatingHandlePosition,
            "floating_x_fraction" to s.floatingXFraction,
            "floating_y_fraction" to s.floatingYFraction,
            "key_animation_type" to s.keyAnimationType,
            "swipe_trail_enabled" to s.swipeTrailEnabled,
        )
    val plusEntries =
        listOf(
            "clipboard_show_character_count" to s.clipboardShowCharacterCount,
            "clipboard_show_copied_at" to s.clipboardShowCopiedAt,
            "clipboard_move_to_top_on_paste" to s.clipboardMoveToTopOnPaste,
            "save_sensitive_clips" to payload.saveSensitiveClips,
        )
    val sb = StringBuilder(2048)
    sb.append("{\n")
    sb.append("  \"format_version\": ").append(payload.formatVersion).append(",\n")
    sb.append("  \"app_version\": ").append(jsonString(payload.appVersion)).append(",\n")
    sb.append("  \"exported_at\": ").append(payload.exportedAtMillis).append(",\n")
    sb.append("  \"settings\": {\n")
    appendObjectEntries(sb, appEntries)
    sb.append("  },\n")
    sb.append("  \"plus_settings\": {\n")
    appendObjectEntries(sb, plusEntries)
    sb.append("  },\n")
    sb.append("  \"pinned_clips\": [")
    if (payload.pinnedClips.isNotEmpty()) {
        sb.append("\n")
        payload.pinnedClips.forEachIndexed { index, clip ->
            sb.append("    ").append(jsonString(clip))
            if (index < payload.pinnedClips.lastIndex) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ")
    }
    sb.append("]\n")
    sb.append("}\n")
    return sb.toString()
}

fun decodeBackupJson(
    jsonText: String,
    current: AppSettings? = null,
    bounds: BackupValidationBounds = BackupValidationBounds(),
): BackupPayload {
    require(jsonText.length <= MAX_BACKUP_JSON_BYTES) { "Backup JSON exceeds size limit" }
    val root = JsonReader(jsonText).parseObject()
    val formatVersion = root.intOr("format_version", 1)
    require(formatVersion in 1..BACKUP_FORMAT_VERSION) { "Unsupported backup format version: $formatVersion" }
    val appVersion = root.stringOr("app_version", "")
    val exportedAt = root.longOr("exported_at", 0L)
    val baseMap = root.objectOrNull("settings") ?: error("Missing settings object")
    val plusMap = root.objectOrNull("plus_settings") ?: emptyMap()
    val defaults = buildDefaultAppSettings(current)

    val rawSettings =
        defaults.copy(
            animationSpeed = baseMap.intOr("animation_speed", defaults.animationSpeed),
            animationHelperSpeed = baseMap.intOr("animation_helper_speed", defaults.animationHelperSpeed),
            position = baseMap.intOr("position", defaults.position),
            positionPadding = baseMap.intOr("position_padding", defaults.positionPadding),
            autoCapitalize = baseMap.intOr("auto_capitalize", defaults.autoCapitalize),
            keyboardLayout = baseMap.intOr("keyboard_layout", defaults.keyboardLayout),
            keyboardLayouts = baseMap.stringOr("keyboard_layouts", defaults.keyboardLayouts),
            vibrateOnTap = baseMap.intOr("vibrate_on_tap", defaults.vibrateOnTap),
            vibrateOnSlide = baseMap.intOr("vibrate_on_slide", defaults.vibrateOnSlide),
            slideEnabled = baseMap.intOr("slide_enabled", defaults.slideEnabled),
            slideCursorMovementMode = baseMap.intOr("slide_cursor_movement_mode", defaults.slideCursorMovementMode),
            slideSpacebarDeadzoneEnabled =
                baseMap.intOr("slide_spacebar_deadzone_enabled", defaults.slideSpacebarDeadzoneEnabled),
            slideBackspaceDeadzoneEnabled =
                baseMap.intOr("slide_backspace_deadzone_enabled", defaults.slideBackspaceDeadzoneEnabled),
            slideSensitivity = baseMap.intOr("slide_sensitivity", defaults.slideSensitivity),
            slideHoldEnabled = baseMap.intOr("slide_hold_enabled", defaults.slideHoldEnabled),
            soundOnTap = baseMap.intOr("sound_on_tap", defaults.soundOnTap),
            theme = baseMap.intOr("theme", defaults.theme),
            themeColor = baseMap.intOr("theme_color", defaults.themeColor),
            minSwipeLength = baseMap.intOr("min_swipe_length", defaults.minSwipeLength),
            pushupSize = baseMap.intOr("pushup_size", defaults.pushupSize),
            hideLetters = baseMap.intOr("hide_letters", defaults.hideLetters),
            hideSymbols = baseMap.intOr("hide_symbols", defaults.hideSymbols),
            spacebarMultiTaps = baseMap.intOr("spacebar_multitaps", defaults.spacebarMultiTaps),
            switchToLettersAfterSpace =
                baseMap.intOr("switch_to_letters_after_space", defaults.switchToLettersAfterSpace),
            backdropEnabled = baseMap.intOr("backdrop_enabled", defaults.backdropEnabled),
            keyPadding = baseMap.intOr("key_padding", defaults.keyPadding),
            keyBorderWidth = baseMap.intOr("key_border_width", defaults.keyBorderWidth),
            keyRadius = baseMap.intOr("key_radius", defaults.keyRadius),
            dragReturnEnabled = baseMap.intOr("drag_return_enabled", defaults.dragReturnEnabled),
            circularDragEnabled = baseMap.intOr("circular_drag_enabled", defaults.circularDragEnabled),
            clockwiseDragAction = baseMap.intOr("clockwise_drag_action", defaults.clockwiseDragAction),
            counterclockwiseDragAction =
                baseMap.intOr("counterclockwise_drag_action", defaults.counterclockwiseDragAction),
            ghostKeysEnabled = baseMap.intOr("ghost_keys_enabled", defaults.ghostKeysEnabled),
            keyModifications = baseMap.stringOr("key_modifications", defaults.keyModifications),
            autoSizeKeys = baseMap.intOr("auto_size_keys", defaults.autoSizeKeys),
            nonSquareKeys = baseMap.intOr("non_square_keys", defaults.nonSquareKeys),
            keyWidth = baseMap.intOr("key_width_v18", defaults.keyWidth),
            keyHeight = baseMap.intOr("key_height_v18", defaults.keyHeight),
            ignoreBottomPadding = baseMap.intOr("ignore_bottom_padding", defaults.ignoreBottomPadding),
            showToastOnLayoutSwitch = baseMap.intOr("show_toast_on_layout_switch", defaults.showToastOnLayoutSwitch),
            disableFullscreenEditor = baseMap.intOr("disable_fullscreen_editor", defaults.disableFullscreenEditor),
            clipboardHistoryEnabled = baseMap.intOr("clipboard_history_enabled", defaults.clipboardHistoryEnabled),
            clipboardAutoCleanupEnabled =
                baseMap.intOr("clipboard_auto_cleanup_enabled", defaults.clipboardAutoCleanupEnabled),
            clipboardCleanupAfterMinutes =
                baseMap.intOr("clipboard_cleanup_after_minutes", defaults.clipboardCleanupAfterMinutes),
            clipboardSizeLimitEnabled =
                baseMap.intOr("clipboard_size_limit_enabled", defaults.clipboardSizeLimitEnabled),
            clipboardMaxSize = baseMap.intOr("clipboard_max_size", defaults.clipboardMaxSize),
            usePrivateClipboard = baseMap.intOr("use_private_clipboard", defaults.usePrivateClipboard),
            showOnScreenKeyboard = baseMap.intOr("show_on_screen_keyboard", defaults.showOnScreenKeyboard),
            switchImeMode = baseMap.intOr("switch_ime_mode", defaults.switchImeMode),
            keyboardOpacity = baseMap.intOr("keyboard_opacity", defaults.keyboardOpacity),
            floatingHandlePosition = baseMap.intOr("floating_handle_position", defaults.floatingHandlePosition),
            floatingXFraction = baseMap.floatOr("floating_x_fraction", defaults.floatingXFraction),
            floatingYFraction = baseMap.floatOr("floating_y_fraction", defaults.floatingYFraction),
            keyAnimationType = baseMap.intOr("key_animation_type", defaults.keyAnimationType),
            swipeTrailEnabled = baseMap.intOr("swipe_trail_enabled", defaults.swipeTrailEnabled),
            clipboardShowCharacterCount =
                plusMap.intOr(
                    "clipboard_show_character_count",
                    baseMap.intOr("clipboard_show_character_count", defaults.clipboardShowCharacterCount),
                ),
            clipboardShowCopiedAt =
                plusMap.intOr(
                    "clipboard_show_copied_at",
                    baseMap.intOr("clipboard_show_copied_at", defaults.clipboardShowCopiedAt),
                ),
            clipboardMoveToTopOnPaste =
                plusMap.intOr(
                    "clipboard_move_to_top_on_paste",
                    baseMap.intOr("clipboard_move_to_top_on_paste", defaults.clipboardMoveToTopOnPaste),
                ),
        )

    val saveSensitive = plusMap.boolOr("save_sensitive_clips", false)
    val pinnedClips =
        root
            .stringListOrEmpty("pinned_clips")
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.length <= MAX_PINNED_ITEM_CHARS }
            .distinct()
            .take(MAX_PINNED_IMPORT_COUNT)
            .toList()

    return BackupPayload(
        formatVersion = formatVersion,
        appVersion = appVersion,
        exportedAtMillis = exportedAt,
        appSettings = sanitizeAppSettings(rawSettings, current, bounds),
        saveSensitiveClips = saveSensitive,
        pinnedClips = pinnedClips,
    )
}

private fun Int.coerceFlag(): Int = if (this == 1) 1 else 0

private fun appendObjectEntries(
    sb: StringBuilder,
    entries: List<Pair<String, Any>>,
) {
    entries.forEachIndexed { index, (key, value) ->
        sb.append("    ").append(jsonString(key)).append(": ")
        when (value) {
            is String -> sb.append(jsonString(value))
            is Boolean -> sb.append(if (value) "true" else "false")
            is Float -> sb.append(if (value.isFinite()) value.toString() else "0.0")
            else -> sb.append(value.toString())
        }
        if (index < entries.lastIndex) sb.append(",")
        sb.append("\n")
    }
}

private fun jsonString(value: String): String {
    val sb = StringBuilder(value.length + 2)
    sb.append('"')
    for (ch in value) {
        when (ch) {
            '"' -> sb.append("\\\"")
            '\\' -> sb.append("\\\\")
            '\b' -> sb.append("\\b")
            '\u000C' -> sb.append("\\f")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> appendJsonFallbackChar(sb, ch)
        }
    }
    sb.append('"')
    return sb.toString()
}

private fun appendJsonFallbackChar(
    sb: StringBuilder,
    ch: Char,
) {
    if (ch.code < 0x20) {
        sb.append("\\u").append(ch.code.toString(16).padStart(4, '0'))
    } else {
        sb.append(ch)
    }
}

private fun Map<String, Any?>.intOr(
    key: String,
    default: Int,
): Int =
    when (val v = this[key]) {
        is Number -> v.toInt()
        is Boolean -> if (v) 1 else 0
        else -> default
    }

private fun Map<String, Any?>.longOr(
    key: String,
    default: Long,
): Long = (this[key] as? Number)?.toLong() ?: default

private fun Map<String, Any?>.floatOr(
    key: String,
    default: Float,
): Float = (this[key] as? Number)?.toFloat() ?: default

private fun Map<String, Any?>.boolOr(
    key: String,
    default: Boolean,
): Boolean =
    when (val v = this[key]) {
        is Boolean -> v
        is Number -> v.toInt() == 1
        else -> default
    }

private fun Map<String, Any?>.stringOr(
    key: String,
    default: String,
): String = (this[key] as? String) ?: default

@Suppress("UNCHECKED_CAST")
private fun Map<String, Any?>.objectOrNull(key: String): Map<String, Any?>? = this[key] as? Map<String, Any?>

private fun Map<String, Any?>.stringListOrEmpty(key: String): List<String> =
    (this[key] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

private class JsonReader(
    private val input: String,
) {
    private var pos = 0

    fun parseObject(depth: Int = 0): Map<String, Any?> {
        require(depth < 12) { "JSON nesting too deep" }
        skipWhitespace()
        expect('{')
        val result = LinkedHashMap<String, Any?>()
        skipWhitespace()
        if (peek() == '}') {
            pos++
            return result
        }
        while (true) {
            skipWhitespace()
            val key = parseString()
            skipWhitespace()
            expect(':')
            result[key] = parseValue(depth + 1)
            skipWhitespace()
            when (peek()) {
                ',' -> {
                    pos++
                }

                '}' -> {
                    pos++
                    return result
                }

                else -> {
                    error("Expected ',' or '}' at position $pos")
                }
            }
        }
    }

    private fun parseArray(depth: Int): List<Any?> {
        require(depth < 12) { "JSON nesting too deep" }
        expect('[')
        val result = ArrayList<Any?>()
        skipWhitespace()
        if (peek() == ']') {
            pos++
            return result
        }
        while (true) {
            result.add(parseValue(depth + 1))
            skipWhitespace()
            when (peek()) {
                ',' -> {
                    pos++
                }

                ']' -> {
                    pos++
                    return result
                }

                else -> {
                    error("Expected ',' or ']' at position $pos")
                }
            }
        }
    }

    private fun parseValue(depth: Int): Any? {
        skipWhitespace()
        return when (peek()) {
            '{' -> parseObject(depth)
            '[' -> parseArray(depth)
            '"' -> parseString()
            't' -> parseLiteral("true", true)
            'f' -> parseLiteral("false", false)
            'n' -> parseLiteral("null", null)
            else -> parseNumber()
        }
    }

    private fun parseString(): String {
        expect('"')
        val sb = StringBuilder()
        while (pos < input.length) {
            val ch = input[pos++]
            when (ch) {
                '"' -> {
                    return sb.toString()
                }

                '\\' -> {
                    require(pos < input.length) { "Unterminated escape sequence" }
                    when (val esc = input[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> sb.append(parseUnicodeEscape())
                        else -> error("Invalid escape '\\$esc'")
                    }
                }

                else -> {
                    sb.append(ch)
                }
            }
        }
        error("Unterminated JSON string")
    }

    private fun parseUnicodeEscape(): Char {
        require(pos + 4 <= input.length) { "Invalid unicode escape" }
        val code = input.substring(pos, pos + 4).toInt(16)
        pos += 4
        return code.toChar()
    }

    private fun parseNumber(): Number {
        val start = pos
        if (pos < input.length && input[pos] == '-') pos++
        while (pos < input.length && input[pos].isDigit()) pos++
        var isFloat = false
        if (pos < input.length && input[pos] == '.') {
            isFloat = true
            pos++
            while (pos < input.length && input[pos].isDigit()) pos++
        }
        if (pos < input.length && (input[pos] == 'e' || input[pos] == 'E')) {
            isFloat = true
            pos++
            if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
            while (pos < input.length && input[pos].isDigit()) pos++
        }
        val token = input.substring(start, pos)
        require(token.isNotEmpty()) { "Invalid number at position $start" }
        return if (isFloat) {
            token.toDouble()
        } else {
            token.toLong()
        }
    }

    private fun parseLiteral(
        literal: String,
        value: Any?,
    ): Any? {
        require(input.startsWith(literal, pos)) { "Unexpected token at position $pos" }
        pos += literal.length
        return value
    }

    private fun skipWhitespace() {
        while (pos < input.length && input[pos].isWhitespace()) pos++
    }

    private fun peek(): Char {
        require(pos < input.length) { "Unexpected end of JSON" }
        return input[pos]
    }

    private fun expect(ch: Char) {
        require(peek() == ch) { "Expected '$ch' at position $pos" }
        pos++
    }
}
