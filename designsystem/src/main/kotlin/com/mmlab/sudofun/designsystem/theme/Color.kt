package com.mmlab.sudofun.designsystem.theme // حزمة رموز التصميم

import androidx.compose.runtime.Immutable // نوع غير قابل للتغيير
import androidx.compose.runtime.staticCompositionLocalOf // قيمة متاحة لكل الشجرة
import androidx.compose.ui.graphics.Color // اللون

/** السمات البصرية الأربع (مستقلة عن الفاتح/الداكن: 8 تركيبات). */
enum class SudoTheme { TRADITIONAL, JAPANESE, CHINESE, ARABIC } // تقليدي، ياباني، صيني، عربي

/**
 * ألوان SudoFun. المحايدات مشتركة في كل تطبيقات MMLab، واللون المميّز يتغير حسب السمة.
 * كل زوج (نص/خلفية) مختبر في ContrastTest وفق WCAG AA للتركيبات الثماني.
 */
@Immutable
data class SudoColors(
    val theme: SudoTheme, // السمة
    val background: Color, // الخلفية (الورق ~60%)
    val surface: Color, // سطح البطاقات واللوحة
    val ink: Color, // النص والحدود (~30%)
    val inkMuted: Color, // النص الثانوي
    val border: Color, // الحدود الرفيعة
    val accent: Color, // اللون المميّز (~10%)
    val onAccent: Color, // النص فوق اللون المميّز
    val accentSoft: Color, // خلفية خفيفة (الرقم نفسه، التحديد)
    val peer: Color, // تظليل صف/عمود/مربع الخلية المختارة
    val focus: Color, // مؤشر تركيز لوحة المفاتيح
    val success: Color, // نجاح
    val warning: Color, // تحذير
    val error: Color, // خطأ
    val info: Color, // معلومة
    val rivet: Color, // البراغي
    val isDark: Boolean, // داكنة؟
) {
    /** ألوان رموز الأطفال (كل رمز بشكل مختلف أيضًا، لا لون وحده). */
    val kids: List<Color> get() = Palette.kids // القائمة
}

/** القيم الخام (مكان واحد لكل الألوان). */
object Palette {
    // المحايدات المشتركة (هوية نورس) — الفاتح
    val Paper = Color(0xFFFFFDF7) // الورق
    val Ink = Color(0xFF16161A) // الحبر
    val Surface = Color(0xFFFFFFFF) // السطح
    val InkMuted = Color(0xFF56544E) // الحبر الخافت
    val Focus = Color(0xFF1F4FB8) // التركيز
    val PeerLight = Color(0xFFF2EFE6) // تظليل الجيران الفاتح
    // المحايدات — الداكن (فحمي دافئ لا أسود خالص)
    val Charcoal = Color(0xFF1C1A17) // الخلفية الداكنة
    val CharcoalSurface = Color(0xFF26231F) // السطح الداكن
    val PaperText = Color(0xFFF6F1E7) // نص بلون الورق
    val MutedDark = Color(0xFFBDB6A8) // نص ثانوي داكن
    val BorderDark = Color(0xFF8F887B) // حدود رمادية دافئة أفتح
    val FocusDark = Color(0xFF8FB0FF) // التركيز الداكن
    val PeerDark = Color(0xFF302C27) // تظليل الجيران الداكن

    /** اللون المميّز لكل سمة: (فاتح، داكن مشتق أفتح، خفيف فاتح، خفيف داكن). */
    data class Accent(val light: Color, val dark: Color, val softLight: Color, val softDark: Color) // القيم
    val accents: Map<SudoTheme, Accent> = mapOf(
        SudoTheme.TRADITIONAL to Accent(Color(0xFF2B4C7E), Color(0xFF8FB2E8), Color(0xFFE4EAF4), Color(0xFF26324A)), // أزرق الحبر
        SudoTheme.JAPANESE to Accent(Color(0xFFB23A3A), Color(0xFFE8857B), Color(0xFFF7E3E0), Color(0xFF452826)), // القرمزي
        SudoTheme.CHINESE to Accent(Color(0xFF37725A), Color(0xFF6CC4A1), Color(0xFFE2F0EA), Color(0xFF213A31)), // اليشم (البداية 3E7D64، غُمِّق قليلًا ليحقق 4.5:1 فوق التظليل)
        SudoTheme.ARABIC to Accent(Color(0xFF19727A), Color(0xFF58C2C9), Color(0xFFDDEFF0), Color(0xFF1E383A)), // الفيروزي (البداية 1E7F86، غُمِّق قليلًا ليحقق 4.5:1 فوق التظليل)
    )
    // ألوان الحالة: مشتقة من نغمة الأزرق الحبري (إشباع ~50% وإضاءة متقاربة) مع الحفاظ على تدرجها المعروف
    val Success = Color(0xFF2C7A42); val SuccessDark = Color(0xFF53C670) // أخضر
    val Warning = Color(0xFF9A5C00); val WarningDark = Color(0xFFECB351) // كهرماني
    val Error = Color(0xFF9C2F3A); val ErrorDark = Color(0xFFF08A92) // أحمر (مع أيقونة وخط دائمًا)
    val Info = Color(0xFF2F5E99); val InfoDark = Color(0xFF7FA8DC) // أزرق
    /** ألوان رموز الأطفال الستة: كل لون يحقق 3:1 على السطح الفاتح والداكن. */
    val kids = listOf(Color(0xFFD9534F), Color(0xFFDB6A12), Color(0xFF4E8AD3), Color(0xFF1E9A9E), Color(0xFFA772B5), Color(0xFF3B9A3B)) // أحمر، برتقالي، أزرق، فيروزي، بنفسجي فاتح، أخضر
}

/** يبني ألوان السمة المطلوبة. */
fun sudoColors(theme: SudoTheme, dark: Boolean): SudoColors { // البناء
    val a = Palette.accents.getValue(theme) // اللون المميّز
    return if (!dark) SudoColors( // الفاتح
        theme, Palette.Paper, Palette.Surface, Palette.Ink, Palette.InkMuted, Palette.Ink, // المحايدات
        a.light, Palette.Paper, a.softLight, Palette.PeerLight, Palette.Focus, // المميّز
        Palette.Success, Palette.Warning, Palette.Error, Palette.Info, Palette.Ink, false, // الحالة
    ) else SudoColors( // الداكن
        theme, Palette.Charcoal, Palette.CharcoalSurface, Palette.PaperText, Palette.MutedDark, Palette.BorderDark, // المحايدات
        a.dark, Palette.Charcoal, a.softDark, Palette.PeerDark, Palette.FocusDark, // المميّز
        Palette.SuccessDark, Palette.WarningDark, Palette.ErrorDark, Palette.InfoDark, Palette.BorderDark, true, // الحالة
    )
}

/** الألوان الحالية لشجرة Compose. */
val LocalSudoColors = staticCompositionLocalOf { sudoColors(SudoTheme.TRADITIONAL, false) } // الافتراضي
