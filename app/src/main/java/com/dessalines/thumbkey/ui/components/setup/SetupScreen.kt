package com.dessalines.thumbkey.ui.components.setup

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardAlt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.ui.components.settings.M3eCtaButton
import com.dessalines.thumbkey.ui.components.settings.M3eNavigationRow
import com.dessalines.thumbkey.ui.components.settings.M3eTone
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eSection
import splitties.systemservices.inputMethodManager

@Composable
fun SetupScreen(
    navController: NavController,
    thumbkeyEnabled: Boolean,
    thumbkeySelected: Boolean,
) {
    val ctx = LocalContext.current

    SettingsM3eScaffold(
        title = stringResource(R.string.setup_thumbkey),
        subtitle = "IME INITIALIZATION",
        navController = navController,
        showBack = false,
        statusBadge =
            stringResource(
                if (thumbkeyEnabled && thumbkeySelected) {
                    R.string.settings_status_active
                } else {
                    R.string.settings_status_setup
                },
            ),
        statusBadgeActive = thumbkeyEnabled && thumbkeySelected,
    ) {
        SettingsM3eSection(
            index = "01",
            title = stringResource(R.string.setup),
        ) {
            if (!thumbkeyEnabled) {
                M3eNavigationRow(
                    title = stringResource(R.string.enable_thumbkey),
                    icon = Icons.Outlined.Settings,
                    iconTone = M3eTone.PRIMARY,
                    badgeText = "01",
                    badgeTone = M3eTone.PRIMARY,
                    position = if (thumbkeySelected) SegmentPosition.SINGLE else SegmentPosition.TOP,
                    onClick = { ctx.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                )
            }
            if (!thumbkeySelected) {
                M3eNavigationRow(
                    title = stringResource(R.string.select_thumbkey),
                    icon = Icons.Outlined.KeyboardAlt,
                    iconTone = M3eTone.TERTIARY,
                    badgeText = "02",
                    badgeTone = M3eTone.TERTIARY,
                    position = if (thumbkeyEnabled) SegmentPosition.SINGLE else SegmentPosition.BOTTOM,
                    onClick = { inputMethodManager.showInputMethodPicker() },
                )
            }
        }

        M3eCtaButton(
            text = stringResource(R.string.finish_setup),
            icon = Icons.Outlined.Check,
            tone = M3eTone.PRIMARY,
            onClick = { navController.navigate("settings") },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
