package com.dessalines.thumbkey.db

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.dessalines.thumbkey.utils.CircularDragAction
import com.dessalines.thumbkey.utils.CursorAccelerationMode
import com.dessalines.thumbkey.utils.FloatingHandlePosition
import com.dessalines.thumbkey.utils.ImeSwitchMode
import com.dessalines.thumbkey.utils.KeyAnimationType
import com.dessalines.thumbkey.utils.KeyboardLayout
import com.dessalines.thumbkey.utils.KeyboardPosition
import com.dessalines.thumbkey.utils.PlusSettings
import com.dessalines.thumbkey.utils.PlusSettingsSnapshot
import com.dessalines.thumbkey.utils.ThemeColor
import com.dessalines.thumbkey.utils.ThemeMode
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.system.exitProcess

data class BackupExportSummary(
    val baseFieldCount: Int,
    val plusFieldCount: Int,
    val pinnedClipsCount: Int,
)

data class BackupImportPreview(
    val sourceKind: BackupSourceKind,
    val appVersion: String,
    val baseFieldCount: Int,
    val plusFieldCount: Int,
    val keyModificationsBytes: Int,
    val pinnedClipsCount: Int,
    val payload: BackupPayload?,
    val uri: Uri,
)

data class BackupRestoreOutcome(
    val requiresRestart: Boolean,
    val restoredPinnedCount: Int,
)

object SettingsBackupManager {
    private val zipMagic = byteArrayOf(0x50, 0x4B, 0x03, 0x04)

    fun validationBounds(): BackupValidationBounds =
        BackupValidationBounds(
            maxThemeMode = ThemeMode.entries.lastIndex,
            maxThemeColor = ThemeColor.entries.lastIndex,
            maxPosition = KeyboardPosition.entries.lastIndex,
            maxSlideCursorMode = CursorAccelerationMode.entries.lastIndex,
            maxCircularDragAction = CircularDragAction.entries.lastIndex,
            maxImeSwitchMode = ImeSwitchMode.entries.lastIndex,
            maxFloatingHandlePosition = FloatingHandlePosition.entries.lastIndex,
            maxKeyAnimationType = KeyAnimationType.entries.lastIndex,
            maxLayoutIndex = KeyboardLayout.entries.lastIndex,
        )

    suspend fun exportJson(
        context: Context,
        uri: Uri,
        settings: AppSettings,
        includePinned: Boolean,
        clipboardRepository: ClipboardRepository?,
    ): Result<BackupExportSummary> =
        runCatching {
            val payload = buildPayload(context, settings, includePinned, clipboardRepository)
            val bytes = encodeBackupJson(payload).encodeToByteArray()
            val out = context.contentResolver.openOutputStream(uri) ?: error("Cannot open output stream")
            out.use { it.write(bytes) }
            BackupExportSummary(
                baseFieldCount = BACKUP_BASE_FIELD_COUNT,
                plusFieldCount = BACKUP_PLUS_FIELD_COUNT,
                pinnedClipsCount = payload.pinnedClips.size,
            )
        }

    suspend fun exportZip(
        context: Context,
        uri: Uri,
        settings: AppSettings,
        includePinned: Boolean,
        clipboardRepository: ClipboardRepository?,
    ): Result<BackupExportSummary> =
        runCatching {
            val payload = buildPayload(context, settings, includePinned, clipboardRepository)
            val jsonBytes = encodeBackupJson(payload).encodeToByteArray()
            val dbHelper = AppDB.getDatabase(context).openHelper
            checkpointDatabase(dbHelper)
            val dbPath = dbHelper.readableDatabase.path ?: error("Database path unavailable")
            val dbFile = File(dbPath)
            val walFile = File("$dbPath-wal")
            val shmFile = File("$dbPath-shm")

            val out = context.contentResolver.openOutputStream(uri) ?: error("Cannot open output stream")
            out.use { rawOut ->
                ZipOutputStream(rawOut).use { zip ->
                    if (dbFile.exists()) writeFileToZip(zip, "thumbkey", dbFile)
                    if (walFile.exists() && walFile.length() > 0L) writeFileToZip(zip, "thumbkey-wal", walFile)
                    if (shmFile.exists() && shmFile.length() > 0L) writeFileToZip(zip, "thumbkey-shm", shmFile)
                    zip.putNextEntry(ZipEntry(BACKUP_JSON_ENTRY))
                    zip.write(jsonBytes)
                    zip.closeEntry()
                }
            }
            BackupExportSummary(
                baseFieldCount = BACKUP_BASE_FIELD_COUNT,
                plusFieldCount = BACKUP_PLUS_FIELD_COUNT,
                pinnedClipsCount = payload.pinnedClips.size,
            )
        }

    fun inspectBackup(
        context: Context,
        uri: Uri,
        currentSettings: AppSettings?,
    ): Result<BackupImportPreview> =
        runCatching {
            val raw = readBoundedBytes(context, uri, MAX_BACKUP_ZIP_UNCOMPRESSED_BYTES)
            require(raw.isNotEmpty()) { "Backup file is empty" }
            val bounds = validationBounds()
            if (isZipBytes(raw)) {
                inspectZip(raw, uri, currentSettings, bounds)
            } else {
                require(raw.size <= MAX_BACKUP_JSON_BYTES) { "JSON backup exceeds size limit" }
                val payload = decodeBackupJson(raw.decodeToString(), currentSettings, bounds)
                BackupImportPreview(
                    sourceKind = BackupSourceKind.PLUS_JSON,
                    appVersion = payload.appVersion,
                    baseFieldCount = BACKUP_BASE_FIELD_COUNT,
                    plusFieldCount = BACKUP_PLUS_FIELD_COUNT,
                    keyModificationsBytes =
                        payload.appSettings.keyModifications
                            .encodeToByteArray()
                            .size,
                    pinnedClipsCount = payload.pinnedClips.size,
                    payload = payload,
                    uri = uri,
                )
            }
        }

    suspend fun applyBackup(
        context: Context,
        preview: BackupImportPreview,
        appSettingsRepository: AppSettingsRepository,
        clipboardRepository: ClipboardRepository?,
    ): Result<BackupRestoreOutcome> =
        runCatching {
            val payload = preview.payload
            if (payload != null) {
                appSettingsRepository.update(payload.appSettings)
                PlusSettings.restore(
                    context,
                    PlusSettingsSnapshot(saveSensitiveClips = payload.saveSensitiveClips),
                )
                val restoredPinned = clipboardRepository?.importPinnedTemplates(payload.pinnedClips) ?: 0
                clipboardRepository?.cleanUpHistory()
                BackupRestoreOutcome(
                    requiresRestart = false,
                    restoredPinnedCount = restoredPinned,
                )
            } else {
                restoreLegacyZipDatabase(context, preview.uri)
                BackupRestoreOutcome(
                    requiresRestart = true,
                    restoredPinnedCount = 0,
                )
            }
        }

    fun restartApp(context: Context) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
        exitProcess(0)
    }

    private suspend fun buildPayload(
        context: Context,
        settings: AppSettings,
        includePinned: Boolean,
        clipboardRepository: ClipboardRepository?,
    ): BackupPayload {
        val pinnedTexts =
            if (includePinned && clipboardRepository != null) {
                clipboardRepository.getExportablePinnedItems().map { it.text }
            } else {
                emptyList()
            }
        val appVersion =
            runCatching {
                context.packageManager
                    .getPackageInfo(context.packageName, 0)
                    .versionName
                    .orEmpty()
            }.getOrDefault("")
        val plusSnapshot = PlusSettings.snapshot(context)
        return BackupPayload(
            formatVersion = BACKUP_FORMAT_VERSION,
            appVersion = appVersion,
            exportedAtMillis = System.currentTimeMillis(),
            appSettings = sanitizeAppSettings(settings, settings, validationBounds()),
            saveSensitiveClips = plusSnapshot.saveSensitiveClips,
            pinnedClips = pinnedTexts,
        )
    }

    private fun inspectZip(
        rawZip: ByteArray,
        uri: Uri,
        currentSettings: AppSettings?,
        bounds: BackupValidationBounds,
    ): BackupImportPreview {
        var jsonBytes: ByteArray? = null
        var hasValidSqlite = false
        var totalUncompressed = 0L

        ZipInputStream(rawZip.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    require(isSafeZipEntryName(entry.name)) { "Unsupported archive entry: ${entry.name}" }
                    val remaining = (MAX_BACKUP_ZIP_UNCOMPRESSED_BYTES - totalUncompressed).toInt().coerceAtLeast(0)
                    val entryBytes = readStreamBounded(zis, remaining)
                    totalUncompressed += entryBytes.size
                    if (entry.name == BACKUP_JSON_ENTRY) {
                        require(entryBytes.size <= MAX_BACKUP_JSON_BYTES) { "JSON entry exceeds limit" }
                        jsonBytes = entryBytes
                    } else if (entry.name == "thumbkey") {
                        require(hasSqliteMagicHeader(entryBytes)) { "Invalid SQLite database header" }
                        hasValidSqlite = true
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val json = jsonBytes
        if (json != null) {
            val payload = decodeBackupJson(json.decodeToString(), currentSettings, bounds)
            return BackupImportPreview(
                sourceKind = BackupSourceKind.PLUS_ZIP,
                appVersion = payload.appVersion,
                baseFieldCount = BACKUP_BASE_FIELD_COUNT,
                plusFieldCount = BACKUP_PLUS_FIELD_COUNT,
                keyModificationsBytes =
                    payload.appSettings.keyModifications
                        .encodeToByteArray()
                        .size,
                pinnedClipsCount = payload.pinnedClips.size,
                payload = payload,
                uri = uri,
            )
        }

        require(hasValidSqlite) { "Archive does not contain a valid Thumb-Key backup" }
        return BackupImportPreview(
            sourceKind = BackupSourceKind.LEGACY_ZIP,
            appVersion = "",
            baseFieldCount = BACKUP_BASE_FIELD_COUNT,
            plusFieldCount = 0,
            keyModificationsBytes = 0,
            pinnedClipsCount = 0,
            payload = null,
            uri = uri,
        )
    }

    private fun restoreLegacyZipDatabase(
        context: Context,
        uri: Uri,
    ) {
        val rawZip = readBoundedBytes(context, uri, MAX_BACKUP_ZIP_UNCOMPRESSED_BYTES)
        val extracted = LinkedHashMap<String, ByteArray>()
        var totalUncompressed = 0L

        ZipInputStream(rawZip.inputStream()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    require(isSafeZipEntryName(entry.name)) { "Unsupported archive entry: ${entry.name}" }
                    val remaining = (MAX_BACKUP_ZIP_UNCOMPRESSED_BYTES - totalUncompressed).toInt().coerceAtLeast(0)
                    val bytes = readStreamBounded(zis, remaining)
                    totalUncompressed += bytes.size
                    if (entry.name != BACKUP_JSON_ENTRY) {
                        extracted[entry.name] = bytes
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val dbBytes = extracted["thumbkey"] ?: error("Missing database file in backup")
        require(hasSqliteMagicHeader(dbBytes)) { "Invalid SQLite database header" }

        val db = AppDB.getDatabase(context)
        val dbPath = db.openHelper.readableDatabase.path ?: error("Database path unavailable")
        val dbDir = File(dbPath).parentFile ?: error("Database directory unavailable")
        db.close()

        listOf("thumbkey", "thumbkey-wal", "thumbkey-shm").forEach { name ->
            File(dbDir, name).delete()
        }
        extracted.forEach { (name, bytes) ->
            File(dbDir, name).writeBytes(bytes)
        }
    }

    private fun checkpointDatabase(dbHelper: SupportSQLiteOpenHelper) {
        val writable = dbHelper.writableDatabase
        writable.query("PRAGMA wal_checkpoint(FULL);").close()
        writable.query("PRAGMA wal_checkpoint(TRUNCATE);").close()
    }

    private fun writeFileToZip(
        zip: ZipOutputStream,
        entryName: String,
        file: File,
    ) {
        zip.putNextEntry(ZipEntry(entryName))
        file.inputStream().use { it.copyTo(zip) }
        zip.closeEntry()
    }

    private fun readBoundedBytes(
        context: Context,
        uri: Uri,
        maxBytes: Int,
    ): ByteArray {
        val input = context.contentResolver.openInputStream(uri) ?: error("Cannot open backup file")
        return input.use { readStreamBounded(it, maxBytes) }
    }

    private fun readStreamBounded(
        input: InputStream,
        maxBytes: Int,
    ): ByteArray {
        val buffer = ByteArray(8192)
        val out = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            total += read
            require(total <= maxBytes) { "Backup exceeds maximum allowed size" }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun isZipBytes(bytes: ByteArray): Boolean {
        if (bytes.size < zipMagic.size) return false
        for (i in zipMagic.indices) {
            if (bytes[i] != zipMagic[i]) return false
        }
        return true
    }
}
