package com.example.model

enum class CastingMethod(val label: String, val description: String) {
    THREE_COINS("Tung 3 Đồng Xu", "Phương pháp Lục Hào truyền thống, gieo 6 lần từ hào Sơ lên hào Thượng"),
    MEI_HUA("Mai Hoa Dịch Số", "Lập quẻ theo thời gian hoặc con số tự chọn"),
    QUICK_CAST("Gieo Nhanh", "Lập quẻ tức thì khi tâm niệm đã định");

    companion object {
        fun fromRaw(raw: String?): CastingMethod {
            return entries.firstOrNull { it.name == raw } ?: THREE_COINS
        }
    }
}

enum class LineType(
    val numericValue: Int,
    val isYang: Boolean,
    val isMoving: Boolean,
    val vietnameseName: String,
    val shortLabel: String
) {
    OLD_YIN(6, isYang = false, isMoving = true, vietnameseName = "Lão Âm (Hào Lục động)", shortLabel = "6 · Lão Âm"),
    YOUNG_YANG(7, isYang = true, isMoving = false, vietnameseName = "Thiếu Dương (Hào Cửu tĩnh)", shortLabel = "7 · Thiếu Dương"),
    YOUNG_YIN(8, isYang = false, isMoving = false, vietnameseName = "Thiếu Âm (Hào Lục tĩnh)", shortLabel = "8 · Thiếu Âm"),
    OLD_YANG(9, isYang = true, isMoving = true, vietnameseName = "Lão Dương (Hào Cửu động)", shortLabel = "9 · Lão Dương");

    val transformedIsYang: Boolean
        get() = if (isMoving) !isYang else isYang

    companion object {
        fun fromNumeric(value: Int): LineType {
            return entries.firstOrNull { it.numericValue == value } ?: YOUNG_YANG
        }
    }
}

data class DivinationReading(
    val id: String = "",
    val question: String = "",
    val method: String = CastingMethod.THREE_COINS.name,
    val primaryHexagramNumber: Long = 1L,
    val transformedHexagramNumber: Long = 1L,
    val mutualHexagramNumber: Long = 1L,
    val lines: List<Long> = listOf(7L, 7L, 7L, 7L, 7L, 7L),
    val movingLineIndices: List<Long> = emptyList(),
    val notes: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class HexagramBookmark(
    val id: String = "",
    val hexagramNumber: Long = 1L,
    val personalNote: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
