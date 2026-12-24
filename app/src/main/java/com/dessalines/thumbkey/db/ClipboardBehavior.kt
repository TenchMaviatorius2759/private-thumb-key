package com.dessalines.thumbkey.db

fun timestampAfterPaste(
    moveToTop: Boolean,
    now: Long,
): Long? = if (moveToTop) now else null

fun clipboardMetadataLine(vararg parts: String?): String? =
    parts
        .mapNotNull { part -> part?.takeIf { it.isNotBlank() } }
        .joinToString(" · ")
        .ifEmpty { null }
