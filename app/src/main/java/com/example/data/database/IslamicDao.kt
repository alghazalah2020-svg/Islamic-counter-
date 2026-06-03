package com.example.data.database

import androidx.room.*
import com.example.data.model.QuranBookmark
import com.example.data.model.Zikr
import com.example.data.model.ZikrHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface IslamicDao {

    // --- Zikr (Azkar) Queries ---
    @Query("SELECT * FROM zikr_table ORDER BY id ASC")
    fun getAllZikrs(): Flow<List<Zikr>>

    @Query("SELECT * FROM zikr_table WHERE category = :category ORDER BY id ASC")
    fun getZikrsByCategory(category: String): Flow<List<Zikr>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZikr(zikr: Zikr): Long

    @Update
    suspend fun updateZikr(zikr: Zikr)

    @Query("UPDATE zikr_table SET currentCount = :count WHERE id = :id")
    suspend fun updateZikrCount(id: Int, count: Int)

    @Delete
    suspend fun deleteZikr(zikr: Zikr)

    @Query("UPDATE zikr_table SET currentCount = 0")
    suspend fun resetAllCounts()

    // --- Zikr History Queries ---
    @Query("SELECT * FROM zikr_history ORDER BY timestamp DESC")
    fun getZikrHistory(): Flow<List<ZikrHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: ZikrHistory)

    @Query("DELETE FROM zikr_history")
    suspend fun clearHistory()

    // --- Quran Bookmarks Queries ---
    @Query("SELECT * FROM quran_bookmarks ORDER BY timestamp DESC")
    fun getBookmarks(): Flow<List<QuranBookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmark)

    @Query("DELETE FROM quran_bookmarks WHERE surahNumber = :surahNum AND ayahNumber = :ayahNum")
    suspend fun deleteBookmark(surahNum: Int, ayahNum: Int)

    @Query("SELECT * FROM quran_bookmarks ORDER BY timestamp DESC LIMIT 1")
    fun getLatestBookmark(): Flow<QuranBookmark?>
}
