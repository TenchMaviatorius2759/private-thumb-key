package com.dessalines.thumbkey.ui.components.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpCenter
import androidx.compose.material.icons.outlined.AppRegistration
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.KeyboardAlt
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dessalines.thumbkey.BuildConfig
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.AppSettingsViewModel
import com.dessalines.thumbkey.db.BACKUP_BASE_FIELD_COUNT
import com.dessalines.thumbkey.db.BACKUP_PLUS_FIELD_COUNT
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_HISTORY_ENABLED
import com.dessalines.thumbkey.db.DEFAULT_CLIPBOARD_MAX_SIZE
import com.dessalines.thumbkey.db.DEFAULT_KEYBOARD_LAYOUT
import com.dessalines.thumbkey.db.DEFAULT_KEYBOARD_OPACITY
import com.dessalines.thumbkey.db.DEFAULT_KEY_RADIUS
import com.dessalines.thumbkey.db.DEFAULT_SLIDE_CURSOR_MOVEMENT_MODE
import com.dessalines.thumbkey.db.DEFAULT_THEME
import com.dessalines.thumbkey.ui.components.common.SearchableMultiSelectDialog
import com.dessalines.thumbkey.ui.components.settings.about.USER_GUIDE_URL
import com.dessalines.thumbkey.utils.CursorAccelerationMode
import com.dessalines.thumbkey.utils.KeyboardLayout
import com.dessalines.thumbkey.utils.ThemeMode
import com.dessalines.thumbkey.utils.keyboardLayoutsSetFromDbIndexString
import com.dessalines.thumbkey.utils.openLink
import com.dessalines.thumbkey.utils.toBool
import com.dessalines.thumbkey.utils.updateLayouts
import java.text.Normalizer

@Composable
fun SettingsScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
    thumbkeyEnabled: Boolean,
    thumbkeySelected: Boolean,
) {
    val ctx = LocalContext.current
    val settings by appSettingsViewModel.appSettings.observeAsState()
    val layoutsState = keyboardLayoutsSetFromDbIndexString(settings?.keyboardLayouts)
    val sortedLayouts = remember { KeyboardLayout.entries.sortedBy { it.keyboardDefinition.title } }
    var showLayoutsDialog by rememberSaveable { mutableStateOf(false) }

    val imeReady = thumbkeyEnabled && thumbkeySelected
    val themeMode = ThemeMode.entries.getOrElse(settings?.theme ?: DEFAULT_THEME) { ThemeMode.System }
    val slideMode =
        CursorAccelerationMode.entries.getOrElse(
            settings?.slideCursorMovementMode ?: DEFAULT_SLIDE_CURSOR_MOVEMENT_MODE,
        ) { CursorAccelerationMode.LINEAR }
    val clipEnabled = (settings?.clipboardHistoryEnabled ?: DEFAULT_CLIPBOARD_HISTORY_ENABLED).toBool()
    val clipMax = settings?.clipboardMaxSize ?: DEFAULT_CLIPBOARD_MAX_SIZE
    val keyRadius = settings?.keyRadius ?: DEFAULT_KEY_RADIUS
    val opacity = settings?.keyboardOpacity ?: DEFAULT_KEYBOARD_OPACITY
    val hasKeyMods = !settings?.keyModifications.isNullOrBlank()

    val layoutsMetric = "${layoutsState.size}"
    val clipboardMetric = if (clipEnabled) "2×N · $clipMax" else stringResource(R.string.settings_off_short)
    val geometryMetric = "R$keyRadius · $opacity%"
    val statusBadge =
        stringResource(
            if (imeReady) R.string.settings_status_active else R.string.settings_status_setup,
        )

    SettingsM3eScaffold(
        title = stringResource(R.string.app_name),
        subtitle = "v${BuildConfig.VERSION_NAME} · M3E",
        navController = navController,
        showBack = false,
        statusBadge = statusBadge,
        statusBadgeActive = imeReady,
    ) {
        if (!imeReady) {
            M3eNavigationRow(
                title = stringResource(R.string.setup),
                subtitle = stringResource(R.string.settings_setup_subtitle),
                icon = Icons.Outlined.InstallMobile,
                iconTone = M3eTone.DANGER,
                badgeText = statusBadge,
                badgeTone = M3eTone.DANGER,
                position = SegmentPosition.SINGLE,
                onClick = { navController.navigate("setup") },
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                M3eBentoTile(
                    title = stringResource(R.string.layouts),
                    spec = layoutsState.joinToString(" · ") { it.keyboardDefinition.title },
                    badge = layoutsMetric,
                    icon = Icons.Outlined.KeyboardAlt,
                    accented = true,
                    onClick = { showLayoutsDialog = true },
                    modifier = Modifier.weight(1f),
                )
                M3eBentoTile(
                    title = stringResource(R.string.look_and_feel),
                    spec = geometryMetric,
                    badge = stringResource(themeMode.resId),
                    icon = Icons.Outlined.Palette,
                    iconTone = M3eTone.PRIMARY,
                    onClick = { navController.navigate("lookAndFeel") },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                M3eBentoTile(
                    title = stringResource(R.string.clipboard_history),
                    spec = if (clipEnabled) "2×N · M3E" else stringResource(R.string.settings_off_short),
                    badge = clipboardMetric,
                    icon = Icons.Outlined.ContentPaste,
                    iconTone = M3eTone.TERTIARY,
                    badgeTone = if (clipEnabled) M3eTone.TERTIARY else M3eTone.NEUTRAL,
                    onClick = { navController.navigate("clipboardSettings") },
                    modifier = Modifier.weight(1f),
                )
                M3eBentoTile(
                    title = stringResource(R.string.backup_and_restore),
                    spec = "ZIP · JSON · Plus",
                    badge = "${BACKUP_BASE_FIELD_COUNT + BACKUP_PLUS_FIELD_COUNT}+",
                    icon = Icons.Outlined.Restore,
                    iconTone = M3eTone.TERTIARY,
                    badgeTone = M3eTone.PRIMARY,
                    onClick = { navController.navigate("backupAndRestore") },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        SettingsM3eSection(
            index = "01",
            title = stringResource(R.string.settings_section_customization),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.behavior),
                subtitle = stringResource(R.string.settings_behavior_subtitle),
                icon = Icons.Outlined.TouchApp,
                iconTone = M3eTone.PRIMARY,
                badgeText = stringResource(slideMode.resId).substringBefore(':'),
                position = SegmentPosition.TOP,
                onClick = { navController.navigate("behavior") },
            )
            M3eNavigationRow(
                title = stringResource(R.string.modify_keys),
                subtitle = stringResource(R.string.settings_modify_keys_subtitle),
                icon = Icons.Outlined.AppRegistration,
                iconTone = M3eTone.NEUTRAL,
                badgeText = if (hasKeyMods) "YAML" else null,
                position = SegmentPosition.BOTTOM,
                onClick = { navController.navigate("modifyKeys") },
            )
        }

        SettingsM3eSection(
            index = "02",
            title = stringResource(R.string.settings_section_system),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.other),
                subtitle = stringResource(R.string.settings_other_subtitle),
                icon = Icons.Outlined.Build,
                iconTone = M3eTone.NEUTRAL,
                position = SegmentPosition.TOP,
                onClick = { navController.navigate("otherSettings") },
            )
            M3eNavigationRow(
                title = stringResource(R.string.user_guide),
                subtitle = stringResource(R.string.settings_guide_subtitle),
                icon = Icons.AutoMirrored.Outlined.HelpCenter,
                iconTone = M3eTone.NEUTRAL,
                badgeText = "FAQ",
                position = SegmentPosition.MIDDLE,
                onClick = { openLink(USER_GUIDE_URL, ctx) },
            )
            M3eNavigationRow(
                title = stringResource(R.string.about),
                subtitle = stringResource(R.string.settings_about_subtitle),
                icon = Icons.Outlined.Info,
                iconTone = M3eTone.NEUTRAL,
                badgeText = BuildConfig.VERSION_NAME.substringBefore('-'),
                position = SegmentPosition.BOTTOM,
                onClick = { navController.navigate("about") },
            )
        }

        M3eTestSandboxCard()
    }

    if (showLayoutsDialog) {
        SearchableMultiSelectDialog(
            title = stringResource(R.string.layouts),
            value = layoutsState,
            values = sortedLayouts,
            searchPlaceholder = stringResource(R.string.search_layouts),
            emptySearchText = stringResource(R.string.no_layouts_found),
            valueToText = { AnnotatedString(it.keyboardDefinition.title) },
            searchFilter = ::matchesSearchQuery,
            onDismiss = { showLayoutsDialog = false },
            onConfirm = { chosen ->
                val update =
                    chosen.ifEmpty {
                        keyboardLayoutsSetFromDbIndexString(DEFAULT_KEYBOARD_LAYOUT.toString())
                    }
                updateLayouts(appSettingsViewModel, update)
            },
        )
    }
}

private fun matchesSearchQuery(
    keyboardLayout: KeyboardLayout,
    text: String,
    query: String,
): Boolean {
    if (query.isBlank()) return true
    val normalizedQuery = stripCombiningMarks(query)
    return stripCombiningMarks(text).contains(normalizedQuery, ignoreCase = true) ||
        keyboardLayout.name.contains(normalizedQuery, ignoreCase = true)
}

private val COMBINING_MARKS_REGEX = Regex("""\p{Mn}+""")

private fun stripCombiningMarks(s: String): String = COMBINING_MARKS_REGEX.replace(Normalizer.normalize(s, Normalizer.Form.NFD), "")
