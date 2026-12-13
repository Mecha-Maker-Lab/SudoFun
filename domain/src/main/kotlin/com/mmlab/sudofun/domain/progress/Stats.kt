package com.mmlab.sudofun.domain.progress // حزمة التقدم

import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import kotlinx.serialization.Serializable // JSON

/** إحصاءات مستوى واحد في نمط واحد. */
@Serializable
data class LevelStats(
    val played: Int = 0, // الجولات الملعوبة
    val wins: Int = 0, // الانتصارات
    val bestTimeMs: Long? = null, // أفضل وقت
    val bestScore: Int = 0, // أفضل نقاط
    val currentStreak: Int = 0, // سلسلة الفوز الحالية
    val longestStreak: Int = 0, // أطول سلسلة
) {
    /** نسبة الفوز من 0 إلى 100. */
    val winRate: Int get() = if (played == 0) 0 else (wins * 100 + played / 2) / played // التقريب لأقرب عدد صحيح
}

/** دفتر الإحصاءات لكل الأنماط والمستويات. */
@Serializable
data class StatsBook(val entries: Map<String, LevelStats> = emptyMap()) {
    /** إحصاءات مفتاح. */
    operator fun get(variant: Variant, level: Level): LevelStats = entries[key(variant, level)] ?: LevelStats() // القراءة
    /** بدأت جولة جديدة (أول حركة). */
    fun started(variant: Variant, level: Level): StatsBook = update(variant, level) { it.copy(played = it.played + 1) } // العد
    /** فوز. */
    fun won(variant: Variant, level: Level, timeMs: Long, score: Int): StatsBook = update(variant, level) { s -> // التحديث
        val streak = s.currentStreak + 1 // السلسلة
        s.copy(wins = s.wins + 1, bestTimeMs = minOf(s.bestTimeMs ?: Long.MAX_VALUE, timeMs), bestScore = maxOf(s.bestScore, score), currentStreak = streak, longestStreak = maxOf(s.longestStreak, streak)) // القيم
    }
    /** خسارة أو ترك جولة: تنقطع السلسلة. */
    fun lost(variant: Variant, level: Level): StatsBook = update(variant, level) { it.copy(currentStreak = 0) } // الانقطاع
    /** مجموع الانتصارات في نمط. */
    fun totalWins(variant: Variant): Int = variant.levels.sumOf { get(variant, it).wins } // المجموع

    private fun update(variant: Variant, level: Level, f: (LevelStats) -> LevelStats) = copy(entries = entries + (key(variant, level) to f(get(variant, level)))) // التعديل

    companion object { // الأدوات
        /** مفتاح التخزين. */
        fun key(variant: Variant, level: Level): String = "${variant.name}_${level.name}" // مثل CLASSIC_HARD
    }
}
