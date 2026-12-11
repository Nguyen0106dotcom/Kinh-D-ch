package com.example.data

import com.example.model.CastingMethod
import com.example.model.Hexagram
import com.example.model.LineType
import com.example.model.Trigram
import java.util.Calendar
import kotlin.random.Random

data class CastComputationResult(
    val lines: List<LineType>,
    val primaryHexagram: Hexagram,
    val transformedHexagram: Hexagram,
    val mutualHexagram: Hexagram,
    val movingLineIndices: List<Int>,
    val method: CastingMethod,
    val summaryNote: String = ""
)

object HexagramRepository {

    val allHexagrams: List<Hexagram> by lazy {
        hexagrams1To16 + hexagrams17To32 + hexagrams33To48 + hexagrams49To64
    }

    private val byNumberMap: Map<Int, Hexagram> by lazy {
        allHexagrams.associateBy { it.number }
    }

    private val byTrigramsMap: Map<Pair<Trigram, Trigram>, Hexagram> by lazy {
        allHexagrams.associateBy { it.upperTrigram to it.lowerTrigram }
    }

    fun getByNumber(number: Int): Hexagram {
        return byNumberMap[number] ?: allHexagrams.first()
    }

    fun findByTrigrams(upper: Trigram, lower: Trigram): Hexagram {
        return byTrigramsMap[upper to lower] ?: allHexagrams.first()
    }

    /**
     * Computes Primary (Quẻ Chủ), Transformed (Quẻ Biến), and Mutual (Quẻ Hỗ) hexagrams
     * from 6 [LineType] entries ordered bottom (Hào Sơ = index 0) to top (Hào Thượng = index 5).
     */
    fun computeFromLines(
        lines: List<LineType>,
        method: CastingMethod,
        summaryNote: String = ""
    ): CastComputationResult {
        require(lines.size == 6) { "A hexagram must have exactly 6 lines." }

        val primaryBools = lines.map { it.isYang }
        val lowerPrimary = Trigram.fromLines(primaryBools[0], primaryBools[1], primaryBools[2])
        val upperPrimary = Trigram.fromLines(primaryBools[3], primaryBools[4], primaryBools[5])
        val primaryHex = findByTrigrams(upperPrimary, lowerPrimary)

        val transformedBools = lines.map { it.transformedIsYang }
        val lowerTransformed = Trigram.fromLines(transformedBools[0], transformedBools[1], transformedBools[2])
        val upperTransformed = Trigram.fromLines(transformedBools[3], transformedBools[4], transformedBools[5])
        val transformedHex = findByTrigrams(upperTransformed, lowerTransformed)

        // Quẻ Hỗ (Mutual Hexagram): Lower = lines 2,3,4 (idx 1,2,3); Upper = lines 3,4,5 (idx 2,3,4)
        val lowerMutual = Trigram.fromLines(primaryBools[1], primaryBools[2], primaryBools[3])
        val upperMutual = Trigram.fromLines(primaryBools[2], primaryBools[3], primaryBools[4])
        val mutualHex = findByTrigrams(upperMutual, lowerMutual)

        val movingIndices = lines.mapIndexedNotNull { idx, line ->
            if (line.isMoving) idx + 1 else null
        }

        return CastComputationResult(
            lines = lines,
            primaryHexagram = primaryHex,
            transformedHexagram = transformedHex,
            mutualHexagram = mutualHex,
            movingLineIndices = movingIndices,
            method = method,
            summaryNote = summaryNote
        )
    }

    /**
     * Simulates tossing 3 coins (2 = Âm/Ngửa, 3 = Dương/Sấp) -> sum in {6, 7, 8, 9}.
     * Returns pair of (3 coin faces: true=Dương(3), false=Âm(2)) and resulting [LineType].
     */
    fun tossThreeCoins(random: Random = Random): Pair<List<Boolean>, LineType> {
        val coins = List(3) { random.nextBoolean() } // true = Dương (3), false = Âm (2)
        val sum = coins.sumOf { if (it) 3 else 2 }
        return coins to LineType.fromNumeric(sum)
    }

    /**
     * Mai Hoa Dịch Số by current date & time (or user-provided numbers).
     */
    fun castMeiHuaByCurrentTime(calendar: Calendar = Calendar.getInstance()): CastComputationResult {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        // 12 Địa Chi hours: 23-01=Tý(1), 01-03=Sửu(2), ...
        val zhiHour = (((hour24 + 1) / 2) % 12) + 1

        val upperNum = ((year + month + day - 1).mod(8)) + 1
        val lowerNum = ((year + month + day + zhiHour - 1).mod(8)) + 1
        val movingLine = ((year + month + day + zhiHour - 1).mod(6)) + 1

        val zhiNames = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
        val note = "Mai Hoa theo giờ ${zhiNames[zhiHour - 1]} ngày $day/$month/$year · Động Hào $movingLine"
        return buildMeiHuaResult(upperNum, lowerNum, movingLine, note)
    }

    fun castMeiHuaByNumbers(firstNumber: Int, secondNumber: Int): CastComputationResult {
        val upperNum = ((firstNumber - 1).mod(8)) + 1
        val lowerNum = ((secondNumber - 1).mod(8)) + 1
        val movingLine = ((firstNumber + secondNumber - 1).mod(6)) + 1
        val note = "Mai Hoa theo hai số ($firstNumber, $secondNumber) · Động Hào $movingLine"
        return buildMeiHuaResult(upperNum, lowerNum, movingLine, note)
    }

    private fun buildMeiHuaResult(
        upperNum: Int,
        lowerNum: Int,
        movingLine: Int,
        note: String
    ): CastComputationResult {
        val upper = Trigram.fromXianTianNumber(upperNum)
        val lower = Trigram.fromXianTianNumber(lowerNum)
        val bools = lower.lines + upper.lines
        val lines = bools.mapIndexed { idx, isYang ->
            val isMoving = (idx + 1) == movingLine
            when {
                isYang && isMoving -> LineType.OLD_YANG
                isYang && !isMoving -> LineType.YOUNG_YANG
                !isYang && isMoving -> LineType.OLD_YIN
                else -> LineType.YOUNG_YIN
            }
        }
        return computeFromLines(lines, CastingMethod.MEI_HUA, note)
    }
}
