package com.dessalines.thumbkey.utils

import android.content.Context
import android.content.SharedPreferences

object PlusSettings {
    private const val FILE = "thumbkey_plus_settings"
    private const val SAVE_SENSITIVE_CLIPS = "save_sensitive_clips"

    private fun prefs(context: Context): SharedPreferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun saveSensitiveClips(context: Context): Boolean = prefs(context).getBoolean(SAVE_SENSITIVE_CLIPS, false)

    fun setSaveSensitiveClips(
        context: Context,
        enabled: Boolean,
    ) {
        prefs(context).edit().putBoolean(SAVE_SENSITIVE_CLIPS, enabled).apply()
    }
}
