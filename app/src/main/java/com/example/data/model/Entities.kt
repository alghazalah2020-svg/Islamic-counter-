package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "zikr_table")
data class Zikr(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val arabic: String,
    val urdu: String,
    val english: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val category: String = "General",
    val isCustom: Boolean = false
)

@Entity(tableName = "zikr_history")
data class ZikrHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val zikrId: Int,
    val zikrName: String,
    val countDone: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmark(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val surahName: String,
    val surahNameUrdu: String,
    val ayahNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)
