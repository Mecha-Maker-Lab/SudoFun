package com.mmlab.sudofun.designsystem.component // حزمة المكوّنات

import androidx.annotation.DrawableRes // معرّف رسم
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.material3.Icon // أيقونة Material
import androidx.compose.material3.LocalContentColor // لون المحتوى الحالي
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.ui.Modifier // المعدّل
import androidx.compose.ui.graphics.Color // اللون
import androidx.compose.ui.res.painterResource // تحميل الرسم
import androidx.compose.ui.unit.dp // الوحدة

/** أيقونة من Material Symbols Rounded المضمّنة (الاتجاهية منعكسة تلقائيًا في RTL). */
@Composable
fun SudoIcon(@DrawableRes id: Int, contentDescription: String?, modifier: Modifier = Modifier.size(24.dp), tint: Color = LocalContentColor.current) { // الأيقونة
    Icon(painterResource(id), contentDescription, modifier, tint) // الرسم
}
