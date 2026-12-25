package com.dessalines.thumbkey.ui.components.settings.backupandrestore

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.ResetTv
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.db.AppSettingsRepository
import com.dessalines.thumbkey.db.AppSettingsViewModel
import com.dessalines.thumbkey.db.BACKUP_BASE_FIELD_COUNT
import com.dessalines.thumbkey.db.BACKUP_FORMAT_VERSION
import com.dessalines.thumbkey.db.BACKUP_PLUS_FIELD_COUNT
import com.dessalines.thumbkey.db.BackupImportPreview
import com.dessalines.thumbkey.db.BackupSourceKind
import com.dessalines.thumbkey.db.ClipboardRepository
import com.dessalines.thumbkey.db.SettingsBackupManager
import com.dessalines.thumbkey.db.buildDefaultAppSettings
import com.dessalines.thumbkey.ui.components.keyboard.entrySurface
import com.dessalines.thumbkey.ui.components.keyboard.panel
import com.dessalines.thumbkey.ui.components.keyboard.readableOn
import com.dessalines.thumbkey.ui.components.settings.M3eCtaButton
import com.dessalines.thumbkey.ui.components.settings.M3eMonoPill
import com.dessalines.thumbkey.ui.components.settings.M3eNavigationRow
import com.dessalines.thumbkey.ui.components.settings.M3eSegmentCard
import com.dessalines.thumbkey.ui.components.settings.M3eSwitchRow
import com.dessalines.thumbkey.ui.components.settings.M3eTone
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eSection
import com.dessalines.thumbkey.utils.PlusSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupAndRestoreScreen(
    navController: NavController,
    appSettingsViewModel: AppSettingsViewModel,
    appSettingsRepository: AppSettingsRepository,
    clipboardRepository: ClipboardRepository?,
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by appSettingsViewModel.appSettings.observeAsState()
    var includePinned by remember { mutableStateOf(PlusSettings.backupIncludePinned(ctx)) }
    var exportablePinnedCount by remember { mutableIntStateOf(0) }
    var showConfirmResetDialog by remember { mutableStateOf(false) }
    var pendingPreview by remember { mutableStateOf<BackupImportPreview?>(null) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(clipboardRepository) {
        if (clipboardRepository != null) {
            exportablePinnedCount =
                withContext(Dispatchers.IO) {
                    clipboardRepository.getExportablePinnedItems().size
                }
        }
    }

    val exportedTemplate = stringResource(R.string.backup_exported_summary)
    val restoredMsg = stringResource(R.string.backup_restored_success)
    val restoredPinnedTemplate = stringResource(R.string.backup_restored_with_pinned)
    val resetDoneMsg = stringResource(R.string.backup_reset_done)
    val operationFailedTemplate = stringResource(R.string.database_operation_failed)

    val exportZipLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/zip"),
        ) { uri ->
            val current = settings ?: buildDefaultAppSettings()
            if (uri != null) {
                busy = true
                scope.launch {
                    val result =
                        withContext(Dispatchers.IO) {
                            SettingsBackupManager.exportZip(
                                context = ctx,
                                uri = uri,
                                settings = current,
                                includePinned = includePinned,
                                clipboardRepository = clipboardRepository,
                            )
                        }
                    busy = false
                    result
                        .onSuccess { summary ->
                            Toast
                                .makeText(
                                    ctx,
                                    exportedTemplate.format(summary.baseFieldCount, summary.plusFieldCount),
                                    Toast.LENGTH_SHORT,
                                ).show()
                        }.onFailure { err ->
                            Toast
                                .makeText(
                                    ctx,
                                    operationFailedTemplate.format(err.message ?: err.javaClass.simpleName),
                                    Toast.LENGTH_LONG,
                                ).show()
                        }
                }
            }
        }

    val exportJsonLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/json"),
        ) { uri ->
            val current = settings ?: buildDefaultAppSettings()
            if (uri != null) {
                busy = true
                scope.launch {
                    val result =
                        withContext(Dispatchers.IO) {
                            SettingsBackupManager.exportJson(
                                context = ctx,
                                uri = uri,
                                settings = current,
                                includePinned = includePinned,
                                clipboardRepository = clipboardRepository,
                            )
                        }
                    busy = false
                    result
                        .onSuccess { summary ->
                            Toast
                                .makeText(
                                    ctx,
                                    exportedTemplate.format(summary.baseFieldCount, summary.plusFieldCount),
                                    Toast.LENGTH_SHORT,
                                ).show()
                        }.onFailure { err ->
                            Toast
                                .makeText(
                                    ctx,
                                    operationFailedTemplate.format(err.message ?: err.javaClass.simpleName),
                                    Toast.LENGTH_LONG,
                                ).show()
                        }
                }
            }
        }

    val importLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument(),
        ) { uri ->
            if (uri != null) {
                busy = true
                scope.launch {
                    val result =
                        withContext(Dispatchers.IO) {
                            SettingsBackupManager.inspectBackup(ctx, uri, settings)
                        }
                    busy = false
                    result
                        .onSuccess { preview ->
                            pendingPreview = preview
                        }.onFailure { err ->
                            Toast
                                .makeText(
                                    ctx,
                                    operationFailedTemplate.format(err.message ?: err.javaClass.simpleName),
                                    Toast.LENGTH_LONG,
                                ).show()
                        }
                }
            }
        }

    val yamlBytes = (settings?.keyModifications ?: "").encodeToByteArray().size
    val totalFields = BACKUP_BASE_FIELD_COUNT + BACKUP_PLUS_FIELD_COUNT

    SettingsM3eScaffold(
        title = stringResource(R.string.backup_and_restore),
        subtitle = "ZIP / JSON · $totalFields PARAMS",
        navController = navController,
    ) {
        SettingsM3eSection(
            index = "01",
            title = stringResource(R.string.settings_section_backup_scope),
            meta = "FORMAT v$BACKUP_FORMAT_VERSION",
        ) {
            M3eSegmentCard(position = SegmentPosition.TOP) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ManifestLine(
                        title = stringResource(R.string.backup_base_settings),
                        code = "AppSettings (v31)",
                        badge = BACKUP_BASE_FIELD_COUNT.toString(),
                        tone = M3eTone.NEUTRAL,
                    )
                    ManifestLine(
                        title = stringResource(R.string.backup_plus_settings),
                        code = stringResource(R.string.backup_plus_settings_desc),
                        badge = "+$BACKUP_PLUS_FIELD_COUNT",
                        tone = M3eTone.PRIMARY,
                    )
                    ManifestLine(
                        title = stringResource(R.string.backup_yaml_modifications),
                        code = "key_modifications",
                        badge = "$yamlBytes B",
                        tone = M3eTone.NEUTRAL,
                    )
                    ManifestLine(
                        title = stringResource(R.string.backup_pinned_templates),
                        code = "is_pinned=1, is_sensitive=0",
                        badge =
                            if (includePinned) {
                                exportablePinnedCount.toString()
                            } else {
                                stringResource(R.string.settings_off_short)
                            },
                        tone = if (includePinned) M3eTone.TERTIARY else M3eTone.NEUTRAL,
                    )
                }
            }
            M3eSwitchRow(
                title = stringResource(R.string.backup_include_pinned),
                subtitle = stringResource(R.string.backup_include_pinned_desc),
                icon = Icons.Outlined.ContentPaste,
                iconTone = M3eTone.TERTIARY,
                checked = includePinned,
                position = SegmentPosition.BOTTOM,
                onCheckedChange = {
                    includePinned = it
                    PlusSettings.setBackupIncludePinned(ctx, it)
                },
            )
        }

        SettingsM3eSection(
            index = "02",
            title = stringResource(R.string.settings_section_backup_actions),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                M3eCtaButton(
                    text = stringResource(R.string.backup_export_zip),
                    icon = Icons.Outlined.Save,
                    tone = M3eTone.PRIMARY,
                    enabled = !busy,
                    onClick = { exportZipLauncher.launch("${backupDatePrefix()}-thumb-key-plus.zip") },
                    modifier = Modifier.weight(1f),
                )
                M3eCtaButton(
                    text = stringResource(R.string.backup_export_json),
                    icon = Icons.Outlined.Code,
                    tone = M3eTone.NEUTRAL,
                    enabled = !busy,
                    onClick = { exportJsonLauncher.launch("${backupDatePrefix()}-thumb-key-plus.json") },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(4.dp))
            M3eNavigationRow(
                title = stringResource(R.string.backup_import_unified),
                subtitle = stringResource(R.string.backup_import_unified_desc),
                icon = Icons.Outlined.FileUpload,
                iconTone = M3eTone.TERTIARY,
                badgeText = "ZIP / JSON",
                badgeTone = M3eTone.TERTIARY,
                position = SegmentPosition.SINGLE,
                enabled = !busy,
                onClick = {
                    importLauncher.launch(
                        arrayOf(
                            "application/zip",
                            "application/json",
                            "text/plain",
                            "application/octet-stream",
                        ),
                    )
                },
            )
        }

        SettingsM3eSection(
            index = "03",
            title = stringResource(R.string.settings_section_backup_reset),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.reset_to_defaults),
                subtitle = stringResource(R.string.backup_reset_desc),
                icon = Icons.Outlined.ResetTv,
                iconTone = M3eTone.DANGER,
                position = SegmentPosition.SINGLE,
                enabled = !busy,
                onClick = { showConfirmResetDialog = true },
            )
        }
    }

    val preview = pendingPreview
    if (preview != null) {
        BackupImportPreviewDialog(
            preview = preview,
            onDismiss = { pendingPreview = null },
            onConfirm = {
                pendingPreview = null
                busy = true
                scope.launch {
                    val result =
                        withContext(Dispatchers.IO) {
                            SettingsBackupManager.applyBackup(
                                context = ctx,
                                preview = preview,
                                appSettingsRepository = appSettingsRepository,
                                clipboardRepository = clipboardRepository,
                            )
                        }
                    busy = false
                    result
                        .onSuccess { outcome ->
                            if (outcome.requiresRestart) {
                                SettingsBackupManager.restartApp(ctx)
                            } else {
                                if (clipboardRepository != null) {
                                    exportablePinnedCount =
                                        withContext(Dispatchers.IO) {
                                            clipboardRepository.getExportablePinnedItems().size
                                        }
                                }
                                val msg =
                                    if (outcome.restoredPinnedCount > 0) {
                                        restoredPinnedTemplate.format(outcome.restoredPinnedCount)
                                    } else {
                                        restoredMsg
                                    }
                                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                            }
                        }.onFailure { err ->
                            Toast
                                .makeText(
                                    ctx,
                                    operationFailedTemplate.format(err.message ?: err.javaClass.simpleName),
                                    Toast.LENGTH_LONG,
                                ).show()
                        }
                }
            },
        )
    }

    if (showConfirmResetDialog) {
        BackupResetConfirmDialog(
            onDismiss = { showConfirmResetDialog = false },
            onConfirm = {
                showConfirmResetDialog = false
                appSettingsViewModel.update(buildDefaultAppSettings(settings))
                PlusSettings.resetAll(ctx)
                Toast.makeText(ctx, resetDoneMsg, Toast.LENGTH_SHORT).show()
            },
        )
    }
}

@Composable
private fun ManifestLine(
    title: String,
    code: String,
    badge: String,
    tone: M3eTone,
) {
    val scheme = MaterialTheme.colorScheme
    val panel = scheme.panel()
    val ink = scheme.readableOn(panel, scheme.onSurface)
    val muted = scheme.readableOn(panel, scheme.onSurfaceVariant, minimum = 3.0)

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(panel)
                .padding(horizontal = 11.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ink,
            )
            Text(
                text = code,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = muted,
            )
        }
        M3eMonoPill(text = badge, tone = tone)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackupImportPreviewDialog(
    preview: BackupImportPreview,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)
    val sourceLabel =
        when (preview.sourceKind) {
            BackupSourceKind.PLUS_ZIP -> stringResource(R.string.backup_source_plus_zip)
            BackupSourceKind.PLUS_JSON -> stringResource(R.string.backup_source_plus_json)
            BackupSourceKind.LEGACY_ZIP -> stringResource(R.string.backup_source_legacy_zip)
        }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = surface.color,
            contentColor = ink,
            border = surface.border?.let { BorderStroke(1.dp, it) },
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.backup_preview_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = ink,
                    )
                    M3eMonoPill(text = "VALID", tone = M3eTone.TERTIARY)
                }
                Text(
                    text =
                        if (preview.appVersion.isNotBlank()) {
                            "$sourceLabel · ${preview.appVersion}"
                        } else {
                            sourceLabel
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = muted,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ManifestLine(
                        title = stringResource(R.string.backup_base_settings),
                        code = "AppDB",
                        badge = preview.baseFieldCount.toString(),
                        tone = M3eTone.NEUTRAL,
                    )
                    ManifestLine(
                        title = stringResource(R.string.backup_plus_settings),
                        code = "PlusSettings + UI",
                        badge = "+${preview.plusFieldCount}",
                        tone = if (preview.plusFieldCount > 0) M3eTone.PRIMARY else M3eTone.NEUTRAL,
                    )
                    ManifestLine(
                        title = stringResource(R.string.backup_yaml_modifications),
                        code = "key_modifications",
                        badge = "${preview.keyModificationsBytes} B",
                        tone = M3eTone.NEUTRAL,
                    )
                    ManifestLine(
                        title = stringResource(R.string.backup_pinned_templates),
                        code = "is_sensitive=0",
                        badge = preview.pinnedClipsCount.toString(),
                        tone = if (preview.pinnedClipsCount > 0) M3eTone.TERTIARY else M3eTone.NEUTRAL,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    M3eCtaButton(
                        text = stringResource(R.string.cancel),
                        icon = Icons.Outlined.Close,
                        tone = M3eTone.NEUTRAL,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    M3eCtaButton(
                        text = stringResource(R.string.backup_restore_confirm),
                        icon = Icons.Outlined.FileUpload,
                        tone = M3eTone.PRIMARY,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackupResetConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val surface = scheme.entrySurface()
    val ink = scheme.readableOn(surface.color, scheme.onSurface)
    val muted = scheme.readableOn(surface.color, scheme.onSurfaceVariant, minimum = 3.0)

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = surface.color,
            contentColor = ink,
            border = surface.border?.let { BorderStroke(1.dp, it) },
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.reset_to_defaults),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ink,
                )
                Text(
                    text = stringResource(R.string.reset_to_defaults_msg),
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    M3eCtaButton(
                        text = stringResource(R.string.cancel),
                        icon = Icons.Outlined.Close,
                        tone = M3eTone.NEUTRAL,
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    M3eCtaButton(
                        text = stringResource(R.string.reset_to_defaults_confirm),
                        icon = Icons.Outlined.ResetTv,
                        tone = M3eTone.DANGER,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private fun backupDatePrefix(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
