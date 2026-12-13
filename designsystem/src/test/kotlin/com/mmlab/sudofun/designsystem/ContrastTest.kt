package com.mmlab.sudofun.designsystem // اختبارات نظام التصميم

import androidx.compose.ui.graphics.Color // اللون
import com.google.common.truth.Truth.assertWithMessage // تأكيد برسالة
import com.mmlab.sudofun.designsystem.theme.Palette // القيم الخام
import com.mmlab.sudofun.designsystem.theme.SudoColors // النوع
import com.mmlab.sudofun.designsystem.theme.SudoTheme // السمات
import com.mmlab.sudofun.designsystem.theme.sudoColors // البناء
import org.junit.Test // الاختبار
import kotlin.math.pow // الأس

/** يحسب تباين كل زوج ألوان مستخدم في التركيبات الثماني (4 سمات × فاتح/داكن) ويُفشل البناء تحت WCAG AA. */
class ContrastTest {
    /** الإضاءة النسبية وفق WCAG 2.x. */
    private fun lum(c: Color): Double { // الحساب
        fun ch(v: Float): Double = if (v <= 0.03928f) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4) // كل قناة
        return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue) // المجموع الموزون
    }
    /** نسبة التباين. */
    fun ratio(a: Color, b: Color): Double { val la = lum(a); val lb = lum(b); return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05) } // الصيغة
    private fun check(name: String, fg: Color, bg: Color, min: Double) = assertWithMessage(String.format(java.util.Locale.ROOT, "%s = %.2f (min %.1f)", name, ratio(fg, bg), min)).that(ratio(fg, bg)).isAtLeast(min) // التأكيد

    /** الأزواج المستخدمة في كل تركيبة. */
    private fun pairs(name: String, c: SudoColors) { // الفحص
        listOf("background" to c.background, "surface" to c.surface).forEach { (bgName, bg) -> // كل خلفية
            check("$name ink/$bgName", c.ink, bg, 4.5); check("$name inkMuted/$bgName", c.inkMuted, bg, 4.5) // النص
            check("$name accent/$bgName", c.accent, bg, 4.5) // نصوص وأرقام اللاعب باللون المميّز
            check("$name success/$bgName", c.success, bg, 4.5); check("$name warning/$bgName", c.warning, bg, 4.5) // الحالة
            check("$name error/$bgName", c.error, bg, 4.5); check("$name info/$bgName", c.info, bg, 4.5) // الحالة
            check("$name border/$bgName", c.border, bg, 3.0); check("$name focus/$bgName", c.focus, bg, 3.0); check("$name rivet/$bgName", c.rivet, bg, 3.0) // عناصر الواجهة
            c.kids.forEachIndexed { i, k -> check("$name kids$i/$bgName", k, bg, 3.0) } // رموز الأطفال
        }
        // خلايا اللوحة: أرقام المعطى واللاعب والخطأ والملاحظات فوق كل تظليل ممكن
        listOf("peer" to c.peer, "accentSoft" to c.accentSoft).forEach { (bgName, bg) -> // التظليلات
            check("$name ink/$bgName", c.ink, bg, 4.5); check("$name accent/$bgName", c.accent, bg, 4.5) // الأرقام
            check("$name error/$bgName", c.error, bg, 4.5); check("$name inkMuted/$bgName", c.inkMuted, bg, 4.5) // الخطأ والملاحظات
            check("$name border/$bgName", c.border, bg, 3.0) // الحدود
        }
        check("$name onAccent/accent", c.onAccent, c.accent, 4.5) // نص الزر الأساسي
        check("$name accent/peer as UI", c.accent, c.peer, 3.0) // الإطارات
    }

    @Test fun allEightCombinationsMeetAA() { SudoTheme.entries.forEach { t -> listOf(false, true).forEach { d -> pairs("${t.name}-${if (d) "dark" else "light"}", sudoColors(t, d)) } } } // الثماني

    @Test fun accentsAreDocumentedValues() { // التقليدي والياباني كما طُلبا؛ الصيني والعربي غُمِّقا للتباين فقط
        assertWithMessage("traditional").that(Palette.accents.getValue(SudoTheme.TRADITIONAL).light).isEqualTo(Color(0xFF2B4C7E)) // أزرق الحبر
        assertWithMessage("japanese").that(Palette.accents.getValue(SudoTheme.JAPANESE).light).isEqualTo(Color(0xFFB23A3A)) // القرمزي
        assertWithMessage("chinese").that(Palette.accents.getValue(SudoTheme.CHINESE).light).isEqualTo(Color(0xFF37725A)) // اليشم (من 3E7D64)
        assertWithMessage("arabic").that(Palette.accents.getValue(SudoTheme.ARABIC).light).isEqualTo(Color(0xFF19727A)) // الفيروزي (من 1E7F86)
    }

    /** يطبع جدول النسب لتوثيقه في DESIGN_SYSTEM.md. */
    @Test fun printTable() { SudoTheme.entries.forEach { t -> listOf(false, true).forEach { d -> val c = sudoColors(t, d); println(String.format(java.util.Locale.ROOT, "%s %s accent/bg=%.2f accent/surface=%.2f onAccent=%.2f", t, if (d) "dark" else "light", ratio(c.accent, c.background), ratio(c.accent, c.surface), ratio(c.onAccent, c.accent))) } } } // الجدول
}
