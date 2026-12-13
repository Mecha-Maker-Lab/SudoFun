package com.mmlab.sudofun.designsystem.theme // حزمة رموز التصميم

import androidx.compose.animation.core.CubicBezierEasing // منحنى حركة
import androidx.compose.animation.core.Easing // نوع المنحنى
import androidx.compose.animation.core.Spring // ثوابت النابض
import androidx.compose.animation.core.spring // حركة نابضية
import androidx.compose.animation.core.tween // حركة بمدة
import androidx.compose.foundation.shape.CircleShape // دائري
import androidx.compose.foundation.shape.RoundedCornerShape // زوايا مستديرة
import androidx.compose.material3.Shapes // أشكال Material
import androidx.compose.runtime.compositionLocalOf // قيمة للشجرة
import androidx.compose.ui.unit.dp // وحدة المسافة

/** المسافات: وحدة 8dp؛ هامش الشاشة 16dp. لعبة = أهداف لمس أكبر. */
object Spacing {
    val xxs = 2.dp // دقيق
    val xs = 4.dp // صغير جدًا
    val sm = 8.dp // صغير
    val md = 16.dp // متوسط
    val lg = 16.dp // كبير وهامش الشاشة
    val xl = 24.dp // كبير جدًا
    val xxl = 32.dp // ضخم
    val screen = 16.dp // هامش الشاشة
    val touch = 48.dp // أصغر هدف لمس
    val gameTouch = 56.dp // أزرار اللعب الأكبر
    val kidsTouch = 64.dp // أهداف الأطفال (≥ 64dp)
    val borderThin = 1.dp // سماكة الحد الرفيع
    val borderThick = 2.dp // حدود مربعات اللوحة
    val rivet = 4.dp // قطر البرغي
    val bannerGap = 8.dp // مسافة أمان فوق الإعلان
    val boardMax = 560.dp // أقصى عرض للوحة على الأجهزة اللوحية
}

/** أنصاف الأقطار (نورس): البطاقات 18، الحقول 10، الأزرار كبسولة؛ الأطفال 24. */
object Radii {
    val card = 18.dp // البطاقات
    val kidsCard = 24.dp // بطاقات الأطفال
    val field = 10.dp // الحقول
    val chip = 8.dp // الشرائح الصغيرة
    val cell = 6.dp // خلايا الأطفال
}

/** أشكال Material 3 المطابقة. */
val SudoShapes = Shapes(
    extraSmall = RoundedCornerShape(Radii.chip), small = RoundedCornerShape(Radii.field), medium = RoundedCornerShape(Radii.card), // الصغيرة والمتوسطة
    large = RoundedCornerShape(Radii.card), extraLarge = RoundedCornerShape(Radii.card), // الكبيرة
)
/** شكل الزر الكبسولي. */
val PillShape = CircleShape // كبسولة كاملة

/** الحركة الميكانيكية: 140 / 220 / 420 مللي ثانية بمنحنى OutCubic، ونابض "استقرار" صغير. */
object Motion {
    const val SHORT = 140 // قصيرة
    const val MEDIUM = 220 // متوسطة
    const val LONG = 420 // طويلة
    const val SPLASH_TOTAL = 1500 // أقصى مدة للشاشة الافتتاحية
    const val CELEBRATION = 1600 // احتفال الفوز (لعبة: احتفال أكبر)
    const val PATTERN_SPIN = 120_000 // دورة تروس الخلفية (بطيئة جدًا)
    val OutCubic: Easing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f) // منحنى OutCubic
    fun <T> short() = tween<T>(SHORT, easing = OutCubic) // حركة قصيرة
    fun <T> medium() = tween<T>(MEDIUM, easing = OutCubic) // حركة متوسطة
    fun <T> long() = tween<T>(LONG, easing = OutCubic) // حركة طويلة
    fun <T> settle() = spring<T>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow) // استقرار ميكانيكي
}

/** هل أوقف المستخدم الحركة من إعدادات النظام؟ */
val LocalReducedMotion = compositionLocalOf { false } // الافتراضي: الحركة مسموحة
