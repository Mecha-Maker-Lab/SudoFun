package com.mmlab.sudofun.core // حزمة البنية الأساسية

import android.content.Context // السياق
import android.content.res.Configuration // إعدادات الموارد
import android.os.Build // الإصدار
import androidx.appcompat.app.AppCompatDelegate // مبدّل اللغة الرسمي
import androidx.core.content.edit // تحرير التفضيلات
import androidx.core.os.LocaleListCompat // قائمة اللغات
import java.util.Locale // اللغة

/**
 * مبدّل اللغة داخل التطبيق (واجهات per-app language). اللغة الافتراضية عند أول تشغيل: العربية.
 * العربية تُضبط بحيث تكون كل الأرقام لاتينية (0-9) في كل مكان:
 * - Android 9 فأحدث: "ar-u-nu-latn" (امتداد نظام الأرقام).
 * - Android 7 و8 لا تفهم الامتداد في مطابقة الموارد فتسقط إلى الإنجليزية، لذلك نستخدم "ar-MA"
 *   (نظام أرقامها الافتراضي لاتيني) وتطابق موارد values-ar نفسها.
 */
object LocaleManager {
    /** وسم العربية بأرقام لاتينية حسب الإصدار. */
    val ARABIC: String get() = if (Build.VERSION.SDK_INT >= 28) "ar-u-nu-latn" else "ar-MA" // العربية + أرقام لاتينية
    /** وسم الإنجليزية. */
    const val ENGLISH = "en" // الإنجليزية

    private const val PREFS = "locale" // ملف تفضيلات صغير
    private const val KEY_INIT = "initialized" // هل ضُبطت اللغة الأولى؟
    private const val KEY_TAG = "tag" // نسختنا من اللغة المختارة (لسياق التطبيق قبل Android 13)

    /** عند أول تشغيل فقط: العربية إن لم يختر المستخدم لغة للتطبيق من إعدادات النظام. */
    fun ensureDefault(context: Context) { // الضبط الأول
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) // التفضيلات (ملف صغير جدًا عند الإقلاع)
        if (!prefs.getBoolean(KEY_INIT, false)) { // أول تشغيل
            if (AppCompatDelegate.getApplicationLocales().isEmpty) set(context, ARABIC) // العربية افتراضيًا
            prefs.edit { putBoolean(KEY_INIT, true) } // تسجيل
        }
        val cur = AppCompatDelegate.getApplicationLocales()[0] // اللغة المختارة (قد تأتي من إعدادات النظام)
        if (cur != null && cur.language == "ar" && !hasLatinDigits(cur)) set(context, ARABIC) // فرض الأرقام اللاتينية
        applyToApp(context) // سياق التطبيق نفسه (للنصوص خارج النشاط قبل Android 13)
    }

    /** هل وسم العربية هذا يعطي أرقامًا لاتينية؟ */
    private fun hasLatinDigits(l: Locale): Boolean = l.getUnicodeLocaleType("nu") == "latn" || (Build.VERSION.SDK_INT < 28 && l.country == "MA") // الفحص

    /** اللغة الحالية للتطبيق ("ar" أو "en"). */
    fun current(context: Context): String = AppCompatDelegate.getApplicationLocales()[0]?.language ?: context.resources.configuration.locales[0].language // اللغة

    /** تغيير اللغة (يعيد النظام إنشاء الواجهة). */
    fun set(context: Context, tag: String) { // الضبط
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putString(KEY_TAG, tag) } // نسختنا
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) // واجهة AppCompat الرسمية
        applyToApp(context) // سياق التطبيق
    }

    /**
     * قبل Android 13 لا يطبّق AppCompat اللغة على سياق التطبيق (Application)، فتظهر النصوص خارج النشاط
     * بلغة الهاتف. نطبّق اللغة المحفوظة على موارد التطبيق هنا. في Android 13+ يتولى النظام ذلك.
     */
    fun applyToApp(context: Context) { // التطبيق
        if (Build.VERSION.SDK_INT >= 33) return // النظام يتولى
        val app = context.applicationContext // سياق التطبيق
        val tag = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_TAG, null) ?: return // لا اختيار بعد
        val loc = Locale.forLanguageTag(tag) // اللغة
        val cfg = Configuration(app.resources.configuration).apply { setLocale(loc); setLayoutDirection(loc) } // الإعدادات الجديدة
        @Suppress("DEPRECATION") app.resources.updateConfiguration(cfg, app.resources.displayMetrics) // الطريقة الوحيدة لسياق التطبيق قبل 13
    }
}
