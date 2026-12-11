package com.example

import com.example.data.HexagramRepository
import com.example.model.CastingMethod
import com.example.model.LineType
import com.example.model.Trigram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HexagramRepositoryTest {

    @Test
    fun all64Hexagrams_haveUniqueNumbersAndUniqueTrigramPairs() {
        val all = HexagramRepository.allHexagrams
        assertEquals(64, all.size)

        val numbers = all.map { it.number }.toSet()
        assertEquals((1..64).toSet(), numbers)

        val pairs = all.map { it.upperTrigram to it.lowerTrigram }.toSet()
        assertEquals(64, pairs.size)

        all.forEach { hex ->
            assertEquals(6, hex.lineMeanings.size)
            assertEquals(6, hex.lines.size)
            assertEquals(hex.number, HexagramRepository.findByTrigrams(hex.upperTrigram, hex.lowerTrigram).number)
        }
    }

    @Test
    fun computeFromLines_calculatesPrimaryTransformedAndMutualAccurately() {
        // Hexagram 1 (Càn) with Hào 1 moving (9 = Old Yang) -> transforms into Hexagram 44 (Thiên Phong Cấu)
        val lines = listOf(
            LineType.OLD_YANG,
            LineType.YOUNG_YANG,
            LineType.YOUNG_YANG,
            LineType.YOUNG_YANG,
            LineType.YOUNG_YANG,
            LineType.YOUNG_YANG
        )
        val result = HexagramRepository.computeFromLines(lines, CastingMethod.THREE_COINS)
        assertEquals(1, result.primaryHexagram.number)
        assertEquals(44, result.transformedHexagram.number)
        assertEquals(1, result.mutualHexagram.number)
        assertEquals(listOf(1), result.movingLineIndices)
    }

    @Test
    fun meiHuaByNumbers_producesValidHexagramsAndSingleMovingLine() {
        val result = HexagramRepository.castMeiHuaByNumbers(1, 8)
        // Upper 1 = Càn, Lower 8 = Khôn -> Hexagram 12 (Thiên Địa Bĩ)
        // Moving line = (1 + 8 - 1) % 6 + 1 = 3
        assertEquals(12, result.primaryHexagram.number)
        assertEquals(listOf(3), result.movingLineIndices)
        assertTrue(result.mutualHexagram.number in 1..64)
        assertTrue(result.transformedHexagram.number in 1..64)
        assertEquals(Trigram.CAN, result.primaryHexagram.upperTrigram)
        assertEquals(Trigram.KHON, result.primaryHexagram.lowerTrigram)
    }
}
