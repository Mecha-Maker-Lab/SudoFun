package com.mmlab.sudofun.designsystem.component // حزمة المكوّنات

import androidx.compose.animation.core.LinearEasing // منحنى خطي
import androidx.compose.animation.core.animateFloat // قيمة متحركة
import androidx.compose.animation.core.animateFloatAsState // حركة نحو قيمة
import androidx.compose.animation.core.infiniteRepeatable // تكرار لا نهائي
import androidx.compose.animation.core.rememberInfiniteTransition // انتقال لا نهائي
import androidx.compose.animation.core.tween // حركة بمدة
import androidx.compose.foundation.Canvas // لوحة رسم
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.layout.width // العرض
import androidx.compose.foundation.selection.toggleable // قابل للتبديل
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // النص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة الحالة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدّل
import androidx.compose.ui.geometry.CornerRadius // نصف قطر الزاوية
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.geometry.Size // حجم
import androidx.compose.ui.graphics.StrokeCap // نهاية الخط
import androidx.compose.ui.graphics.drawscope.Stroke // حد
import androidx.compose.ui.platform.LocalLayoutDirection // اتجاه التخطيط
import androidx.compose.ui.semantics.ProgressBarRangeInfo // معلومات التقدم
import androidx.compose.ui.semantics.Role // الدور
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.progressBarRangeInfo // معلومات التقدم
import androidx.compose.ui.semantics.semantics // دلالات TalkBack
import androidx.compose.ui.unit.LayoutDirection // الاتجاه
import androidx.compose.ui.unit.dp // الوحدة
import com.mmlab.sudofun.designsystem.component.Geometry.drawGear // رسم الترس
import com.mmlab.sudofun.designsystem.theme.Sudo // الألوان
import com.mmlab.sudofun.designsystem.theme.Motion // الحركة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات

/** مؤشر التحميل: ترس يدور. */
@Composable
fun GearLoader(modifier: Modifier = Modifier.size(48.dp), description: String? = null) { // المؤشر
    val c = Sudo.colors // الألوان
    val reduced = Sudo.reducedMotion // الحركة متوقفة؟
    val angle by rememberInfiniteTransition(label = "gear").animateFloat(0f, 360f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "angle") // زاوية الدوران
    Canvas(modifier.semantics { if (description != null) contentDescription = description }) { // الرسم
        drawGear(center, size.minDimension / 2.2f, 10, c.accent, c.ink, if (reduced) 0f else angle) // الترس
    }
}

/**
 * شريط التقدم بترسين متشابكين: ترس صغير يدور مع التقدم بجانب شريط، والنص مثل 2/5.
 * @param done المنجز. @param total الكل.
 */
@Composable
fun GearProgressBar(done: Int, total: Int, modifier: Modifier = Modifier, label: String? = null) { // الشريط
    val c = Sudo.colors // الألوان
    val target = if (total == 0) 0f else done.toFloat() / total // النسبة
    val p by animateFloatAsState(target, if (Sudo.reducedMotion) tween(0) else Motion.settle(), label = "progress") // حركة استقرار
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl // الاتجاه
    Row(modifier.semantics(mergeDescendants = true) { progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f); if (label != null) contentDescription = label }, verticalAlignment = Alignment.CenterVertically) { // الصف
        Canvas(Modifier.size(28.dp, 20.dp)) { // الترسان المتشابكان
            val r1 = size.height * 0.42f; val r2 = r1 * 0.7f // نصفا القطرين
            val c1 = Offset(r1, size.height / 2); val c2 = Offset(r1 * 2 + r2 * 0.75f, size.height / 2 - r2 * 0.4f) // المركزان
            drawGear(c1, r1, 9, c.accent, c.ink, p * 360f, stroke = 1.2.dp.toPx(), star = false) // الترس الكبير
            drawGear(c2, r2, 7, c.surface, c.ink, -p * 360f * (r1 / r2) + 20f, stroke = 1.2.dp.toPx(), star = false) // الصغير يدور عكسيًا
        }
        Box(Modifier.width(Spacing.sm)) // مسافة
        Canvas(Modifier.weight(1f).height(8.dp)) { // الشريط
            val rad = CornerRadius(size.height / 2) // كبسولة
            drawRoundRect(c.surface, cornerRadius = rad) // الخلفية
            val w = size.width * p // عرض التقدم
            drawRoundRect(c.accent, topLeft = Offset(if (rtl) size.width - w else 0f, 0f), size = Size(w, size.height), cornerRadius = rad) // التقدم من جهة البداية
            drawRoundRect(c.border, cornerRadius = rad, style = Stroke(1.dp.toPx())) // الحد
        }
        Box(Modifier.width(Spacing.sm)) // مسافة
        Text("$done/$total", style = MaterialTheme.typography.labelMedium, color = c.ink) // النص بأرقام لاتينية
    }
}

/**
 * المفتاح الميكانيكي: ذراع تتحرك من جهة إلى أخرى بنابض "استقرار"، والمقبض ترس صغير.
 * الحالة واضحة دون لون وحده: المقبض يحمل علامة ✓ عند التشغيل.
 */
@Composable
fun MechanicalSwitch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true, contentDescription: String? = null) { // المفتاح
    val c = Sudo.colors // الألوان
    val pos by animateFloatAsState(if (checked) 1f else 0f, if (Sudo.reducedMotion) tween(0) else Motion.settle(), label = "arm") // موضع الذراع
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl // الاتجاه
    Box(
        modifier.size(56.dp, 48.dp) // هدف لمس 48dp
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription } // الوصف
            .then(if (onCheckedChange != null) Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange) else Modifier), // قابل للتبديل بلوحة المفاتيح أيضًا (null: الأب يتولى النقر)
        contentAlignment = Alignment.Center, // التوسيط
    ) {
        Canvas(Modifier.size(52.dp, 28.dp)) { // الرسم
            val h = size.height; val track = CornerRadius(h / 2) // الأبعاد
            drawRoundRect(if (checked) c.accentSoft else c.surface, cornerRadius = track) // المجرى
            drawRoundRect(if (enabled) c.border else c.inkMuted, cornerRadius = track, style = Stroke(1.dp.toPx())) // حد المجرى
            val start = h / 2; val end = size.width - h / 2 // طرفا الحركة
            val x = if (rtl) end - (end - start) * pos else start + (end - start) * pos // موضع المقبض
            val pivot = Offset(if (rtl) end else start, h / 2) // محور الذراع
            drawLine(c.inkMuted, pivot, Offset(x, h / 2), 2.dp.toPx(), StrokeCap.Round) // الذراع الميكانيكية
            drawGear(Offset(x, h / 2), h * 0.42f, 8, if (checked) c.accent else c.surface, c.ink, pos * 90f, stroke = 1.2.dp.toPx(), star = false) // المقبض ترس
            if (checked) { // علامة التشغيل
                val s = h * 0.16f // حجم العلامة
                drawLine(c.onAccent, Offset(x - s, h / 2), Offset(x - s * 0.2f, h / 2 + s * 0.8f), 1.6.dp.toPx(), StrokeCap.Round) // ضلع قصير
                drawLine(c.onAccent, Offset(x - s * 0.2f, h / 2 + s * 0.8f), Offset(x + s, h / 2 - s * 0.7f), 1.6.dp.toPx(), StrokeCap.Round) // ضلع طويل
            }
        }
    }
}

/** شريط تقدم أفقي صغير مُعاد الاستخدام في الإحصاءات (بلا ترس). */
@Composable
fun MeterBar(fraction: Float, modifier: Modifier = Modifier.fillMaxWidth().height(10.dp)) { // الشريط
    val c = Sudo.colors // الألوان
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl // الاتجاه
    Canvas(modifier) { // الرسم
        val rad = CornerRadius(size.height / 2) // كبسولة
        drawRoundRect(c.surface, cornerRadius = rad) // الخلفية
        val w = size.width * fraction.coerceIn(0f, 1f) // العرض
        drawRoundRect(c.accent, topLeft = Offset(if (rtl) size.width - w else 0f, 0f), size = Size(w, size.height), cornerRadius = rad) // القيمة
        drawRoundRect(c.border, cornerRadius = rad, style = Stroke(1.dp.toPx())) // الحد
    }
}

