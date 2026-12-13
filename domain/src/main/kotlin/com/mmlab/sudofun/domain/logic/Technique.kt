package com.mmlab.sudofun.domain.logic // حزمة الحل المنطقي

import kotlinx.serialization.Serializable // JSON

/**
 * تقنيات الحل المنطقي مرتبة بالصعوبة. الدرجة (tier) تحدد المستوى:
 * 1 سهل، 2 متوسط، 3 صعب، 4 خبير، 5 محترف، 6 أقصى.
 * @param tier الدرجة. @param lesson مفتاح الدرس المرتبط (أو null إن لم يكن له درس).
 */
@Serializable
enum class Technique(val tier: Int, val lesson: String?) {
    FULL_HOUSE(1, "full_house"), // الخانة الأخيرة في البيت
    HIDDEN_SINGLE(1, "hidden_single"), // الرقم له مكان واحد في البيت
    CAGE_COMBINATION(1, "cage_combination"), // تركيبات القفص (Killer)
    NAKED_SINGLE(2, "naked_single"), // الخلية لها مرشح واحد
    POINTING(3, "pointing"), // الإشارة: الرقم في المربع محصور في خط واحد
    CLAIMING(3, "claiming"), // الادعاء: الرقم في الخط محصور في مربع واحد
    NAKED_PAIR(3, "naked_pair"), // الزوج المكشوف
    HIDDEN_PAIR(3, "hidden_pair"), // الزوج المخفي
    INNIES_OUTIES(3, "innies_outies"), // قاعدة الـ45 (Killer)
    NAKED_TRIPLE(4, "naked_triple"), // الثلاثي المكشوف
    HIDDEN_TRIPLE(4, "hidden_triple"), // الثلاثي المخفي
    X_WING(4, "x_wing"), // X-Wing
    TURBOT_FISH(4, "turbot_fish"), // رابطان قويان (ناطحة السحاب والطائرة الورقية)
    SWORDFISH(5, "swordfish"), // Swordfish
    XY_WING(5, "xy_wing"), // XY-Wing
    XYZ_WING(5, "xyz_wing"), // XYZ-Wing
    NAKED_QUAD(5, "naked_quad"), // الرباعي المكشوف
    HIDDEN_QUAD(5, "hidden_quad"), // الرباعي المخفي
    JELLYFISH(6, "jellyfish"), // Jellyfish
    SIMPLE_COLORING(6, "simple_coloring"), // التلوين البسيط
    XY_CHAIN(6, "xy_chain"), // سلسلة XY
}

/** وضع رقم أو حذف مرشح في خلية. */
@Serializable
data class CellDigit(val cell: Int, val digit: Int) // الخلية والرقم

/**
 * خطوة حل منطقية واحدة: ما تضعه وما تحذفه، والخلايا والبيوت التي تشرحها (للتلميح والتظليل).
 * @param pattern خلايا النمط (تُظلَّل في التلميح). @param houses البيوت المعنية. @param digits الأرقام المعنية.
 */
@Serializable
data class Step(
    val technique: Technique, // التقنية
    val placements: List<CellDigit> = emptyList(), // ما يوضع
    val eliminations: List<CellDigit> = emptyList(), // ما يُحذف من المرشحين
    val pattern: List<Int> = emptyList(), // خلايا النمط
    val houses: List<Int> = emptyList(), // البيوت
    val digits: List<Int> = emptyList(), // الأرقام
)
