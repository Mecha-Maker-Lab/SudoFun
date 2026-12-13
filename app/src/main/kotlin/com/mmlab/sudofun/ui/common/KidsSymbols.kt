package com.mmlab.sudofun.ui.common // مكوّنات الواجهة المشتركة

import androidx.compose.foundation.Canvas // الرسم
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.geometry.Size // حجم
import androidx.compose.ui.graphics.Color // لون
import androidx.compose.ui.graphics.Path // مسار
import androidx.compose.ui.graphics.drawscope.DrawScope // نطاق الرسم
import androidx.compose.ui.graphics.drawscope.Stroke // خط
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import kotlin.math.PI // ط
import kotlin.math.cos // جيب التمام
import kotlin.math.sin // الجيب

/**
 * صور نمط الأطفال بدل الأرقام: كل صورة شكل مختلف بلون مختلف (لا يعتمد على اللون وحده):
 * 1 دائرة، 2 مثلث، 3 مربع، 4 نجمة، 5 قلب، 6 معيّن.
 */
@Composable
fun KidsSymbol(d: Int, modifier: Modifier = Modifier, color: Color? = null) { // الصورة
    val c = Sudo.colors // الألوان
    val fill = color ?: c.kids[(d - 1).coerceIn(0, 5)] // اللون
    val ink = c.ink // الحد
    Canvas(modifier) { drawKids(d, fill, ink) } // الرسم
}

/** يرسم صورة الطفل داخل مساحة الرسم. */
fun DrawScope.drawKids(d: Int, fill: Color, ink: Color) { // الرسم
    val s = size.minDimension * 0.78f; val cx = size.width / 2; val cy = size.height / 2; val r = s / 2 // الأبعاد
    val st = Stroke(s * 0.06f) // سماكة الحد
    val path = Path() // المسار
    when (d) { // حسب الصورة
        1 -> { drawCircle(fill, r, Offset(cx, cy)); drawCircle(ink, r, Offset(cx, cy), style = st); return } // دائرة
        2 -> path.apply { moveTo(cx, cy - r); lineTo(cx + r, cy + r * 0.85f); lineTo(cx - r, cy + r * 0.85f); close() } // مثلث
        3 -> { val k = r * 0.86f; drawRect(fill, Offset(cx - k, cy - k), Size(2 * k, 2 * k)); drawRect(ink, Offset(cx - k, cy - k), Size(2 * k, 2 * k), style = st); return } // مربع
        4 -> path.apply { for (i in 0 until 10) { val a = -PI / 2 + i * PI / 5; val rr = if (i % 2 == 0) r else r * 0.45f; val x = cx + (rr * cos(a)).toFloat(); val y = cy + (rr * sin(a)).toFloat(); if (i == 0) moveTo(x, y) else lineTo(x, y) }; close() } // نجمة خماسية
        5 -> path.apply { moveTo(cx, cy + r * 0.9f); cubicTo(cx - r * 1.3f, cy - r * 0.1f, cx - r * 0.55f, cy - r * 1.05f, cx, cy - r * 0.4f); cubicTo(cx + r * 0.55f, cy - r * 1.05f, cx + r * 1.3f, cy - r * 0.1f, cx, cy + r * 0.9f); close() } // قلب
        else -> path.apply { moveTo(cx, cy - r); lineTo(cx + r * 0.75f, cy); lineTo(cx, cy + r); lineTo(cx - r * 0.75f, cy); close() } // معيّن
    }
    drawPath(path, fill); drawPath(path, ink, style = st) // التعبئة والحد
}
