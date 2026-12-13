package com.mmlab.sudofun.core // حزمة البنية الأساسية

import android.content.Context // السياق
import android.icu.util.IslamicCalendar // التقويم الهجري (أم القرى)
import android.icu.util.ULocale // لغة ICU
import com.mmlab.sudofun.R // الموارد
import java.time.DayOfWeek // أيام الأسبوع
import java.time.LocalDate // تاريخ
import java.time.YearMonth // شهر وسنة
import java.time.ZoneId // المنطقة
import java.time.format.DateTimeFormatter // التنسيق
import java.time.format.TextStyle // نمط أسماء الأيام
import java.time.temporal.WeekFields // حقول الأسبوع
import java.util.Locale // اللغة

/**
 * التنسيق المحلي للتواريخ والأوقات. الأرقام لاتينية (0-9) دائمًا في اللغتين،
 * لذلك نستخدم لغة بامتداد "nu-latn" ولا نستخدم String.format مع لغة عربية.
 */
class Formats(private val context: Context) {
    /** لغة الواجهة الحالية. */
    val locale: Locale = context.resources.configuration.locales[0] // اللغة من الإعدادات
    /** هل الواجهة عربية؟ */
    val isArabic: Boolean = locale.language == "ar" // فحص اللغة
    /** لغة التنسيق بأرقام لاتينية. */
    private val fmtLocale: Locale = Locale.Builder().setLanguage(locale.language).setExtension(Locale.UNICODE_LOCALE_EXTENSION, "nu-latn").build() // ar-u-nu-latn

    /** أول يوم في الأسبوع حسب لغة الهاتف (السبت في كثير من البلدان العربية). */
    val weekStart: DayOfWeek get() = WeekFields.of(context.resources.configuration.locales[0]).firstDayOfWeek // يتبع الهاتف

    /** مدة اللعب بصيغة دقائق:ثوانٍ (أو ساعات:دقائق:ثوانٍ). */
    fun clock(ms: Long): String { // المؤقت
        val t = ms / 1000; val h = t / 3600; val m = (t % 3600) / 60; val s = t % 60 // الأجزاء
        return if (h > 0) "%d:%02d:%02d".format(Locale.ROOT, h, m, s) else "%02d:%02d".format(Locale.ROOT, m, s) // النص
    }

    /** اسم اليوم الكامل. */
    fun dayName(d: DayOfWeek): String = d.getDisplayName(TextStyle.FULL, fmtLocale) // مثل "الأحد"
    /** اسم اليوم المختصر (لرأس التقويم). */
    fun dayShort(d: DayOfWeek): String = if (isArabic) dayName(d).removePrefix("ال") else d.getDisplayName(TextStyle.SHORT, fmtLocale) // مختصر بلا تشويه
    /** الشهر والسنة الميلاديان (مثل "ديسمبر 2026"). */
    fun monthYear(m: YearMonth): String = DateTimeFormatter.ofPattern("LLLL yyyy", fmtLocale).format(m.atDay(1)) // الشهر والسنة
    /** تاريخ كامل مع اسم اليوم. */
    fun fullDate(d: LocalDate): String = DateTimeFormatter.ofPattern(if (isArabic) "EEEE، d MMMM yyyy" else "EEEE, d MMMM yyyy", fmtLocale).format(d) // تاريخ كامل
    /** تاريخ قصير (مثل "13 ديسمبر"). */
    fun shortDate(d: LocalDate): String = DateTimeFormatter.ofPattern("d MMMM", fmtLocale).format(d) // قصير

    /** إعداد تقويم أم القرى لليوم المحدد (منتصف اليوم لتجنب حدود المناطق). */
    private fun umAlQura(d: LocalDate): IslamicCalendar = IslamicCalendar().apply { // التقويم
        calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA // أم القرى
        timeInMillis = d.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 12 * 3600_000L // منتصف اليوم
    }

    /** التاريخ الهجري (أم القرى) بأسماء أشهر محلية وأرقام لاتينية. */
    fun hijri(d: LocalDate): String { // التنسيق الهجري
        val cal = umAlQura(d) // التقويم
        val uloc = ULocale(if (isArabic) "ar@calendar=islamic-umalqura;numbers=latn" else "en@calendar=islamic-umalqura;numbers=latn") // لغة ICU بالأرقام اللاتينية
        val f = android.icu.text.SimpleDateFormat("d MMMM y", uloc) // الصيغة
        f.calendar = cal // التقويم الهجري
        return f.format(cal.time) + " " + context.getString(R.string.hijri_suffix) // النص مع "هـ" أو "AH"
    }

    /** الشهر الهجري لبداية ونهاية الشهر الميلادي (لرأس التقويم). */
    fun hijriSpan(m: YearMonth): String { // المدى
        fun monthOf(d: LocalDate): String { // اسم الشهر والسنة
            val cal = umAlQura(d) // التقويم
            val f = android.icu.text.SimpleDateFormat("MMMM y", ULocale(if (isArabic) "ar@calendar=islamic-umalqura;numbers=latn" else "en@calendar=islamic-umalqura;numbers=latn")) // الصيغة
            f.calendar = cal // التقويم
            return f.format(cal.time) // النص
        }
        val a = monthOf(m.atDay(1)); val b = monthOf(m.atEndOfMonth()) // الطرفان
        return (if (a == b) a else "$a – $b") + " " + context.getString(R.string.hijri_suffix) // النص
    }

    /** يوم الشهر الهجري فقط (لخلايا التقويم الشهري). */
    fun hijriDay(d: LocalDate): Int = umAlQura(d).get(IslamicCalendar.DAY_OF_MONTH) // اليوم
}
