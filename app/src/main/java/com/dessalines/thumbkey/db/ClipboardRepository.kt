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

    suspend fun addItem(
        text: String,
        isSensitive: Boolean = false,
    ) {
        database.withTransaction {
            val settings = clipboardSettings() ?: return@withTransaction
            if (!settings.clipboardHistoryEnabled.toBool()) return@withTransaction
            clearExpired(settings)
            val existing = clipboardItemDao.findByText(text)
            if (existing == null) {
                clipboardItemDao.insert(ClipboardItem(text = text, isSensitive = isSensitive))
                enforceSizeLimit(settings)
            } else {
                updateTimestampToNow(existing)
                if (isSensitive && !existing.isSensitive) {
                    clipboardItemDao.setSensitive(existing.id, true)
                }
            }
        }
    }

    suspend fun addTemplate(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        database.withTransaction {
            val settings = clipboardSettings() ?: return@withTransaction
            if (!settings.clipboardHistoryEnabled.toBool()) return@withTransaction
            val existing = clipboardItemDao.findByText(cleaned)
            if (existing == null) {
                clipboardItemDao.insert(ClipboardItem(text = cleaned, isPinned = true))
            } else {
                clipboardItemDao.updateTimestamp(existing.id, System.currentTimeMillis())
                if (!existing.isPinned) {
                    clipboardItemDao.setPinned(listOf(existing.id), true)
                }
            }
        }
    }

    suspend fun updateItemText(
        id: Int,
        newText: String,
    ) {
        val cleaned = newText.trim()
        if (cleaned.isEmpty()) return
        database.withTransaction {
            val current = clipboardItemDao.getById(id) ?: return@withTransaction
            if (current.text == cleaned) return@withTransaction
            val duplicate = clipboardItemDao.findByText(cleaned)
            if (duplicate != null && duplicate.id != id) {
                if (current.isPinned && !duplicate.isPinned) {
                    clipboardItemDao.setPinned(listOf(duplicate.id), true)
                }
                if (current.isSensitive && !duplicate.isSensitive) {
                    clipboardItemDao.setSensitive(duplicate.id, true)
                }
                clipboardItemDao.updateTimestamp(duplicate.id, System.currentTimeMillis())
                clipboardItemDao.delete(current)
            } else {
                clipboardItemDao.updateText(id, cleaned)
            }
        }
    }

    suspend fun onPasted(item: ClipboardItem) {
        val settings = clipboardSettings() ?: return
        val timestamp =
            timestampAfterPaste(
                settings.clipboardMoveToTopOnPaste.toBool(),
                System.currentTimeMillis(),
            ) ?: return
        clipboardItemDao.updateTimestamp(item.id, timestamp)
    }

    suspend fun updateTimestampToNow(item: ClipboardItem) {
        clipboardItemDao.updateTimestamp(item.id, System.currentTimeMillis())
    }

    suspend fun togglePin(item: ClipboardItem) {
        clipboardItemDao.togglePin(item.id)
    }

    suspend fun setPinned(
        ids: List<Int>,
        pinned: Boolean,
    ) {
        if (ids.isEmpty()) return
        clipboardItemDao.setPinned(ids, pinned)
    }

    suspend fun toggleSensitive(item: ClipboardItem) {
        clipboardItemDao.setSensitive(item.id, !item.isSensitive)
    }

    suspend fun deleteItem(item: ClipboardItem): List<ClipboardItem> = clipboardItemDao.deleteAndGetItem(item.id)

    suspend fun deleteItems(ids: List<Int>): List<ClipboardItem> = clipboardItemDao.deleteAndGetItems(ids)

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

    suspend fun getExportablePinnedItems(): List<ClipboardItem> = clipboardItemDao.getExportablePinnedItems()

    suspend fun importPinnedTemplates(texts: List<String>): Int {
        if (texts.isEmpty()) return 0
        var imported = 0
        database.withTransaction {
            val existingNow = System.currentTimeMillis()
            texts
                .asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.length <= MAX_PINNED_ITEM_CHARS }
                .distinct()
                .take(MAX_PINNED_IMPORT_COUNT)
                .forEachIndexed { index, text ->
                    val existing = clipboardItemDao.findByText(text)
                    if (existing == null) {
                        clipboardItemDao.insert(
                            ClipboardItem(
                                text = text,
                                timestamp = existingNow - index,
                                isPinned = true,
                                isSensitive = false,
                            ),
                        )
                        imported++
                    } else if (!existing.isPinned && !existing.isSensitive) {
                        clipboardItemDao.setPinned(listOf(existing.id), true)
                        imported++
                    }
                }
        }
        return imported
    }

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
