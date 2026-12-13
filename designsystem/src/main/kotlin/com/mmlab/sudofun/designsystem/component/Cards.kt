package com.mmlab.sudofun.designsystem.component // حزمة المكوّنات

import androidx.compose.foundation.BorderStroke // حد
import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.border // الحد
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.ColumnScope // نطاق العمود
import androidx.compose.foundation.layout.PaddingValues // الحشو
import androidx.compose.foundation.layout.defaultMinSize // حد أدنى للحجم
import androidx.compose.foundation.layout.padding // الحشو
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.material3.Button // زر
import androidx.compose.material3.ButtonDefaults // إعدادات الأزرار
import androidx.compose.material3.OutlinedButton // زر محدد
import androidx.compose.material3.Text // نص
import androidx.compose.material3.TextButton // زر نصي
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.ui.Modifier // المعدّل
import androidx.compose.ui.draw.clip // القص
import androidx.compose.ui.draw.drawWithContent // الرسم فوق المحتوى
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.text.style.TextAlign // محاذاة
import androidx.compose.ui.unit.dp // الوحدة
import com.mmlab.sudofun.designsystem.component.Geometry.drawRivet // رسم البرغي
import com.mmlab.sudofun.designsystem.theme.Sudo // الوصول للألوان
import com.mmlab.sudofun.designsystem.theme.PillShape // شكل الكبسولة
import com.mmlab.sudofun.designsystem.theme.Radii // الأقطار
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import androidx.compose.foundation.shape.RoundedCornerShape // زوايا مستديرة

/**
 * البطاقة ذات البراغي: حواف مستقيمة وحد حبري رفيع وبرغيان في الزاويتين العلويتين فقط، بلا ظل.
 */
@Composable
fun RivetedCard(modifier: Modifier = Modifier, contentPadding: PaddingValues = PaddingValues(Spacing.lg), kids: Boolean = false, content: @Composable ColumnScope.() -> Unit) { // البطاقة
    val c = Sudo.colors // الألوان
    val shape = RoundedCornerShape(if (kids) Radii.kidsCard else Radii.card) // الشكل (أكثر استدارة للأطفال)
    Column( // عمود المحتوى
        modifier = modifier // المعدّل الخارجي
            .clip(shape) // قص الزوايا
            .background(c.surface) // السطح
            .border(BorderStroke(Spacing.borderThin, c.border), shape) // الحد الحبري
            .drawWithContent { // البراغي فوق المحتوى
                drawContent() // المحتوى أولًا
                val r = Spacing.rivet.toPx() / 2 // نصف القطر
                val inset = 10.dp.toPx() // البعد عن الزاوية
                drawRivet(Offset(inset, inset), r, c.rivet) // البرغي الأيسر
                drawRivet(Offset(size.width - inset, inset), r, c.rivet) // البرغي الأيمن
            }
            .padding(contentPadding), // الحشو الداخلي
        content = content, // المحتوى
    )
}

/** عنصر قائمة صغير: حد رفيع بلا براغي. */
@Composable
fun PlainCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) { // البطاقة البسيطة
    val c = Sudo.colors // الألوان
    val shape = RoundedCornerShape(Radii.field) // الشكل
    Column(modifier.clip(shape).background(c.surface).border(Spacing.borderThin, c.border, shape), content = content) // بلا براغي
}

/** الزر الأساسي: كبسولة باللون المميّز مع حد حبري رفيع. */
@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Int? = null, minHeight: androidx.compose.ui.unit.Dp = Spacing.touch) { // الزر
    val c = Sudo.colors // الألوان
    Button( // زر Material
        onClick = onClick, enabled = enabled, shape = PillShape, // الشكل
        modifier = modifier.defaultMinSize(minHeight = minHeight), // هدف لمس 48dp على الأقل
        border = BorderStroke(Spacing.borderThin, c.border), // الحد الحبري
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp), // بلا ظل
        colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent, disabledContainerColor = c.surface, disabledContentColor = c.inkMuted), // الألوان
        contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.sm), // الحشو
    ) {
        if (icon != null) { SudoIcon(icon, null, Modifier.size(18.dp)); Box(Modifier.size(Spacing.sm)) } // أيقونة اختيارية
        Text(text, style = androidx.compose.material3.MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) // النص
    }
}

/** الزر الثانوي: كبسولة محددة بالحبر. */
@Composable
fun OutlinePillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Int? = null, minHeight: androidx.compose.ui.unit.Dp = Spacing.touch) { // الزر
    val c = Sudo.colors // الألوان
    OutlinedButton( // زر محدد
        onClick = onClick, enabled = enabled, shape = PillShape, modifier = modifier.defaultMinSize(minHeight = minHeight), // الشكل والحجم
        border = BorderStroke(Spacing.borderThin, if (enabled) c.border else c.inkMuted), // الحد
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink, disabledContentColor = c.inkMuted), // الألوان
        contentPadding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.sm), // الحشو
    ) {
        if (icon != null) { SudoIcon(icon, null, Modifier.size(18.dp)); Box(Modifier.size(Spacing.sm)) } // أيقونة
        Text(text, style = androidx.compose.material3.MaterialTheme.typography.labelLarge) // النص
    }
}

/** زر نصي بسيط بلون الحبر. */
@Composable
fun InkTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) { // الزر
    TextButton(onClick = onClick, enabled = enabled, modifier = modifier.defaultMinSize(minHeight = Spacing.touch), colors = ButtonDefaults.textButtonColors(contentColor = Sudo.colors.ink)) { // زر نصي
        Text(text, style = androidx.compose.material3.MaterialTheme.typography.labelLarge) // النص
    }
}
