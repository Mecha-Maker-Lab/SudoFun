package com.mmlab.sudofun.ui // حزمة الواجهة

import androidx.compose.animation.core.Animatable // قيمة متحركة
import androidx.compose.animation.core.LinearEasing // منحنى خطي
import androidx.compose.animation.core.tween // حركة زمنية
import androidx.compose.foundation.Canvas // الرسم
import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.clickable // النقر
import androidx.compose.foundation.interaction.MutableInteractionSource // مصدر التفاعل
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.offset // الإزاحة
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.LaunchedEffect // أثر
import androidx.compose.runtime.remember // تذكر
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.draw.alpha // الشفافية
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.graphics.drawscope.translate // إزاحة الرسم
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.unit.dp // الوحدات
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.component.AppSymbol // الشعار
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.component.drawLab // المختبر
import com.mmlab.sudofun.designsystem.component.labChimneyTop // المدخنة
import com.mmlab.sudofun.designsystem.component.smokeColor // لون الدخان
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.designsystem.theme.Motion // الحركة
import kotlinx.coroutines.launch // تشغيل

/**
 * الشاشة الافتتاحية المتحركة بعد شاشة النظام (نفس لون الخلفية، بلا وميض):
 * يظهر المختبر ← يتصاعد الدخان ← يشير الروبوت ← الشعار و"by MMLab". المجموع ≤ 1.5 ثانية، والنقر يتخطى.
 * مع تقليل الحركة: يظهر الشعار مباشرة لفترة قصيرة.
 */
@Composable
fun AnimatedSplash(onDone: () -> Unit) { // الشاشة
    val c = Sudo.colors // الألوان
    val reduced = Sudo.reducedMotion // تقليل الحركة
    val t = remember { Animatable(if (reduced) 1f else 0f) } // التقدم من 0 إلى 1
    val desc = stringResource(R.string.app_name) // الوصف
    LaunchedEffect(Unit) { // التشغيل
        if (reduced) { kotlinx.coroutines.delay(300) } else t.animateTo(1f, tween(Motion.SPLASH_TOTAL, easing = LinearEasing)) // الحركة كاملة
        onDone() // الانتهاء
    }
    val p = t.value // التقدم
    fun seg(a: Float, b: Float) = ((p - a) / (b - a)).coerceIn(0f, 1f) // تقدم مقطع
    Box(Modifier.fillMaxSize().background(c.background).clickable(remember { MutableInteractionSource() }, null) { onDone() }.semantics { contentDescription = desc }, contentAlignment = Alignment.Center) { // الخلفية = لون شاشة النظام
        val lab = seg(0f, 0.25f); val smoke = seg(0.2f, 0.55f); val robot = seg(0.45f, 0.7f); val logo = seg(0.68f, 0.95f) // المراحل
        Canvas(Modifier.size(220.dp).alpha(1f - logo)) { // المختبر والدخان
            val w = size.width * 0.7f; val origin = Offset((size.width - w) / 2, size.height * 0.9f) // الموضع
            if (lab > 0f) { translate(top = (1f - lab) * 30f) { drawLab(c, origin, w) } } // ظهور المختبر من الأسفل
            val top = labChimneyTop(origin, w) // أعلى المدخنة
            repeat(3) { i -> val k = (smoke - i * 0.2f).coerceIn(0f, 1f); if (k > 0f) drawCircle(smokeColor(c).copy(alpha = 0.35f * (1f - k)), 8f + 14f * k, Offset(top.x + 6f * i, top.y - 50f * k - i * 6f)) } // دخان يتصاعد ويتلاشى
        }
        if (robot > 0f && logo < 1f) Robot(RobotMood.POINTING, Modifier.size(110.dp).offset(x = 70.dp, y = 30.dp).alpha(robot * (1f - logo))) // الروبوت يشير
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(logo)) { // الشعار
            AppSymbol(Modifier.size(120.dp), gearRotation = 90f * logo) // الرمز مع دوران الترس
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = c.ink, modifier = Modifier.padding(top = 8.dp)) // الاسم
            Text(stringResource(R.string.by_mmlab), style = MaterialTheme.typography.labelLarge, color = c.inkMuted) // by MMLab
        }
    }
}
