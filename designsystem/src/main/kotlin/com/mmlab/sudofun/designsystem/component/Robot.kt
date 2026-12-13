package com.mmlab.sudofun.designsystem.component // حزمة المكوّنات

import androidx.compose.foundation.Canvas // لوحة الرسم
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.ui.Modifier // المعدّل
import androidx.compose.ui.geometry.CornerRadius // نصف قطر الزاوية
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.geometry.Size // حجم
import androidx.compose.ui.graphics.Color // لون
import androidx.compose.ui.graphics.Path // مسار
import androidx.compose.ui.graphics.StrokeCap // نهاية الخط
import androidx.compose.ui.graphics.drawscope.DrawScope // مساحة الرسم
import androidx.compose.ui.graphics.drawscope.Stroke // حد
import androidx.compose.ui.graphics.drawscope.scale // التحجيم
import androidx.compose.ui.graphics.drawscope.withTransform // تحويل
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.semantics // الدلالات
import com.mmlab.sudofun.designsystem.component.Geometry.drawGear // الترس
import com.mmlab.sudofun.designsystem.component.Geometry.drawRivet // البرغي
import com.mmlab.sudofun.designsystem.theme.Sudo // الألوان
import com.mmlab.sudofun.designsystem.theme.SudoColors // نوع الألوان
import com.mmlab.sudofun.designsystem.theme.SudoTheme // السمة

/** تعابير روبوت MMLab. */
enum class RobotMood { WAVING, SEARCHING, CONFUSED, HAPPY, POINTING } // تلويح، بحث، حيرة، فرح، إشارة

/**
 * روبوت MMLab بأسلوب هندسي مسطح (بلا تدرجات ولا ظلال). في SudoFun يحمل أداة السمة:
 * قلم رصاص (تقليدي)، فرشاة حبر (ياباني)، معداد (صيني)، قلم قصب (عربي).
 * @param mood التعبير. @param mirror عكس الاتجاه (مثلًا ليشير نحو الشعار في RTL).
 * @param wave زاوية إضافية لذراع التلويح/الإشارة (للحركة).
 */
@Composable
fun Robot(mood: RobotMood, modifier: Modifier = Modifier, description: String? = null, mirror: Boolean = false, wave: Float = 0f) { // الروبوت
    val c = Sudo.colors // الألوان
    Canvas(modifier.semantics { if (description != null) contentDescription = description }) { // الرسم
        val k = minOf(size.width / 200f, size.height / 240f) // مقياس اللوحة الافتراضية 200×240
        withTransform({ // التحويل
            translate((size.width - 200f * k) / 2, (size.height - 240f * k) / 2) // التوسيط
            scale(k, k, Offset.Zero) // التحجيم
            if (mirror) scale(-1f, 1f, Offset(100f, 120f)) // العكس الأفقي
        }) { drawRobot(mood, c, wave) } // رسم الروبوت
    }
}

/** يرسم الروبوت في لوحة 200×240. */
private fun DrawScope.drawRobot(mood: RobotMood, c: SudoColors, wave: Float) { // الرسم الفعلي
    val ink = c.ink; val body = c.surface; val acc = c.accent // الألوان
    val st = Stroke(3f, cap = StrokeCap.Round) // سماكة الحدود
    // الساقان والقدمان
    listOf(78f, 108f).forEach { x -> // لكل ساق
        drawRect(body, Offset(x, 190f), Size(14f, 26f)); drawRect(ink, Offset(x, 190f), Size(14f, 26f), style = st) // الساق
        drawRoundRect(ink, Offset(x - 6f, 214f), Size(26f, 10f), CornerRadius(5f)) // القدم
    }
    // الذراع اليمنى حسب التعبير (جهة المشاهد اليمنى)
    val shoulderR = Offset(142f, 124f) // الكتف
    val handR = when (mood) { // موضع اليد
        RobotMood.WAVING -> Offset(176f, 76f - wave) // مرفوعة للتلويح
        RobotMood.POINTING -> Offset(192f, 112f - wave * 0.3f) // ممدودة للإشارة
        RobotMood.HAPPY -> Offset(172f, 70f) // مرفوعة فرحًا
        RobotMood.CONFUSED -> Offset(150f, 46f) // تحك الرأس
        RobotMood.SEARCHING -> Offset(146f, 58f) // فوق العين كمن يبحث
    }
    drawLine(ink, shoulderR, handR, 9f, StrokeCap.Round); drawLine(body, shoulderR, handR, 4f, StrokeCap.Round) // الذراع
    drawCircle(acc, 7f, handR); drawCircle(ink, 7f, handR, style = st) // اليد
    if (mood == RobotMood.POINTING) drawLine(ink, handR, handR + Offset(10f, 0f), 4f, StrokeCap.Round) // الإصبع
    // الجسم مع ترس الصدر (شعار العائلة)
    drawRoundRect(body, Offset(60f, 110f), Size(80f, 82f), CornerRadius(12f)); drawRoundRect(ink, Offset(60f, 110f), Size(80f, 82f), CornerRadius(12f), style = st) // الجسم
    drawGear(Offset(100f, 150f), 16f, 8, acc, ink, 0f, stroke = 2.4f) // ترس الصدر
    drawRivet(Offset(68f, 118f), 2.4f, ink); drawRivet(Offset(132f, 118f), 2.4f, ink) // برغيان أعلى الجسم
    // الرقبة
    drawRect(ink, Offset(92f, 100f), Size(16f, 10f)) // الرقبة
    // الرأس
    drawRoundRect(body, Offset(52f, 34f), Size(96f, 68f), CornerRadius(18f)); drawRoundRect(ink, Offset(52f, 34f), Size(96f, 68f), CornerRadius(18f), style = st) // الرأس
    drawRivet(Offset(62f, 44f), 2.4f, ink); drawRivet(Offset(138f, 44f), 2.4f, ink) // برغيا الرأس
    drawLine(ink, Offset(100f, 34f), Offset(100f, 18f), 3f); drawCircle(acc, 6f, Offset(100f, 14f)); drawCircle(ink, 6f, Offset(100f, 14f), style = st) // الهوائي
    // العينان
    val look = if (mood == RobotMood.SEARCHING) 5f else 0f // النظر جانبًا عند البحث
    when (mood) { // حسب التعبير
        RobotMood.HAPPY -> listOf(80f, 120f).forEach { x -> drawArc(ink, 180f, 180f, false, Offset(x - 9f, 58f), Size(18f, 16f), style = Stroke(4f, cap = StrokeCap.Round)) } // عينان مبتسمتان
        RobotMood.CONFUSED -> { drawCircle(ink, 8f, Offset(80f, 64f)); drawCircle(ink, 5f, Offset(120f, 62f)); drawLine(ink, Offset(110f, 50f), Offset(130f, 46f), 3f, StrokeCap.Round) } // عين أصغر وحاجب مائل
        else -> listOf(80f, 120f).forEach { x -> drawCircle(ink, 8f, Offset(x + look, 64f)); drawCircle(body, 2.5f, Offset(x + look + 2.5f, 61f)) } // عينان مع لمعة
    }
    // الفم
    when (mood) { // حسب التعبير
        RobotMood.HAPPY -> drawArc(acc, 0f, 180f, true, Offset(82f, 76f), Size(36f, 18f)) // ابتسامة واسعة
        RobotMood.CONFUSED -> drawPath(Path().apply { moveTo(84f, 86f); quadraticTo(92f, 80f, 100f, 86f); quadraticTo(108f, 92f, 116f, 86f) }, ink, style = st) // فم متموج
        RobotMood.SEARCHING -> drawCircle(ink, 4f, Offset(100f + look, 87f), style = st) // فم صغير
        else -> drawArc(ink, 20f, 140f, false, Offset(84f, 74f), Size(32f, 18f), style = Stroke(3.5f, cap = StrokeCap.Round)) // ابتسامة
    }
    if (mood == RobotMood.CONFUSED) { // علامة استفهام بجوار الرأس
        drawArc(acc, 180f, 270f, false, Offset(160f, 14f), Size(18f, 18f), style = Stroke(4f, cap = StrokeCap.Round)); drawLine(acc, Offset(169f, 32f), Offset(169f, 38f), 4f, StrokeCap.Round); drawCircle(acc, 2.5f, Offset(169f, 46f)) // ؟
    }
    // الذراع اليسرى تحمل أداة السمة
    val shoulderL = Offset(58f, 124f); val handL = Offset(44f, 158f) // الكتف واليد
    drawLine(ink, shoulderL, handL, 9f, StrokeCap.Round); drawLine(body, shoulderL, handL, 4f, StrokeCap.Round) // الذراع
    drawTool(c, handL) // الأداة
    drawCircle(acc, 7f, handL); drawCircle(ink, 7f, handL, style = st) // اليد فوق الأداة
}

/** يرسم أداة الروبوت حسب السمة، ممسوكة عند اليد. */
private fun DrawScope.drawTool(c: SudoColors, hand: Offset) { // الأداة
    val ink = c.ink; val acc = c.accent; val body = c.surface; val st = Stroke(2.5f, cap = StrokeCap.Round) // الألوان
    when (c.theme) { // حسب السمة
        SudoTheme.TRADITIONAL -> { // قلم رصاص مائل
            val a = hand + Offset(-10f, -34f); val b = hand + Offset(8f, 30f) // طرفا القلم
            drawLine(ink, a, b, 11f, StrokeCap.Butt); drawLine(acc, a, b, 7f, StrokeCap.Butt) // الجسم
            val tip = b + Offset(3f, 11f) // السن
            drawPath(Path().apply { moveTo(b.x - 5f, b.y - 1f); lineTo(b.x + 5f, b.y + 2f); lineTo(tip.x, tip.y); close() }, body); drawPath(Path().apply { moveTo(b.x - 5f, b.y - 1f); lineTo(b.x + 5f, b.y + 2f); lineTo(tip.x, tip.y); close() }, ink, style = st) // الطرف الخشبي
            drawCircle(ink, 2f, tip) // الرصاص
            drawLine(ink, a, a + Offset(-1.5f, -6f), 11f, StrokeCap.Butt); drawLine(body, a + Offset(-0.5f, -2f), a + Offset(-1.2f, -5f), 6f, StrokeCap.Butt) // الممحاة
        }
        SudoTheme.JAPANESE -> { // فرشاة حبر
            val a = hand + Offset(-6f, -38f); val b = hand + Offset(4f, 22f) // المقبض
            drawLine(ink, a, b, 8f, StrokeCap.Round); drawLine(acc, a, b, 4f, StrokeCap.Round) // المقبض الخيزراني
            listOf(-0.3f, 0.3f).forEach { k -> drawLine(ink, a + (b - a) * (0.35f + k * 0.2f) + Offset(-4f, 0f), a + (b - a) * (0.35f + k * 0.2f) + Offset(4f, 0f), 1.5f) } // عُقد الخيزران
            val tuft = Path().apply { moveTo(b.x - 5f, b.y); quadraticTo(b.x - 4f, b.y + 14f, b.x + 2f, b.y + 22f); quadraticTo(b.x + 6f, b.y + 12f, b.x + 5f, b.y); close() } // الشعيرات
            drawPath(tuft, ink) // الشعيرات بالحبر
        }
        SudoTheme.CHINESE -> { // معداد
            val tl = hand + Offset(-30f, -18f); val w = 40f; val h = 46f // الإطار
            drawRect(body, tl, Size(w, h)); drawRect(ink, tl, Size(w, h), style = st) // الإطار
            drawLine(ink, tl + Offset(0f, 14f), tl + Offset(w, 14f), 2f) // العارضة
            for (i in 0 until 4) { val x = tl.x + 7f + i * 9f; drawLine(ink, Offset(x, tl.y + 2f), Offset(x, tl.y + h - 2f), 1.5f) // الأعمدة
                drawOval(acc, Offset(x - 4f, tl.y + 4f + (i % 2) * 2f), Size(8f, 5f)) // خرزة علوية
                for (k in 0 until 2 + i % 2) drawOval(if (k == 0) acc else body, Offset(x - 4f, tl.y + 18f + k * 7f), Size(8f, 5f)) // خرزات سفلية
                for (k in 0 until 2 + i % 2) drawOval(ink, Offset(x - 4f, tl.y + 18f + k * 7f), Size(8f, 5f), style = Stroke(1.2f)) } // حدود الخرز
        }
        SudoTheme.ARABIC -> { // قلم قصب بسن مائل ودواة صغيرة
            val a = hand + Offset(-12f, -36f); val b = hand + Offset(6f, 26f) // طرفا القلم
            drawLine(ink, a, b, 9f, StrokeCap.Round); drawLine(acc, a, b, 5f, StrokeCap.Round) // القصبة
            val nib = Path().apply { moveTo(b.x - 4f, b.y - 2f); lineTo(b.x + 4f, b.y); lineTo(b.x + 6f, b.y + 12f); lineTo(b.x - 2f, b.y + 8f); close() } // السن المقطوع بزاوية
            drawPath(nib, body); drawPath(nib, ink, style = st) // الرسم
            drawLine(ink, b + Offset(1f, 2f), b + Offset(3f, 9f), 1.2f) // شق السن
            val pot = hand + Offset(-34f, 22f) // الدواة
            drawRoundRect(body, pot, Size(18f, 16f), CornerRadius(4f)); drawRoundRect(ink, pot, Size(18f, 16f), CornerRadius(4f), style = st); drawRect(ink, pot + Offset(3f, -3f), Size(12f, 4f)) // الدواة
        }
    }
}

/** يرسم مختبر Mecha Maker Lab: مبنى بسقف مسنّن ومدخنة (الدخان يُرسم منفصلًا). */
fun DrawScope.drawLab(c: SudoColors, origin: Offset, w: Float) { // المختبر
    val h = w * 0.6f; val st = Stroke(w * 0.015f) // الأبعاد
    val x = origin.x; val y = origin.y // نقطة الأصل (أسفل اليسار)
    drawRect(c.surface, Offset(x, y - h), Size(w, h)); drawRect(c.ink, Offset(x, y - h), Size(w, h), style = st) // الجسم
    val roof = Path().apply { moveTo(x, y - h); repeat(3) { i -> val sx = x + i * w / 3; lineTo(sx + w / 6, y - h - w * 0.14f); lineTo(sx + w / 3, y - h) }; close() } // سقف مسنّن (ثلاث قمم)
    drawPath(roof, c.accent); drawPath(roof, c.ink, style = st) // السقف
    drawRect(c.surface, Offset(x + w * 0.74f, y - h - w * 0.32f), Size(w * 0.1f, w * 0.26f)); drawRect(c.ink, Offset(x + w * 0.74f, y - h - w * 0.32f), Size(w * 0.1f, w * 0.26f), style = st) // المدخنة
    drawRect(c.accent, Offset(x + w * 0.42f, y - h * 0.42f), Size(w * 0.16f, h * 0.42f)); drawRect(c.ink, Offset(x + w * 0.42f, y - h * 0.42f), Size(w * 0.16f, h * 0.42f), style = st) // الباب
    listOf(0.12f, 0.70f).forEach { fx -> drawRoundRect(c.accentSoft, Offset(x + w * fx, y - h * 0.8f), Size(w * 0.18f, h * 0.26f), CornerRadius(w * 0.02f)); drawRoundRect(c.ink, Offset(x + w * fx, y - h * 0.8f), Size(w * 0.18f, h * 0.26f), CornerRadius(w * 0.02f), style = st) } // نافذتان
    drawGear(Offset(x + w * 0.5f, y - h * 0.68f), w * 0.09f, 10, c.accent, c.ink, 0f, stroke = w * 0.012f) // ترس الواجهة
}

/** نقطة خروج الدخان من المدخنة بالنسبة إلى أصل المختبر. */
fun labChimneyTop(origin: Offset, w: Float) = Offset(origin.x + w * 0.79f, origin.y - w * 0.6f - w * 0.32f) // أعلى المدخنة

/** لون شفاف للدخان. */
fun smokeColor(c: SudoColors): Color = c.inkMuted.copy(alpha = 0.35f) // رمادي شفاف
