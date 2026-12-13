package com.mmlab.sudofun.domain.model // حزمة النماذج

import kotlinx.serialization.Serializable // التحويل إلى JSON

/** أنماط اللعب. */
@Serializable
enum class Variant(val grid: Grid) {
    CLASSIC(Grid.CLASSIC), // كلاسيكي 9×9
    KIDS4(Grid.KIDS4), // أطفال 4×4
    KIDS6(Grid.KIDS6), // أطفال 6×6
    DIAGONAL(Grid.DIAGONAL), // قطري X
    KILLER(Grid.CLASSIC); // Killer: أقفاص بمجاميع

    /** هل هو نمط أطفال؟ */
    val isKids: Boolean get() = this == KIDS4 || this == KIDS6 // الفحص
    /** المستويات المتاحة لهذا النمط (الأطفال بلا مستويات: مستوى واحد داخلي). */
    val levels: List<Level> get() = when (this) { // حسب النمط
        CLASSIC -> Level.entries // الستة
        KIDS4, KIDS6 -> listOf(Level.EASY) // مستوى داخلي واحد
        DIAGONAL, KILLER -> listOf(Level.EASY, Level.MEDIUM, Level.HARD) // ثلاثة
    }
}

/**
 * مستويات الصعوبة. تُقاس بأصعب تقنية يحتاجها الحل المنطقي (tier)، لا بعدد الخلايا الفارغة.
 * @param tier درجة أصعب تقنية مسموحة/مطلوبة في الكلاسيكي.
 */
@Serializable
enum class Level(val tier: Int) {
    EASY(1), MEDIUM(2), HARD(3), EXPERT(4), MASTER(5), EXTREME(6); // من 1 إلى 6
}

/** قفص Killer: خلايا متصلة لا يتكرر فيها رقم، ومجموعها معروف. */
@Serializable
data class Cage(val cells: List<Int>, val sum: Int) // الخلايا والمجموع

/** مصدر اللغز (للتقدم والإحصاءات). */
@Serializable
enum class Source { ENDLESS, ARCHIVE, DAILY, LESSON } // لا نهائي، أرشيف، يومي، درس

/**
 * لغز كامل: الأرقام المعطاة (0 = فارغة) والحل الوحيد والأقفاص (لـ Killer) والمستوى.
 * @param id معرّف ثابت (مثل "archive-HARD-17" أو "daily-2026-12-13").
 */
@Serializable
data class Puzzle(
    val id: String, // المعرّف
    val variant: Variant, // النمط
    val level: Level, // المستوى
    val givens: List<Int>, // المعطى
    val solution: List<Int>, // الحل
    val cages: List<Cage> = emptyList(), // الأقفاص
    val source: Source = Source.ENDLESS, // المصدر
) {
    /** الشبكة. */
    val grid: Grid get() = variant.grid // من النمط
    /** عدد الخلايا الفارغة في البداية. */
    val emptyCount: Int get() = givens.count { it == 0 } // العد
}

/** يحوّل نص أرقام ("530070000...") إلى قائمة (النقطة أو 0 = فارغ). */
fun parseDigits(s: String): List<Int> = s.map { ch -> if (ch == '.' || ch == '0') 0 else ch.digitToInt() } // التحويل

/** يحوّل القائمة إلى نص أرقام. */
fun List<Int>.toDigitString(): String = joinToString("") { it.toString() } // التحويل
