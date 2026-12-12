package com.dessalines.thumbkey.db

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction

@Entity(tableName = "ClipboardItem")
data class ClipboardItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    @ColumnInfo(name = "text")
    val text: String,
    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "is_pinned", defaultValue = "0")
    val isPinned: Boolean = false,
)

@Dao
interface ClipboardItemDao {
    // Pinned first, then the newest copy. A paste keeps this order unless it refreshes the timestamp.
    @Query("SELECT * FROM ClipboardItem ORDER BY is_pinned DESC, timestamp DESC")
    fun getAllClipboardItems(): LiveData<List<ClipboardItem>>

    @Query("SELECT * FROM ClipboardItem WHERE id = :id")
    suspend fun getById(id: Int): ClipboardItem?

    @Insert
    suspend fun insert(item: ClipboardItem): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<ClipboardItem>)

    @Query("UPDATE ClipboardItem SET timestamp = :timestamp WHERE id = :id")
    suspend fun updateTimestamp(
        id: Int,
        timestamp: Long,
    )

    @Query("UPDATE ClipboardItem SET is_pinned = NOT is_pinned WHERE id = :id")
    suspend fun togglePin(id: Int)

    @Delete
    suspend fun delete(item: ClipboardItem)

    @Query("SELECT * FROM ClipboardItem WHERE is_pinned = 0 ORDER BY timestamp DESC")
    suspend fun getUnpinnedItems(): List<ClipboardItem>

    @Transaction
    suspend fun deleteAndGetItem(id: Int): List<ClipboardItem> {
        val item = getById(id) ?: return emptyList()
        delete(item)
        return listOf(item)
    }

    @Transaction
    suspend fun clearAndGetUnpinnedItems(): List<ClipboardItem> {
        val items = getUnpinnedItems()
        clearUnpinnedItems()
        return items
    }

    @Query("DELETE FROM ClipboardItem WHERE is_pinned = 0")
    suspend fun clearUnpinnedItems()

    @Query("DELETE FROM ClipboardItem")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM ClipboardItem WHERE is_pinned = 0")
    suspend fun getUnpinnedCount(): Int

    @Query(
        "DELETE FROM ClipboardItem WHERE id IN " +
            "(SELECT id FROM ClipboardItem WHERE is_pinned = 0 ORDER BY timestamp ASC LIMIT :count)",
    )
    suspend fun deleteOldestUnpinned(count: Int)

    @Query("DELETE FROM ClipboardItem WHERE is_pinned = 0 AND timestamp < :cutoffTime")
    suspend fun deleteOlderThan(cutoffTime: Long)

    @Query("SELECT * FROM ClipboardItem WHERE text = :text LIMIT 1")
    suspend fun findByText(text: String): ClipboardItem?
}

@Database(
    version = 1,
    entities = [ClipboardItem::class],
    exportSchema = true,
)
abstract class ClipboardDB : RoomDatabase() {
    abstract fun clipboardItemDao(): ClipboardItemDao

    companion object {
        @Volatile
        private var instance: ClipboardDB? = null

        fun getDatabase(context: Context): ClipboardDB =
            instance ?: synchronized(this) {
                val instance =
                    Room
                        .databaseBuilder(
                            context.applicationContext,
                            ClipboardDB::class.java,
                            "clipboard_db",
                        ).fallbackToDestructiveMigration(dropAllTables = true)
                        .build()
                Companion.instance = instance
                instance
            }
    }
}
