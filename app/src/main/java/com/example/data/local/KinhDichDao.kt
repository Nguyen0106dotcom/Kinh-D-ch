package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KinhDichDao {
    @Query("SELECT * FROM divination_readings ORDER BY createdAtMillis DESC")
    fun observeReadings(): Flow<List<DivinationReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReading(reading: DivinationReadingEntity): Long

    @Query("UPDATE divination_readings SET question = :question, notes = :notes, updatedAtMillis = :updatedAtMillis WHERE id = :id")
    suspend fun updateReading(id: Long, question: String, notes: String, updatedAtMillis: Long)

    @Query("DELETE FROM divination_readings WHERE id = :id")
    suspend fun deleteReadingById(id: Long)

    @Query("SELECT * FROM hexagram_bookmarks ORDER BY updatedAtMillis DESC")
    fun observeBookmarks(): Flow<List<HexagramBookmarkEntity>>

    @Query("SELECT * FROM hexagram_bookmarks WHERE hexagramNumber = :hexagramNumber LIMIT 1")
    suspend fun getBookmark(hexagramNumber: Int): HexagramBookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: HexagramBookmarkEntity)

    @Query("DELETE FROM hexagram_bookmarks WHERE hexagramNumber = :hexagramNumber")
    suspend fun deleteBookmarkByNumber(hexagramNumber: Int)
}
