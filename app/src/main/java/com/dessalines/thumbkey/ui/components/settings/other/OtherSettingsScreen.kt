package com.dessalines.thumbkey.ui.components.settings.other

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.AppSettingsViewModel
import com.dessalines.thumbkey.db.DEFAULT_SHOW_ON_SCREEN_KEYBOARD
import com.dessalines.thumbkey.db.OtherSettingsUpdate
import com.dessalines.thumbkey.ui.components.settings.M3eSwitchRow
import com.dessalines.thumbkey.ui.components.settings.M3eTone
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eSection
import com.dessalines.thumbkey.utils.toBool
import com.dessalines.thumbkey.utils.toInt

@Composable
fun OtherSettingsScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
) {
    val settings by appSettingsViewModel.appSettings.observeAsState()
    var showOnScreenKeyboardState =
        (settings?.showOnScreenKeyboard ?: DEFAULT_SHOW_ON_SCREEN_KEYBOARD).toBool()

    SettingsM3eScaffold(
        title = stringResource(R.string.other),
        subtitle = "HARDWARE IME",
        navController = navController,
    ) {
        SettingsM3eSection(
            index = "01",
            title = stringResource(R.string.settings_section_general),
        ) {
            M3eSwitchRow(
                title = stringResource(R.string.show_on_screen_keyboard),
                subtitle = stringResource(R.string.show_on_screen_keyboard_description),
                icon = Icons.Outlined.Keyboard,
                iconTone = M3eTone.PRIMARY,
                checked = showOnScreenKeyboardState,
                position = SegmentPosition.SINGLE,
                onCheckedChange = {
                    showOnScreenKeyboardState = it
                    appSettingsViewModel.updateOtherSettings(
                        OtherSettingsUpdate(
                            id = 1,
                            showOnScreenKeyboard = showOnScreenKeyboardState.toInt(),
                        ),
                    )
                },
            )
        }
    }
}
