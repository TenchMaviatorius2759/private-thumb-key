package com.dessalines.thumbkey.ui.components.settings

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.navigation.NavController
import com.dessalines.thumbkey.BuildConfig
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.AppSettingsViewModel
import com.dessalines.thumbkey.db.DEFAULT_KEYBOARD_LAYOUT
import com.dessalines.thumbkey.ui.components.common.SearchableMultiSelectDialog
import com.dessalines.thumbkey.ui.components.settings.about.USER_GUIDE_URL
import com.dessalines.thumbkey.utils.KeyboardLayout
import com.dessalines.thumbkey.utils.keyboardLayoutsSetFromDbIndexString
import com.dessalines.thumbkey.utils.openLink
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

    SettingsM3eScaffold(
        title = "",
        subtitle = "",
        navController = navController,
        showBack = false,
    ) {
        SettingsHeroHeader(
            title = stringResource(R.string.app_name),
            version = BuildConfig.VERSION_NAME,
        )

        if (!imeReady) {
            M3eNavigationRow(
                title = stringResource(R.string.setup),
                subtitle = stringResource(R.string.settings_setup_subtitle),
                icon = Icons.Outlined.InstallMobile,
                iconTone = M3eTone.DANGER,
                position = SegmentPosition.SINGLE,
                onClick = { navController.navigate("setup") },
            )
        }

        SettingsM3eSection(
            index = "",
            title = stringResource(R.string.settings_section_input),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.layouts),
                subtitle = layoutsState.joinToString(", ") { it.keyboardDefinition.title },
                icon = Icons.Outlined.KeyboardAlt,
                position = SegmentPosition.TOP,
                onClick = { showLayoutsDialog = true },
            )
            M3eNavigationRow(
                title = stringResource(R.string.look_and_feel),
                icon = Icons.Outlined.Palette,
                position = SegmentPosition.MIDDLE,
                onClick = { navController.navigate("lookAndFeel") },
            )
            M3eNavigationRow(
                title = stringResource(R.string.behavior),
                icon = Icons.Outlined.TouchApp,
                position = SegmentPosition.MIDDLE,
                onClick = { navController.navigate("behavior") },
            )
            M3eNavigationRow(
                title = stringResource(R.string.clipboard_history),
                icon = Icons.Outlined.ContentPaste,
                position = SegmentPosition.MIDDLE,
                onClick = { navController.navigate("clipboardSettings") },
            )
            M3eNavigationRow(
                title = stringResource(R.string.modify_keys),
                icon = Icons.Outlined.AppRegistration,
                position = SegmentPosition.BOTTOM,
                onClick = { navController.navigate("modifyKeys") },
            )
        }

        SettingsM3eSection(
            index = "",
            title = stringResource(R.string.settings_section_system),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.backup_and_restore),
                icon = Icons.Outlined.Restore,
                position = SegmentPosition.TOP,
                onClick = { navController.navigate("backupAndRestore") },
            )
            M3eNavigationRow(
                title = stringResource(R.string.other),
                icon = Icons.Outlined.Build,
                position = SegmentPosition.MIDDLE,
                onClick = { navController.navigate("otherSettings") },
            )
            M3eNavigationRow(
                title = stringResource(R.string.user_guide),
                icon = Icons.AutoMirrored.Outlined.HelpCenter,
                badgeText = "FAQ",
                position = SegmentPosition.MIDDLE,
                onClick = { openLink(USER_GUIDE_URL, ctx) },
            )
            M3eNavigationRow(
                title = stringResource(R.string.about),
                icon = Icons.Outlined.Info,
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
