package com.mmlab.sudofun.ui.nav // حزمة التنقل

import kotlinx.serialization.Serializable // مسارات آمنة النوع

/** الرئيسية. */
@Serializable data object HomeRoute // المسار
/** التحدي اليومي والتقويم. */
@Serializable data object DailyRoute // المسار
/** الإحصاءات. */
@Serializable data object StatsRoute // المسار
/** الإعدادات. */
@Serializable data object SettingsRoute // المسار
/** خزانة الكؤوس. */
@Serializable data object TrophiesRoute // المسار
/** اختيار السمة مع المعاينة. */
@Serializable data object ThemesRoute // المسار
/** طريقة اللعب. */
@Serializable data object HowToRoute // المسار
/** قواعد الأطفال المصوّرة. */
@Serializable data class KidsRulesRoute(val variant: String? = null) // المسار (مع نمط يُفتح بعدها)
/** درس تقنية. */
@Serializable data class LessonRoute(val technique: String) // المسار
/** الأرشيف لمستوى. */
@Serializable data class ArchiveRoute(val level: String) // المسار

/**
 * اللعب. @param source ENDLESS أو ARCHIVE أو DAILY. @param ref معرّف الأرشيف أو تاريخ اليوم.
 * @param fresh لغز لا نهائي جديد بدل استئناف المحفوظ.
 */
@Serializable data class GameRoute(val variant: String, val level: String, val source: String, val ref: String? = null, val fresh: Boolean = false) // المسار

/** النتيجة بعد الفوز (القيم تُمرَّر لتعيش بعد موت العملية). */
@Serializable data class ResultRoute(
    val variant: String, val level: String, val source: String, val ref: String?, // اللغز
    val score: Int, val timeMs: Long, val mistakes: Int, val hints: Int, // الأداء
    val bestTime: Boolean, val bestScore: Boolean, val badges: String, val monthComplete: Boolean, // الأرقام القياسية والشارات
)
