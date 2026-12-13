package com.mmlab.sudofun.designsystem.component // حزمة المكوّنات

import androidx.compose.ui.geometry.CornerRadius // نصف قطر الزاوية
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.geometry.Rect // مستطيل
import androidx.compose.ui.geometry.Size // حجم
import androidx.compose.ui.graphics.Color // لون
import androidx.compose.ui.graphics.Path // مسار
import androidx.compose.ui.graphics.PathFillType // طريقة التعبئة
import androidx.compose.ui.graphics.StrokeCap // نهاية الخط
import androidx.compose.ui.graphics.StrokeJoin // وصلة الخط
import androidx.compose.ui.graphics.drawscope.DrawScope // مساحة الرسم
import androidx.compose.ui.graphics.drawscope.Stroke // رسم الحدود
import androidx.compose.ui.graphics.drawscope.rotate // التدوير
import kotlin.math.PI // ط
import kotlin.math.cos // جيب التمام
import kotlin.math.sin // الجيب

/** أدوات رسم هندسية مشتركة: الترس بنمط هندسي عربي، والبرغي، ورمز SudoFun، والأرقام المرسومة. */
object Geometry {

    /** مسار ترس: أسنان شبه منحرفة بين نصف قطر داخلي وخارجي، مع فتحة دائرية في المركز. */
    fun gearPath(center: Offset, outer: Float, inner: Float, teeth: Int, hole: Float = 0f): Path = Path().apply { // بناء المسار
        val step = (2 * PI / teeth).toFloat() // زاوية كل سن
        for (i in 0 until teeth) { // لكل سن
            val a = i * step // زاوية البداية
            listOf(a to inner, a + step * 0.18f to outer, a + step * 0.5f to outer, a + step * 0.68f to inner).forEachIndexed { j, (ang, r) -> // نقاط السن
                val p = Offset(center.x + r * cos(ang), center.y + r * sin(ang)) // الإحداثيات
                if (i == 0 && j == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) // أول نقطة أو خط
            }
            lineTo(center.x + inner * cos(a + step), center.y + inner * sin(a + step)) // نكمل القاعدة
        }
        close() // نغلق المحيط
        if (hole > 0f) { addOval(Rect(center, hole)); fillType = PathFillType.EvenOdd } // فتحة المركز
    }

    /** نجمة ثمانية (خاتم) من مربعين متداخلين: لمسة الهندسة العربية. */
    fun eightPointStar(center: Offset, r: Float, inner: Float = 0.72f): Path = Path().apply { // بناء النجمة
        for (k in 0 until 16) { // 16 رأسًا متناوبًا
            val ang = (k * PI / 8 - PI / 2).toFloat() // الزاوية
            val rr = if (k % 2 == 0) r else r * inner // قمم وتجاويف
            val p = Offset(center.x + rr * cos(ang), center.y + rr * sin(ang)) // النقطة
            if (k == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) // رسم
        }
        close() // إغلاق
    }

    /** يرسم ترسًا كاملًا: جسم ملوّن بحدود حبرية ونجمة ثمانية في المركز. */
    fun DrawScope.drawGear(center: Offset, radius: Float, teeth: Int, fill: Color, ink: Color, rotation: Float = 0f, stroke: Float = radius * 0.08f, star: Boolean = true) { // رسم الترس
        rotate(rotation, center) { // التدوير حول المركز
            val body = gearPath(center, radius, radius * 0.8f, teeth, hole = radius * 0.22f) // الجسم
            drawPath(body, fill) // التعبئة
            drawPath(body, ink, style = Stroke(stroke, join = StrokeJoin.Round)) // الحد
            if (star) drawPath(eightPointStar(center, radius * 0.5f), ink, style = Stroke(stroke * 0.8f, join = StrokeJoin.Round)) // النجمة
        }
    }

    /** برغي صغير: دائرة حبرية. */
    fun DrawScope.drawRivet(center: Offset, radius: Float, color: Color) = drawCircle(color, radius, center) // رسم البرغي

    /**
     * رقم مرسوم بخطوط (لا خط نصي) ليطابق الأيقونة المتجهة تمامًا. يدعم 9 فقط (رقم الشعار).
     * @param box مستطيل الرقم. @param w سماكة الخط.
     */
    fun DrawScope.drawNine(box: Rect, w: Float, color: Color) { // رسم 9
        val r = box.width * 0.30f // نصف قطر الحلقة
        val c = Offset(box.center.x, box.top + box.height * 0.34f) // مركز الحلقة
        drawCircle(color, r, c, style = Stroke(w)) // الحلقة
        val tail = Path().apply { // الذيل
            moveTo(c.x + r, c.y) // من يمين الحلقة
            cubicTo(c.x + r, box.top + box.height * 0.70f, c.x + r * 0.4f, box.bottom - box.height * 0.08f, c.x - r * 0.9f, box.bottom - box.height * 0.10f) // منحنى نحو الأسفل
        }
        drawPath(tail, color, style = Stroke(w, cap = StrokeCap.Round)) // الرسم
    }

    /**
     * رمز SudoFun: شبكة سودوكو 3×3 خليتها الوسطى ترس، مع رقم واحد عريض (9).
     * الشبكة هي البطل والترس صغير في المركز.
     * @param progress لظهور الرمز تدريجيًا في الشاشة الافتتاحية (0..1).
     */
    fun DrawScope.drawAppSymbol(accent: Color, paper: Color, ink: Color, gearRotation: Float = 0f, progress: Float = 1f) { // رسم الرمز
        val s = size.minDimension // ضلع المربع
        val ox = (size.width - s) / 2; val oy = (size.height - s) / 2 // إزاحة للتوسيط
        val g = s * 0.84f; val x0 = ox + (s - g) / 2; val y0 = oy + (s - g) / 2 // الشبكة
        val cell = g / 3; val st = s * 0.035f // الخلية والسماكة
        drawRoundRect(paper, Offset(x0, y0), Size(g, g), CornerRadius(cell * 0.28f)) // الورقة
        val p = progress.coerceIn(0f, 1f) // التقدم
        for (i in 1..2) { // الخطوط الداخلية تُرسم تدريجيًا
            drawLine(ink, Offset(x0 + cell * i, y0), Offset(x0 + cell * i, y0 + g * p), st * 0.7f) // عمودي
            drawLine(ink, Offset(x0, y0 + cell * i), Offset(x0 + g * p, y0 + cell * i), st * 0.7f) // أفقي
        }
        drawRoundRect(ink, Offset(x0, y0), Size(g, g), CornerRadius(cell * 0.28f), style = Stroke(st)) // الإطار
        if (p > 0.5f) { // الترس والرقم في النصف الثاني
            val k = (p - 0.5f) / 0.5f // تقدم المرحلة
            drawGear(Offset(x0 + cell * 1.5f, y0 + cell * 1.5f), cell * 0.40f * k, 10, accent, ink, gearRotation, stroke = st * 0.6f) // الترس في الخلية الوسطى
            drawNine(Rect(Offset(x0 + cell * 2.22f, y0 + cell * 0.14f), Size(cell * 0.56f, cell * 0.72f)), st * 1.25f, accent.copy(alpha = k)) // الرقم العريض في الخلية العليا اليمنى (بعيدًا عن برغي MMLab)
        }
    }
}
