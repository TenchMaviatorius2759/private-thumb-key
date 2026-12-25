package com.dessalines.thumbkey.ui.components.settings.modifykeys

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.outlined.QuestionMark
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.AppSettingsViewModel
import com.dessalines.thumbkey.db.DEFAULT_KEY_MODIFICATIONS
import com.dessalines.thumbkey.db.KeyModificationsUpdate
import com.dessalines.thumbkey.ui.components.settings.M3eNavigationRow
import com.dessalines.thumbkey.ui.components.settings.M3eSegmentCard
import com.dessalines.thumbkey.ui.components.settings.M3eTestSandboxCard
import com.dessalines.thumbkey.ui.components.settings.M3eTone
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eSection
import com.dessalines.thumbkey.utils.checkAllKeyboardModifications
import com.dessalines.thumbkey.utils.openLink
import kotlinx.coroutines.delay

const val MODIFY_KEYS_URL = "https://github.com/TenchMaviatorius2759/private-thumb-key/blob/main/FAQ.md"

@Composable
fun ModifyKeysScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
) {
    val ctx = LocalContext.current
    val settings by appSettingsViewModel.appSettings.observeAsState()
    val savedMods = settings?.keyModifications ?: DEFAULT_KEY_MODIFICATIONS
    var textState by remember { mutableStateOf(TextFieldValue(savedMods)) }
    val keyModificationsError = remember { mutableStateOf<String?>(null) }
    var dirty by remember { mutableStateOf(false) }

    LaunchedEffect(savedMods) {
        if (!dirty && textState.text != savedMods) {
            textState = TextFieldValue(savedMods)
        }
    }

    LaunchedEffect(savedMods) {
        if (savedMods.isEmpty()) {
            keyModificationsError.value = null
        } else {
            checkAllKeyboardModifications(savedMods, keyModificationsError)
        }
    }

    LaunchedEffect(textState.text) {
        if (dirty) {
            delay(300)
            dirty = false
            appSettingsViewModel.updateKeyModifications(
                KeyModificationsUpdate(
                    id = 1,
                    keyModifications = textState.text,
                ),
            )
        }
    }

    val statusText =
        when {
            keyModificationsError.value != null -> stringResource(R.string.yaml_status_error)
            textState.text.isBlank() -> stringResource(R.string.yaml_status_empty)
            else -> stringResource(R.string.yaml_status_valid)
        }

    SettingsM3eScaffold(
        title = stringResource(R.string.modify_keys),
        subtitle = "YAML · ${textState.text.encodeToByteArray().size} B",
        navController = navController,
        statusBadge = statusText,
        statusBadgeActive = keyModificationsError.value == null,
    ) {
        SettingsM3eSection(
            index = "01",
            title = stringResource(R.string.settings_section_yaml_editor),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.how_to_modify_keys),
                subtitle = stringResource(R.string.settings_guide_subtitle),
                icon = Icons.Outlined.QuestionMark,
                iconTone = M3eTone.PRIMARY,
                badgeText = "FAQ",
                position = SegmentPosition.TOP,
                onClick = { openLink(MODIFY_KEYS_URL, ctx) },
            )
            M3eSegmentCard(position = SegmentPosition.BOTTOM) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                    value = textState,
                    onValueChange = {
                        if (textState.text != it.text) dirty = true
                        textState = it
                    },
                    textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    shape = RoundedCornerShape(16.dp),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.key_modification_placeholder),
                            fontFamily = FontFamily.Monospace,
                        )
                    },
                    trailingIcon = {
                        if (keyModificationsError.value != null) {
                            Icon(
                                imageVector = Icons.Filled.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    },
                    isError = keyModificationsError.value != null,
                )
                keyModificationsError.value?.let { errorMsg ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }

        M3eTestSandboxCard()
    }
}
