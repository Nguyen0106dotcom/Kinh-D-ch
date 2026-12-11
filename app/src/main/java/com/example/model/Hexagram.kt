package com.example.model

data class Hexagram(
    val number: Int,
    val hanViet: String,
    val vietnameseTitle: String,
    val hanNom: String,
    val unicodeSymbol: String,
    val upperTrigram: Trigram,
    val lowerTrigram: Trigram,
    val palace: String,
    val judgement: String,
    val imageText: String,
    val overview: String,
    val careerAdvice: String,
    val wealthAdvice: String,
    val loveAdvice: String,
    val healthAdvice: String,
    val lineMeanings: List<String>
) {
    /** Six lines from bottom (Hào Sơ, index 0) to top (Hào Thượng, index 5): true = Dương, false = Âm */
    val lines: List<Boolean>
        get() = lowerTrigram.lines + upperTrigram.lines

    val elementPairLabel: String
        get() = "${upperTrigram.natureSymbol} trên · ${lowerTrigram.natureSymbol} dưới"
}
