package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "divination_readings")
data class DivinationReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val question: String,
    val method: String,
    val primaryHexagramNumber: Int,
    val transformedHexagramNumber: Int,
    val mutualHexagramNumber: Int,
    val linesCsv: String,
    val movingIndicesCsv: String,
    val notes: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "hexagram_bookmarks")
data class HexagramBookmarkEntity(
    @PrimaryKey val hexagramNumber: Int,
    val personalNote: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
