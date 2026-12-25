package com.dessalines.thumbkey.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsBackupCodecTest {
    @Test
    fun roundTripPreservesBaseAndPlusParametersAndPinnedClips() {
        val defaults = buildDefaultAppSettings()
        val yaml = "ENThumbKey:\n  main:\n    key0_0:\n      center:\n        text: \"ñ\"\n"
        val modified =
            defaults.copy(
                theme = 2,
                themeColor = 6,
                position = 4,
                keyboardLayout = 2,
                keyboardLayouts = "0, 2",
                keyRadius = 42,
                keyPadding = 5,
                keyBorderWidth = 12,
                keyboardOpacity = 88,
                slideEnabled = 1,
                slideCursorMovementMode = 4,
                slideSensitivity = 18,
                keyModifications = yaml,
                clipboardHistoryEnabled = 1,
                clipboardMaxSize = 45,
                clipboardShowCharacterCount = 0,
                clipboardShowCopiedAt = 0,
                clipboardMoveToTopOnPaste = 1,
                usePrivateClipboard = 1,
                swipeTrailEnabled = 1,
            )
        val payload =
            BackupPayload(
                formatVersion = BACKUP_FORMAT_VERSION,
                appVersion = "6.1.1-plus",
                exportedAtMillis = 1_766_650_000_000L,
                appSettings = modified,
                saveSensitiveClips = true,
                pinnedClips = listOf("ул. Большая Никитская, 24", "design-review@thumbkey.plus"),
            )

        val encoded = encodeBackupJson(payload)
        val decoded = decodeBackupJson(encoded, defaults)

        assertEquals(BACKUP_FORMAT_VERSION, decoded.formatVersion)
        assertEquals("6.1.1-plus", decoded.appVersion)
        assertTrue(decoded.saveSensitiveClips)
        assertEquals(4, decoded.appSettings.slideCursorMovementMode)
        assertEquals(0, decoded.appSettings.clipboardShowCharacterCount)
        assertEquals(0, decoded.appSettings.clipboardShowCopiedAt)
        assertEquals(1, decoded.appSettings.clipboardMoveToTopOnPaste)
        assertEquals(yaml, decoded.appSettings.keyModifications)
        assertEquals(45, decoded.appSettings.clipboardMaxSize)
        assertEquals(88, decoded.appSettings.keyboardOpacity)
        assertEquals(listOf("ул. Большая Никитская, 24", "design-review@thumbkey.plus"), decoded.pinnedClips)
    }

    @Test
    fun sanitizeClampsOutOfRangeValuesAndResolvesConflicts() {
        val wild =
            buildDefaultAppSettings().copy(
                theme = 999,
                themeColor = -5,
                position = 99,
                slideEnabled = 1,
                slideHoldEnabled = 1,
                slideCursorMovementMode = 99,
                keyboardOpacity = 3,
                clipboardMaxSize = 5000,
                floatingXFraction = Float.NaN,
                floatingYFraction = 4.2f,
                keyboardLayouts = "-1, 99999",
                keyboardLayout = 99999,
            )
        val safe = sanitizeAppSettings(wild)

        assertEquals(2, safe.theme)
        assertEquals(0, safe.themeColor)
        assertEquals(4, safe.position)
        assertEquals(0, safe.slideHoldEnabled)
        assertEquals(4, safe.slideCursorMovementMode)
        assertEquals(MIN_KEYBOARD_OPACITY, safe.keyboardOpacity)
        assertEquals(MAX_CLIPBOARD_MAX_SIZE, safe.clipboardMaxSize)
        assertEquals(DEFAULT_FLOATING_X_FRACTION, safe.floatingXFraction, 0.001f)
        assertEquals(1f, safe.floatingYFraction, 0.001f)
        assertEquals(DEFAULT_KEYBOARD_LAYOUT, safe.keyboardLayout)
        assertEquals(DEFAULT_KEYBOARD_LAYOUT.toString(), safe.keyboardLayouts)
    }

    @Test
    fun zipEntrySafetyRejectsTraversalAndUnknownFiles() {
        assertTrue(isSafeZipEntryName("thumbkey"))
        assertTrue(isSafeZipEntryName("thumbkey-wal"))
        assertTrue(isSafeZipEntryName("thumbkey-shm"))
        assertTrue(isSafeZipEntryName(BACKUP_JSON_ENTRY))

        assertFalse(isSafeZipEntryName("../thumbkey"))
        assertFalse(isSafeZipEntryName("/etc/passwd"))
        assertFalse(isSafeZipEntryName("sub/thumbkey"))
        assertFalse(isSafeZipEntryName("sub\\thumbkey"))
        assertFalse(isSafeZipEntryName("malicious.so"))
        assertFalse(isSafeZipEntryName(""))
    }

    @Test
    fun sqliteHeaderValidationMatchesOfficialMagic() {
        val valid = "SQLite format 3\u0000extra-bytes".encodeToByteArray()
        val invalid = "NOT A SQLITE FILE".encodeToByteArray()
        assertTrue(hasSqliteMagicHeader(valid))
        assertFalse(hasSqliteMagicHeader(invalid))
        assertFalse(hasSqliteMagicHeader(ByteArray(4)))
    }
}
