package com.dessalines.thumbkey.db

import androidx.lifecycle.LiveData
import androidx.room.withTransaction
import com.dessalines.thumbkey.utils.toBool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClipboardRepository(
    private val database: ClipboardDB,
    private val appSettingsDao: AppSettingsDao,
) {
    private val clipboardItemDao = database.clipboardItemDao()
    val allClipboardItems: LiveData<List<ClipboardItem>> = clipboardItemDao.getAllClipboardItems()

    suspend fun addItem(text: String) {
        database.withTransaction {
            val settings = clipboardSettings() ?: return@withTransaction
            if (!settings.clipboardHistoryEnabled.toBool()) return@withTransaction
            clearExpired(settings)
            val existing = clipboardItemDao.findByText(text)
            if (existing == null) {
                clipboardItemDao.insert(ClipboardItem(text = text))
                enforceSizeLimit(settings)
            } else {
                // Copied again, so this becomes the newest entry. A paste does not come through here.
                updateTimestampToNow(existing)
            }
        }
    }

    /**
     * A paste writes into the field and does not copy again.
     * The entry stays where it is unless the setting refreshes its timestamp,
     * which the history order (`is_pinned DESC, timestamp DESC`) then brings forward.
     */
    suspend fun onPasted(item: ClipboardItem) {
        val settings = clipboardSettings() ?: return
        val timestamp =
            timestampAfterPaste(
                settings.clipboardMoveToTopOnPaste.toBool(),
                System.currentTimeMillis(),
            ) ?: return
        clipboardItemDao.updateTimestamp(item.id, timestamp)
    }

    /** Updates recency without writing an older snapshot of the entry's pin state. */
    suspend fun updateTimestampToNow(item: ClipboardItem) {
        clipboardItemDao.updateTimestamp(item.id, System.currentTimeMillis())
    }

    suspend fun togglePin(item: ClipboardItem) {
        clipboardItemDao.togglePin(item.id)
    }

    suspend fun deleteItem(item: ClipboardItem): List<ClipboardItem> = clipboardItemDao.deleteAndGetItem(item.id)

    /** Restores deleted entries unless their text was copied again or history was disabled. */
    suspend fun restoreItems(items: List<ClipboardItem>) {
        database.withTransaction {
            val settings = clipboardSettings() ?: return@withTransaction
            if (!settings.clipboardHistoryEnabled.toBool()) return@withTransaction
            val toRestore = items.filter { clipboardItemDao.findByText(it.text) == null }
            if (toRestore.isNotEmpty()) clipboardItemDao.insertAll(toRestore)
            clearExpired(settings)
            enforceSizeLimit(settings)
        }
    }

    suspend fun clearUnpinned(): List<ClipboardItem> = clipboardItemDao.clearAndGetUnpinnedItems()

    suspend fun cleanUpHistory() {
        database.withTransaction {
            val settings = clipboardSettings() ?: return@withTransaction
            if (settings.clipboardHistoryEnabled.toBool()) {
                clearExpired(settings)
                enforceSizeLimit(settings)
            } else {
                clipboardItemDao.clearAll()
            }
        }
    }

    private suspend fun clipboardSettings(): AppSettings? = withContext(Dispatchers.IO) { appSettingsDao.getSettingsSync() }

    private suspend fun clearExpired(settings: AppSettings) {
        if (!settings.clipboardAutoCleanupEnabled.toBool()) return
        val cutoffTime = System.currentTimeMillis() - (settings.clipboardCleanupAfterMinutes * 60_000L)
        clipboardItemDao.deleteOlderThan(cutoffTime)
    }

    private suspend fun enforceSizeLimit(settings: AppSettings) {
        if (!settings.clipboardSizeLimitEnabled.toBool()) return
        val excess = clipboardItemDao.getUnpinnedCount() - settings.clipboardMaxSize
        if (excess > 0) clipboardItemDao.deleteOldestUnpinned(excess)
    }
}
