package com.dessalines.thumbkey.utils

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import com.dessalines.thumbkey.db.ClipboardRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

private const val LEGACY_EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"

class ThumbKeyClipboardManager(
    private val context: Context,
    private val clipboardRepository: ClipboardRepository,
) {
    private val systemClipboardManager =
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var isListening = false
    private var privateClip: String? = null

    private fun addToClipboardRepo(text: String) {
        scope.launch {
            clipboardRepository.addItem(text)
        }
    }

    private fun isSensitiveClip(description: ClipDescription?): Boolean {
        val extras = description?.extras ?: return false
        val key =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ClipDescription.EXTRA_IS_SENSITIVE
            } else {
                LEGACY_EXTRA_IS_SENSITIVE
            }
        return extras.getBoolean(key, false)
    }

    private val clipboardListener =
        ClipboardManager.OnPrimaryClipChangedListener {
            // A system change, including clearing it, ends the private paste path.
            forgetPrivateClip()
            val clip = systemClipboardManager.primaryClip
            if (clip == null || clip.itemCount == 0) return@OnPrimaryClipChangedListener
            if (isSensitiveClip(clip.description) && !PlusSettings.saveSensitiveClips(context)) {
                return@OnPrimaryClipChangedListener
            }
            // Keep explicit text only. Coercion can open another app's content URI.
            val text = clip.getItemAt(0).text ?: return@OnPrimaryClipChangedListener
            if (text.isNotBlank()) addToClipboardRepo(text.toString())
        }

    fun startListening() {
        if (!isListening) {
            systemClipboardManager.addPrimaryClipChangedListener(clipboardListener)
            isListening = true
        }
    }

    fun close() {
        if (isListening) {
            systemClipboardManager.removePrimaryClipChangedListener(clipboardListener)
            isListening = false
        }
        forgetPrivateClip()
        scope.cancel()
    }

    fun cleanUpHistory() {
        scope.launch {
            clipboardRepository.cleanUpHistory()
        }
    }

    fun addPrivateClip(
        text: String,
        sensitive: Boolean,
    ) {
        if (text.isEmpty()) return
        privateClip = text
        if (!sensitive || PlusSettings.saveSensitiveClips(context)) addToClipboardRepo(text)
    }

    fun forgetPrivateClip() {
        privateClip = null
    }

    fun getLastClip(): String? = privateClip
}
