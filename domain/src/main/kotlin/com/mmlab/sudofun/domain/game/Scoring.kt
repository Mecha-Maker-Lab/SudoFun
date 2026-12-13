package com.mmlab.sudofun.domain.game // حزمة اللعب

import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط

/**
 * حساب النقاط (موثّق في شاشة "طريقة اللعب"):
 * النقاط = الأساس + مكافأة الوقت − 150 × الأخطاء − 250 × التلميحات، ولا تقل عن 100.
 * مكافأة الوقت = 2 × (الوقت المرجعي − الثواني المستغرقة)، ولا تقل عن صفر.
 */
object Scoring {
    /** الأساس حسب النمط والمستوى. */
    fun base(variant: Variant, level: Level): Int = when (variant) { // الأساس
        Variant.CLASSIC -> listOf(1000, 1500, 2000, 3000, 4000, 5000)[level.ordinal] // الكلاسيكي
        Variant.KIDS4 -> 300 // أطفال 4×4
        Variant.KIDS6 -> 500 // أطفال 6×6
        Variant.DIAGONAL -> listOf(1200, 1800, 2600)[level.ordinal.coerceAtMost(2)] // القطري
        Variant.KILLER -> listOf(1500, 2400, 3500)[level.ordinal.coerceAtMost(2)] // Killer
    }

    /** الوقت المرجعي بالثواني. */
    fun parSeconds(variant: Variant, level: Level): Int = when (variant) { // المرجع
        Variant.CLASSIC -> listOf(480, 720, 1080, 1500, 1800, 2400)[level.ordinal] // الكلاسيكي
        Variant.KIDS4 -> 120 // أطفال 4×4
        Variant.KIDS6 -> 300 // أطفال 6×6
        Variant.DIAGONAL -> listOf(600, 1020, 1500)[level.ordinal.coerceAtMost(2)] // القطري
        Variant.KILLER -> listOf(900, 1500, 2100)[level.ordinal.coerceAtMost(2)] // Killer
    }

    /** النقاط النهائية. */
    fun score(variant: Variant, level: Level, elapsedMs: Long, mistakes: Int, hints: Int): Int { // الحساب
        val secs = (elapsedMs / 1000).toInt() // الثواني
        val timeBonus = (parSeconds(variant, level) - secs).coerceAtLeast(0) * 2 // مكافأة الوقت
        return (base(variant, level) + timeBonus - 150 * mistakes - 250 * hints).coerceAtLeast(100) // النتيجة
    }
}
