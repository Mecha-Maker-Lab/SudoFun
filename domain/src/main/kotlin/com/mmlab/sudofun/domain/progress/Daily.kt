package com.mmlab.sudofun.domain.progress // حزمة التقدم

import com.mmlab.sudofun.domain.gen.Generator // المولّد
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import java.time.DayOfWeek // أيام الأسبوع
import java.time.LocalDate // التاريخ
import java.time.YearMonth // الشهر
import kotlin.random.Random // العشوائية

/** التحدي اليومي: لغز كلاسيكي واحد كل يوم، نفسه لكل اللاعبين (البذرة من التاريخ). */
object Daily {
    /** المستوى حسب يوم الأسبوع: يبدأ الأسبوع سهلًا ويصعب تدريجيًا. */
    fun levelFor(date: LocalDate): Level = when (date.dayOfWeek) { // حسب اليوم
        DayOfWeek.MONDAY -> Level.EASY // الاثنين
        DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY -> Level.MEDIUM // الثلاثاء والأربعاء
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY -> Level.HARD // الخميس والجمعة
        else -> Level.EXPERT // نهاية الأسبوع
    }

    /** البذرة الثابتة لليوم. */
    fun seed(date: LocalDate): Long = date.toEpochDay() * 1_000_003L + 20_261_213L // من رقم اليوم

    /** معرّف لغز اليوم. */
    fun id(date: LocalDate): String = "daily-$date" // مثل daily-2026-12-13

    /** لغز اليوم (حتمي تمامًا). */
    fun puzzle(date: LocalDate): Puzzle = Generator.generate(Variant.CLASSIC, levelFor(date), Random(seed(date)), id(date), Source.DAILY) // التوليد

    /** هل أُكمل الشهر كله؟ */
    fun monthComplete(month: YearMonth, done: Set<LocalDate>): Boolean = (1..month.lengthOfMonth()).all { month.atDay(it) in done } // كل الأيام

    /** سلسلة الأيام المتتالية المنتهية اليوم (أو أمس إن لم يُحل اليوم بعد). */
    fun streak(done: Set<LocalDate>, today: LocalDate): Int { // الحساب
        var d = if (today in done) today else today.minusDays(1) // نقطة البداية
        var n = 0 // العدد
        while (d in done) { n++; d = d.minusDays(1) } // الرجوع يومًا يومًا
        return n // النتيجة
    }

    /** الأشهر المكتملة (للكؤوس). */
    fun completedMonths(done: Set<LocalDate>): List<YearMonth> = done.map { YearMonth.from(it) }.distinct().filter { monthComplete(it, done) }.sorted() // القائمة
}
