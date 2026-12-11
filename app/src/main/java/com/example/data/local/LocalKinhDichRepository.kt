package com.example.data.local

import com.example.model.CastingMethod
import com.example.model.DivinationReading
import com.example.model.HexagramBookmark
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalKinhDichRepository(private val dao: KinhDichDao) {

    fun observeReadings(): Flow<List<DivinationReading>> =
        dao.observeReadings().map { list -> list.map { it.toDomain() } }

    fun observeBookmarks(): Flow<List<HexagramBookmark>> =
        dao.observeBookmarks().map { list -> list.map { it.toDomain() } }

    suspend fun saveReading(
        question: String,
        method: CastingMethod,
        primaryHexagramNumber: Int,
        transformedHexagramNumber: Int,
        mutualHexagramNumber: Int,
        lines: List<Int>,
        movingLineIndices: List<Int>,
        notes: String
    ): Result<String> {
        return try {
            val now = System.currentTimeMillis()
            val cleanQuestion = question.trim().ifBlank { "Chiêm nghiệm tâm niệm" }.take(300)
            val cleanNotes = notes.trim().take(2000)
            require(primaryHexagramNumber in 1..64)
            require(transformedHexagramNumber in 1..64)
            require(mutualHexagramNumber in 1..64)
            require(lines.size == 6 && lines.all { it in 6..9 })

            val entity = DivinationReadingEntity(
                question = cleanQuestion,
                method = method.name,
                primaryHexagramNumber = primaryHexagramNumber,
                transformedHexagramNumber = transformedHexagramNumber,
                mutualHexagramNumber = mutualHexagramNumber,
                linesCsv = lines.joinToString(","),
                movingIndicesCsv = movingLineIndices.joinToString(","),
                notes = cleanNotes,
                createdAtMillis = now,
                updatedAtMillis = now
            )
            val newId = dao.insertReading(entity)
            Result.success(newId.toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateReading(
        readingId: String,
        question: String,
        notes: String
    ): Result<Unit> {
        return try {
            val numericId = readingId.toLongOrNull() ?: error("Mã quẻ không hợp lệ")
            val cleanQuestion = question.trim().ifBlank { "Chiêm nghiệm tâm niệm" }.take(300)
            val cleanNotes = notes.trim().take(2000)
            dao.updateReading(numericId, cleanQuestion, cleanNotes, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteReading(readingId: String): Result<Unit> {
        return try {
            val numericId = readingId.toLongOrNull() ?: error("Mã quẻ không hợp lệ")
            dao.deleteReadingById(numericId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertBookmark(
        hexagramNumber: Int,
        personalNote: String
    ): Result<Unit> {
        return try {
            require(hexagramNumber in 1..64)
            val now = System.currentTimeMillis()
            val existing = dao.getBookmark(hexagramNumber)
            val entity = HexagramBookmarkEntity(
                hexagramNumber = hexagramNumber,
                personalNote = personalNote.trim().take(1000),
                createdAtMillis = existing?.createdAtMillis ?: now,
                updatedAtMillis = now
            )
            dao.upsertBookmark(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeBookmark(hexagramNumber: Int): Result<Unit> {
        return try {
            dao.deleteBookmarkByNumber(hexagramNumber)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun DivinationReadingEntity.toDomain(): DivinationReading {
        val parsedLines = linesCsv.split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .takeIf { it.size == 6 }
            ?: listOf(7L, 7L, 7L, 7L, 7L, 7L)
        val parsedMoving = if (movingIndicesCsv.isBlank()) {
            emptyList()
        } else {
            movingIndicesCsv.split(",").mapNotNull { it.trim().toLongOrNull() }
        }
        return DivinationReading(
            id = id.toString(),
            question = question,
            method = method,
            primaryHexagramNumber = primaryHexagramNumber.toLong(),
            transformedHexagramNumber = transformedHexagramNumber.toLong(),
            mutualHexagramNumber = mutualHexagramNumber.toLong(),
            lines = parsedLines,
            movingLineIndices = parsedMoving,
            notes = notes,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )
    }

    private fun HexagramBookmarkEntity.toDomain(): HexagramBookmark {
        return HexagramBookmark(
            id = "hex_$hexagramNumber",
            hexagramNumber = hexagramNumber.toLong(),
            personalNote = personalNote,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )
    }
}
