package com.dessalines.thumbkey.db

/**
 * The timestamp to store after a paste, or null to leave the entry's time and place alone.
 * Pins stay ahead of other clips: refreshing the time only moves the entry within that order.
 */
fun timestampAfterPaste(
    moveToTop: Boolean,
    now: Long,
): Long? = if (moveToTop) now else null

/**
 * The metadata line under a clip. Parts that are hidden or blank are left out,
 * so a single value has no separator and an empty line is not drawn.
 */
fun clipboardMetadataLine(vararg parts: String?): String? =
    parts
        .mapNotNull { part -> part?.takeIf { it.isNotBlank() } }
        .joinToString(" · ")
        .ifEmpty { null }
