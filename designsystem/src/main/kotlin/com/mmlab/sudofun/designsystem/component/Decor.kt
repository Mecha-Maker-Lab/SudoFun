package com.mmlab.sudofun.designsystem.component // حزمة المكوّنات

import androidx.compose.animation.core.Animatable // قيمة متحركة يدويًا
import androidx.compose.animation.core.LinearEasing // منحنى خطي
import androidx.compose.animation.core.animateFloat // قيمة متحركة
import androidx.compose.animation.core.infiniteRepeatable // تكرار
import androidx.compose.animation.core.rememberInfiniteTransition // انتقال لا نهائي
import androidx.compose.animation.core.tween // حركة بمدة
import androidx.compose.foundation.Canvas // لوحة الرسم
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.BoxScope // نطاق الصندوق
import androidx.compose.foundation.layout.fillMaxSize // ملء المساحة
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.LaunchedEffect // تأثير عند الإطلاق
import androidx.compose.runtime.getValue // القراءة
import androidx.compose.runtime.remember // التذكر
import androidx.compose.ui.Modifier // المعدّل
import androidx.compose.ui.draw.clipToBounds // القص بالحدود
import androidx.compose.ui.draw.drawBehind // الرسم خلف المحتوى
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.geometry.Size // حجم
import androidx.compose.ui.graphics.StrokeCap // نهاية الخط
import androidx.compose.ui.graphics.drawscope.DrawScope // مساحة الرسم
import androidx.compose.ui.graphics.drawscope.Stroke // حد
import androidx.compose.ui.graphics.drawscope.rotate // التدوير
import androidx.compose.ui.graphics.graphicsLayer // طبقة رسم
import com.mmlab.sudofun.designsystem.component.Geometry.drawAppSymbol // رمز التطبيق
import com.mmlab.sudofun.designsystem.component.Geometry.drawGear // الترس
import com.mmlab.sudofun.designsystem.component.Geometry.drawRivet // البرغي
import com.mmlab.sudofun.designsystem.component.Ornaments.themeMotif // زخرفة السمة
import com.mmlab.sudofun.designsystem.theme.Motion // الحركة
import com.mmlab.sudofun.designsystem.theme.Sudo // الألوان
import com.mmlab.sudofun.designsystem.theme.SudoColors // نوع الألوان
import com.mmlab.sudofun.designsystem.theme.SudoTheme // السمة
import kotlin.math.cos // جيب التمام
import kotlin.math.sin // الجيب

/** يرسم نمط الخلفية: تروس هندسية ممزوجة برمز التطبيق وزخارف السمة، بإزاحات غير منتظمة (لا شبكة ظاهرة). */
fun DrawScope.drawPattern(c: SudoColors, spin: Float, rotate: Boolean) { // الرسم
    val unit = 34f * density // حجم الخلية
    val rows = (size.height / unit).toInt() + 2; val cols = (size.width / unit).toInt() + 2 // العدد
    val w = 1.2f * density // السماكة
    for (r in 0 until rows) for (col in 0 until cols) { // لكل خلية
        val seed = (r * 73 + col * 151) % 97 // بذرة ثابتة لإزاحة غير منتظمة
        val cx = col * unit + (if (r % 2 == 0) 0f else unit / 2) + (seed % 13 - 6) * density // س مع إزاحة
        val cy = r * unit + (seed % 11 - 5) * density // ص مع إزاحة
        val ang = if (rotate) spin * (if ((r + col) % 2 == 0) 1 else -1) else seed * 3f // الزاوية
        when ((r + col * 2) % 3) { // التناوب
            0 -> drawGear(Offset(cx, cy), unit * (0.2f + (seed % 5) * 0.02f), 8 + seed % 4, c.background, c.ink, ang, stroke = w) // ترس بنجمة ثمانية
            1 -> themeMotif(c.theme, seed, Offset(cx, cy), unit * 0.26f, c.ink, w) // زخرفة السمة
            else -> { drawGear(Offset(cx, cy), unit * 0.16f, 8, c.background, c.ink, ang, stroke = w, star = false); themeMotif(SudoTheme.TRADITIONAL, 0, Offset(cx, cy), unit * 0.07f, c.ink, w * 0.8f) } // ترس يحمل رمز الشبكة
        }
    }
}

/**
 * خلفية النمط بشفافية 6% (ضمن 5–7%). تُستخدم فقط في الشاشة الافتتاحية والشاشة الرئيسية وصور المتجر،
 * ولا تكون خلف محتوى كثيف. @param rotate دوران بطيء جدًا للتروس (يتوقف عند إيقاف الحركة).
 */
@Composable
fun PatternBackground(modifier: Modifier = Modifier, rotate: Boolean = false, alpha: Float = 0.06f, content: @Composable BoxScope.() -> Unit = {}) { // الخلفية
    val c = Sudo.colors // الألوان
    val reduced = Sudo.reducedMotion // الحركة
    val spin by rememberInfiniteTransition(label = "pattern").animateFloat(0f, 360f, infiniteRepeatable(tween(Motion.PATTERN_SPIN, easing = LinearEasing)), label = "spin") // دورة كل دقيقتين
    Box(modifier.clipToBounds()) { // الحاوية
        Canvas(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha }) { drawPattern(c, spin, rotate && !reduced) } // طبقة شفافة
        content() // المحتوى فوق النمط
    }
}

/** شعار التطبيق كمكوّن. */
@Composable
fun AppSymbol(modifier: Modifier = Modifier, gearRotation: Float = 0f, progress: Float = 1f) { // الشعار
    val c = Sudo.colors // الألوان
    Canvas(modifier) { drawAppSymbol(c.accent, c.surface, c.ink, gearRotation, progress) } // الرسم
}

/**
 * احتفال الفوز (لعبة: احتفال أكبر): شرر وتروس وزخارف السمة تنطلق من المركز وتتلاشى.
 * لا يُعرض شيء إن كانت الحركة متوقفة.
 */
@Composable
fun Celebration(modifier: Modifier = Modifier, key: Any = Unit) { // الاحتفال
    val c = Sudo.colors // الألوان
    if (Sudo.reducedMotion) return // بلا حركة
    val t = remember(key) { Animatable(0f) } // التقدم
    LaunchedEffect(key) { t.snapTo(0f); t.animateTo(1f, tween(Motion.CELEBRATION, easing = LinearEasing)) } // التشغيل مرة
    Canvas(modifier.fillMaxSize()) { // الرسم
        val p = t.value; if (p >= 1f) return@Canvas // انتهى
        val maxR = size.minDimension * 0.55f // أبعد مسافة
        for (i in 0 until 28) { // 28 جزيئًا
            val ang = (i * 360f / 28 + i * 7) * (Math.PI / 180).toFloat() // الزاوية
            val d = maxR * (0.2f + 0.8f * p) * (0.6f + (i % 4) * 0.13f) // المسافة
            val pos = Offset(center.x + d * cos(ang), center.y + d * sin(ang) + p * p * 60f * density) // الموضع مع سقوط خفيف
            val a = (1f - p).coerceIn(0f, 1f) // التلاشي
            when (i % 4) { // الأنواع
                0 -> drawGear(pos, 9f * density, 8, c.accent.copy(alpha = a), c.ink.copy(alpha = a), p * 400f, stroke = 1f * density, star = false) // ترس
                1 -> themeMotif(c.theme, i, pos, 8f * density, c.accent.copy(alpha = a), 1.6f * density) // زخرفة السمة
                else -> rotate(ang * 57.3f, pos) { drawLine((if (i % 2 == 0) c.accent else c.warning).copy(alpha = a), pos, pos + Offset(10f * density, 0f), 3f * density, StrokeCap.Round) } // شرارة
            }
        }
    }
}

/**
 * زخرفة إطار اللوحة حسب السمة: تُرسم في هامش رفيع حول اللوحة (لا خلف الأرقام).
 * التقليدية: تروس وبراغٍ؛ اليابانية: مراوح سيغايها؛ الصينية: زوايا شبكية؛ العربية: نجوم ثمانية.
 */
fun Modifier.boardFrame(c: SudoColors, marginPx: Float): Modifier = drawBehind { // الإطار
    val w = 1.4f * density // السماكة
    drawRect(c.ink, Offset(-marginPx * 0.5f, -marginPx * 0.5f), Size(size.width + marginPx, size.height + marginPx), style = Stroke(w)) // الإطار الخارجي
    val corners = listOf(Offset(-marginPx * 0.5f, -marginPx * 0.5f), Offset(size.width + marginPx * 0.5f, -marginPx * 0.5f), Offset(-marginPx * 0.5f, size.height + marginPx * 0.5f), Offset(size.width + marginPx * 0.5f, size.height + marginPx * 0.5f)) // الزوايا
    val r = marginPx * 0.42f // حجم الزخرفة
    corners.forEachIndexed { i, p -> // كل زاوية
        drawCircle(c.background, r * 1.1f, p) // خلفية تقطع الخط
        when (c.theme) { // حسب السمة
            SudoTheme.TRADITIONAL -> { drawGear(p, r, 8, c.accent, c.ink, i * 22f, stroke = w, star = false); drawRivet(p, r * 0.22f, c.ink) } // ترس وبرغي
            else -> themeMotif(c.theme, 0, p, r, c.accent, w) // زخرفة السمة
        }
    }
    listOf(Offset(size.width / 2, -marginPx * 0.5f), Offset(size.width / 2, size.height + marginPx * 0.5f)).forEach { p -> drawCircle(c.background, r * 0.55f, p); drawRivet(p, r * 0.22f, c.rivet) } // براغٍ في المنتصف
}
