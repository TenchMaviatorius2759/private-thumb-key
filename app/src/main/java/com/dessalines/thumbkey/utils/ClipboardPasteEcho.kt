package com.dessalines.thumbkey.utils

internal class ClipboardPasteEcho(
    private val windowMillis: Long = 1_000L,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private var text: String? = null
    private var at: Long = 0L

    fun note(text: String) {
        this.text = text
        at = now()
    }

    fun clear() {
        text = null
    }

    fun consumeIfEcho(text: String): Boolean {
        val noted = this.text ?: return false
        if (now() - at > windowMillis) {
            this.text = null
            return false
        }
        if (text != noted) return false
        this.text = null
        return true
    }
}
