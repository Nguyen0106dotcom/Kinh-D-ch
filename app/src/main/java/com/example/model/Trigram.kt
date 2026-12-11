package com.example.model

enum class WuXing(val vietnamese: String, val nature: String) {
    KIM("Kim", "Cứng rắn, thu liễm, quyết đoán"),
    MOC("Mộc", "Sinh trưởng, vươn lên, nhân ái"),
    THUY("Thủy", "Linh hoạt, trí tuệ, uyển chuyển"),
    HOA("Hỏa", "Sáng suốt, nhiệt huyết, lễ nghĩa"),
    THO("Thổ", "Ổn định, bao dung, trung tín")
}

/**
 * Bát Quái (Eight Trigrams).
 * [lines] ordered from bottom (Hào 1) to top (Hào 3): true = Dương (—), false = Âm (- -).
 * [xianTianNumber] follows Tiên Thiên Bát Quái (1=Càn .. 8=Khôn).
 */
enum class Trigram(
    val xianTianNumber: Int,
    val vietnameseName: String,
    val hanNom: String,
    val symbol: String,
    val natureSymbol: String,
    val attribute: String,
    val wuXing: WuXing,
    val familyRole: String,
    val houTianDirection: String,
    val xianTianDirection: String,
    val lines: List<Boolean>,
    val description: String
) {
    CAN(
        xianTianNumber = 1,
        vietnameseName = "Càn",
        hanNom = "乾",
        symbol = "☰",
        natureSymbol = "Trời (Thiên)",
        attribute = "Kiện (Mạnh mẽ, sáng tạo)",
        wuXing = WuXing.KIM,
        familyRole = "Cha",
        houTianDirection = "Tây Bắc",
        xianTianDirection = "Nam",
        lines = listOf(true, true, true),
        description = "Càn tượng trưng cho Trời, ba hào thuần Dương. Biểu hiện cho sức mạnh bền bỉ, chí tiến thủ không ngừng, sự chính trực và năng lực lãnh đạo."
    ),
    DOAI(
        xianTianNumber = 2,
        vietnameseName = "Đoài",
        hanNom = "兌",
        symbol = "☱",
        natureSymbol = "Đầm (Trạch)",
        attribute = "Duyệt (Hòa悦, vui vẻ)",
        wuXing = WuXing.KIM,
        familyRole = "Con gái út",
        houTianDirection = "Tây",
        xianTianDirection = "Đông Nam",
        lines = listOf(true, true, false),
        description = "Đoài tượng trưng cho Đầm hồ, ngoài Âm mềm mại trong Dương cương kiện. Biểu hiện cho lời nói khéo léo, niềm vui lan tỏa và sự giao tiếp hài hòa."
    ),
    LY(
        xianTianNumber = 3,
        vietnameseName = "Ly",
        hanNom = "離",
        symbol = "☲",
        natureSymbol = "Lửa (Hỏa)",
        attribute = "Lệ (Sáng suốt, bám tựa)",
        wuXing = WuXing.HOA,
        familyRole = "Con gái thứ",
        houTianDirection = "Nam",
        xianTianDirection = "Đông",
        lines = listOf(true, false, true),
        description = "Ly tượng trưng cho Lửa và Mặt Trời, ngoài sáng tỏ trong hư không. Biểu hiện cho trí tuệ minh mẫn, văn minh, nhiệt huyết và sự nương tựa đúng đắn."
    ),
    CHAN(
        xianTianNumber = 4,
        vietnameseName = "Chấn",
        hanNom = "震",
        symbol = "☳",
        natureSymbol = "Sấm (Lôi)",
        attribute = "Động (Khởi phát, chấn động)",
        wuXing = WuXing.MOC,
        familyRole = "Con trai cả",
        houTianDirection = "Đông",
        xianTianDirection = "Đông Bắc",
        lines = listOf(true, false, false),
        description = "Chấn tượng trưng cho Sấm mùa xuân, một hào Dương khởi động dưới hai hào Âm. Biểu hiện cho sự thức tỉnh, khởi đầu mạnh mẽ và hành động dứt khoát."
    ),
    TON(
        xianTianNumber = 5,
        vietnameseName = "Tốn",
        hanNom = "巽",
        symbol = "☴",
        natureSymbol = "Gió (Phong)",
        attribute = "Nhập (Thấm nhuần, thuận theo)",
        wuXing = WuXing.MOC,
        familyRole = "Con gái cả",
        houTianDirection = "Đông Nam",
        xianTianDirection = "Tây Nam",
        lines = listOf(false, true, true),
        description = "Tốn tượng trưng cho Gió và Cây cối, một hào Âm thuận nhập dưới hai hào Dương. Biểu hiện cho sự mềm mỏng nhưng bền bỉ, thấm sâu và lan tỏa nhẹ nhàng."
    ),
    KHAM(
        xianTianNumber = 6,
        vietnameseName = "Khảm",
        hanNom = "坎",
        symbol = "☵",
        natureSymbol = "Nước (Thủy)",
        attribute = "Hãm (Hiểm trở, sâu thẳm)",
        wuXing = WuXing.THUY,
        familyRole = "Con trai thứ",
        houTianDirection = "Bắc",
        xianTianDirection = "Tây",
        lines = listOf(false, true, false),
        description = "Khảm tượng trưng cho Nước và Vực sâu, hào Dương vững vàng ở giữa hai hào Âm. Biểu hiện cho bản lĩnh kiên định vượt hiểm nguy và trí tuệ thâm trầm."
    ),
    CAN_MOUNTAIN(
        xianTianNumber = 7,
        vietnameseName = "Cấn",
        hanNom = "艮",
        symbol = "☶",
        natureSymbol = "Núi (Sơn)",
        attribute = "Chỉ (Dừng lại, tĩnh tại)",
        wuXing = WuXing.THO,
        familyRole = "Con trai út",
        houTianDirection = "Đông Bắc",
        xianTianDirection = "Tây Bắc",
        lines = listOf(false, false, true),
        description = "Cấn tượng trưng cho Núi cao, một hào Dương vững chãi ở trên cùng. Biểu hiện cho biết dừng đúng lúc, sự điềm tĩnh, nội tâm vững vàng và suy tư sâu sắc."
    ),
    KHON(
        xianTianNumber = 8,
        vietnameseName = "Khôn",
        hanNom = "坤",
        symbol = "☷",
        natureSymbol = "Đất (Địa)",
        attribute = "Thuận (Nhu thuận, bao dung)",
        wuXing = WuXing.THO,
        familyRole = "Mẹ",
        houTianDirection = "Tây Nam",
        xianTianDirection = "Bắc",
        lines = listOf(false, false, false),
        description = "Khôn tượng trưng cho Đất mẹ, ba hào thuần Âm. Biểu hiện cho đức nhu thuận, lòng bao dung dưỡng dục muôn loài và sức nâng đỡ bền vững."
    );

    companion object {
        fun fromXianTianNumber(num: Int): Trigram {
            val normalized = ((num - 1).mod(8)) + 1
            return entries.first { it.xianTianNumber == normalized }
        }

        fun fromLines(bottom: Boolean, middle: Boolean, top: Boolean): Trigram {
            return entries.first {
                it.lines[0] == bottom && it.lines[1] == middle && it.lines[2] == top
            }
        }
    }
}
