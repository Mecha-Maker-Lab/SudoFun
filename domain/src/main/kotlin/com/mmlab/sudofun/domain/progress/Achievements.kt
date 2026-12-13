package com.mmlab.sudofun.domain.progress // حزمة التقدم

import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import kotlinx.serialization.Serializable // JSON

/** الإنجازات المحلية (شارات في خزانة الكؤوس). */
@Serializable
enum class Achievement {
    FIRST_WIN, // أول فوز
    FLAWLESS, // فوز بلا أخطاء
    NO_HINTS, // فوز بلا تلميحات
    DAILY_STREAK_7, // سبعة أيام متتالية في التحدي اليومي
    EASY_DONE, MEDIUM_DONE, HARD_DONE, EXPERT_DONE, MASTER_DONE, EXTREME_DONE, // إكمال كل مستوى كلاسيكي
    KIDS_WIN, // أول فوز في سودوكو الأطفال
    DIAGONAL_WIN, // أول فوز في القطري
    KILLER_WIN, // أول فوز في Killer
    ARCHIVE_10, // عشرة ألغاز من الأرشيف
    MONTH_TROPHY, // أول شهر يومي مكتمل
}

/** حدث الفوز الذي تُقيَّم عليه الإنجازات. */
data class WinEvent(val variant: Variant, val level: Level, val source: Source, val mistakes: Int, val hints: Int) // الحدث

/** سياق التقدم وقت الفوز. */
data class ProgressContext(val archiveSolved: Int, val dailyStreak: Int, val completedMonths: Int) // السياق

/** قواعد منح الإنجازات. */
object AchievementRules {
    /** الإنجازات الجديدة التي يستحقها هذا الفوز. */
    fun evaluate(e: WinEvent, ctx: ProgressContext, owned: Set<Achievement>): Set<Achievement> { // التقييم
        val earned = mutableSetOf(Achievement.FIRST_WIN) // أي فوز
        if (e.mistakes == 0) earned += Achievement.FLAWLESS // بلا أخطاء
        if (e.hints == 0) earned += Achievement.NO_HINTS // بلا تلميحات
        if (ctx.dailyStreak >= 7) earned += Achievement.DAILY_STREAK_7 // سلسلة أسبوع
        if (e.variant == Variant.CLASSIC) earned += Achievement.valueOf("${e.level.name}_DONE") // مستوى كلاسيكي
        if (e.variant.isKids) earned += Achievement.KIDS_WIN // الأطفال
        if (e.variant == Variant.DIAGONAL) earned += Achievement.DIAGONAL_WIN // القطري
        if (e.variant == Variant.KILLER) earned += Achievement.KILLER_WIN // Killer
        if (ctx.archiveSolved >= 10) earned += Achievement.ARCHIVE_10 // الأرشيف
        if (ctx.completedMonths >= 1) earned += Achievement.MONTH_TROPHY // شهر مكتمل
        return earned - owned // الجديد فقط
    }
}
