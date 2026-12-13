package com.mmlab.sudofun.designsystem.component // حزمة المكوّنات

import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.geometry.Size // حجم
import androidx.compose.ui.graphics.Color // لون
import androidx.compose.ui.graphics.Path // مسار
import androidx.compose.ui.graphics.StrokeCap // نهاية الخط
import androidx.compose.ui.graphics.StrokeJoin // وصلة الخط
import androidx.compose.ui.graphics.drawscope.DrawScope // مساحة الرسم
import androidx.compose.ui.graphics.drawscope.Stroke // حد
import com.mmlab.sudofun.designsystem.component.Geometry.eightPointStar // النجمة الثمانية
import com.mmlab.sudofun.designsystem.theme.SudoTheme // السمة
import kotlin.math.PI // ط
import kotlin.math.cos // جيب التمام
import kotlin.math.sin // الجيب

/**
 * زخارف هندسية تقليدية مسطحة (خطوط فقط، بلا رموز دينية ولا معالم):
 * اليابانية: موج سيغايها ونجمة أسانوها؛ الصينية: شبكة النافذة ولفافة السحاب؛ العربية: النجمة الثمانية والمشربية.
 */
object Ornaments {
    /** موج سيغايها: أنصاف دوائر متحدة المركز (موجة البحر). */
    fun DrawScope.seigaiha(c: Offset, r: Float, color: Color, w: Float) { // الرسم
        for (k in 1..3) { val rr = r * k / 3f; drawArc(color, 180f, 180f, false, Offset(c.x - rr, c.y - rr), Size(rr * 2, rr * 2), style = Stroke(w)) } // ثلاثة أقواس
    }

    /** أسانوها (ورقة القنب): سداسي بأشعة ونجمة داخلية. */
    fun DrawScope.asanoha(c: Offset, r: Float, color: Color, w: Float) { // الرسم
        val pts = (0 until 6).map { val a = (PI / 3 * it - PI / 2).toFloat(); Offset(c.x + r * cos(a), c.y + r * sin(a)) } // رؤوس السداسي
        val hex = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() } // السداسي
        drawPath(hex, color, style = Stroke(w, join = StrokeJoin.Round)) // الإطار
        pts.forEach { drawLine(color, c, it, w) } // الأشعة
        pts.indices.forEach { i -> val a = pts[i]; val b = pts[(i + 1) % 6]; val m = Offset((a.x + b.x + c.x) / 3, (a.y + b.y + c.y) / 3); drawLine(color, a, m, w); drawLine(color, b, m, w) } // ورقات النجمة
    }

    /** شبكة نافذة صينية: مربع بإطار داخلي وصليب ومربعات زاوية. */
    fun DrawScope.lattice(c: Offset, r: Float, color: Color, w: Float) { // الرسم
        drawRect(color, Offset(c.x - r, c.y - r), Size(r * 2, r * 2), style = Stroke(w)) // الإطار
        drawRect(color, Offset(c.x - r * 0.55f, c.y - r * 0.55f), Size(r * 1.1f, r * 1.1f), style = Stroke(w)) // الداخلي
        drawLine(color, Offset(c.x, c.y - r), Offset(c.x, c.y + r), w); drawLine(color, Offset(c.x - r, c.y), Offset(c.x + r, c.y), w) // الصليب
        listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f).forEach { (sx, sy) -> drawLine(color, Offset(c.x + sx * r, c.y + sy * r * 0.55f), Offset(c.x + sx * r * 0.55f, c.y + sy * r * 0.55f), w); drawLine(color, Offset(c.x + sx * r * 0.55f, c.y + sy * r), Offset(c.x + sx * r * 0.55f, c.y + sy * r * 0.55f), w) } // زوايا مفتاحية
    }

    /** لفافة السحاب: حلزونان متقابلان بخط واحد. */
    fun DrawScope.cloudScroll(c: Offset, r: Float, color: Color, w: Float) { // الرسم
        drawArc(color, 180f, 270f, false, Offset(c.x - r, c.y - r * 0.5f), Size(r, r), style = Stroke(w, cap = StrokeCap.Round)) // اللفة الأولى
        drawArc(color, 0f, 270f, false, Offset(c.x, c.y - r * 0.5f), Size(r, r), style = Stroke(w, cap = StrokeCap.Round)) // اللفة الثانية
        drawArc(color, 180f, 180f, false, Offset(c.x - r * 0.25f, c.y - r * 0.25f), Size(r * 0.5f, r * 0.5f), style = Stroke(w, cap = StrokeCap.Round)) // الوسط
    }

    /** النجمة الثمانية (خاتم سليمان الهندسي) مع دائرة داخلية. */
    fun DrawScope.star8(c: Offset, r: Float, color: Color, w: Float) { // الرسم
        drawPath(eightPointStar(c, r, 0.70f), color, style = Stroke(w, join = StrokeJoin.Round)) // النجمة
        drawCircle(color, r * 0.32f, c, style = Stroke(w)) // الدائرة
    }

    /** المشربية: شبكة معينات صغيرة داخل دائرة. */
    fun DrawScope.mashrabiya(c: Offset, r: Float, color: Color, w: Float) { // الرسم
        drawCircle(color, r, c, style = Stroke(w)) // الإطار
        val s = r * 0.5f // ضلع المعين
        for (i in -1..1) for (j in -1..1) { // ثلاثة × ثلاثة
            if (i * i + j * j > 1) continue // داخل الدائرة فقط
            val p = Offset(c.x + i * s, c.y + j * s) // المركز
            val d = Path().apply { moveTo(p.x, p.y - s * 0.45f); lineTo(p.x + s * 0.45f, p.y); lineTo(p.x, p.y + s * 0.45f); lineTo(p.x - s * 0.45f, p.y); close() } // معين
            drawPath(d, color, style = Stroke(w)) // الرسم
        }
    }

    /** الزخرفتان الخاصتان بكل سمة (التقليدية: رمز التطبيق المصغّر). */
    fun DrawScope.themeMotif(theme: SudoTheme, which: Int, c: Offset, r: Float, color: Color, w: Float) { // الاختيار
        when (theme) { // حسب السمة
            SudoTheme.TRADITIONAL -> miniGrid(c, r, color, w) // شبكة صغيرة
            SudoTheme.JAPANESE -> if (which % 2 == 0) seigaiha(c, r, color, w) else asanoha(c, r, color, w) // موج أو أسانوها
            SudoTheme.CHINESE -> if (which % 2 == 0) lattice(c, r * 0.8f, color, w) else cloudScroll(c, r, color, w) // شبكة أو سحاب
            SudoTheme.ARABIC -> if (which % 2 == 0) star8(c, r, color, w) else mashrabiya(c, r, color, w) // نجمة أو مشربية
        }
    }

    /** شبكة 3×3 مصغّرة (رمز التطبيق) للنمط. */
    fun DrawScope.miniGrid(c: Offset, r: Float, color: Color, w: Float) { // الرسم
        val g = r * 1.6f; val x0 = c.x - g / 2; val y0 = c.y - g / 2 // الأبعاد
        drawRect(color, Offset(x0, y0), Size(g, g), style = Stroke(w)) // الإطار
        for (i in 1..2) { drawLine(color, Offset(x0 + g * i / 3, y0), Offset(x0 + g * i / 3, y0 + g), w); drawLine(color, Offset(x0, y0 + g * i / 3), Offset(x0 + g, y0 + g * i / 3), w) } // الخطوط
    }
}
