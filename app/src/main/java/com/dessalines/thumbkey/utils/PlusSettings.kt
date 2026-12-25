package com.dessalines.thumbkey.utils

import android.content.Context
import android.content.SharedPreferences

data class PlusSettingsSnapshot(
    val saveSensitiveClips: Boolean = false,
)

object PlusSettings {
    private const val FILE = "thumbkey_plus_settings"
    private const val SAVE_SENSITIVE_CLIPS = "save_sensitive_clips"
    private const val BACKUP_INCLUDE_PINNED = "backup_include_pinned"

    private fun prefs(context: Context): SharedPreferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun saveSensitiveClips(context: Context): Boolean = prefs(context).getBoolean(SAVE_SENSITIVE_CLIPS, false)

    fun setSaveSensitiveClips(
        context: Context,
        enabled: Boolean,
    ) {
        prefs(context).edit().putBoolean(SAVE_SENSITIVE_CLIPS, enabled).apply()
    }

    fun backupIncludePinned(context: Context): Boolean = prefs(context).getBoolean(BACKUP_INCLUDE_PINNED, true)

    fun setBackupIncludePinned(
        context: Context,
        enabled: Boolean,
    ) {
        prefs(context).edit().putBoolean(BACKUP_INCLUDE_PINNED, enabled).apply()
    }

    fun snapshot(context: Context): PlusSettingsSnapshot =
        PlusSettingsSnapshot(
            saveSensitiveClips = saveSensitiveClips(context),
        )

    fun restore(
        context: Context,
        snapshot: PlusSettingsSnapshot,
    ) {
        prefs(context)
            .edit()
            .putBoolean(SAVE_SENSITIVE_CLIPS, snapshot.saveSensitiveClips)
            .apply()
    }

    fun resetAll(context: Context) {
        prefs(context)
            .edit()
            .putBoolean(SAVE_SENSITIVE_CLIPS, false)
            .apply()
    }
}
