package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.clickable // النقر
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.ColumnScope // نطاق العمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.heightIn // حد الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.layout.widthIn // حد العرض
import androidx.compose.foundation.rememberScrollState // التمرير
import androidx.compose.foundation.verticalScroll // تمرير عمودي
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.semantics.Role // الدور
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.BannerAd // البانر

/**
 * شاشة قابلة للتمرير بعرض محدود على الأجهزة اللوحية، مع بانر اختياري في الأسفل
 * (البانر فقط في الرئيسية والإحصاءات والأرشيف والتقويم اليومي والنتيجة، ولا يظهر على اللوحة أبدًا).
 */
@Composable
fun ScreenFrame(vm: MainViewModel, banner: Boolean, top: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) { // الإطار
    val ads by vm.ads.collectAsStateWithLifecycle() // حالة الإعلانات
    Column(Modifier.fillMaxSize()) { // العمود
        top() // شريط العنوان
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) { // التمرير
            Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(horizontal = Spacing.screen, vertical = Spacing.sm), content = content) // المحتوى
        }
        if (banner) BannerAd(ads.banner, vm.c.ads) // البانر (ينطوي دون اتصال أو بعد الشراء)
    }
}

/** بطاقة قابلة للنقر: أيقونة وعنوان ووصف وسهم (معكوس في RTL). */
@Composable
fun NavCard(icon: Int, title: String, subtitle: String?, onClick: () -> Unit, modifier: Modifier = Modifier) { // البطاقة
    val c = Sudo.colors // الألوان
    RivetedCard(modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) { // البطاقة
        Row(Modifier.heightIn(min = Spacing.touch), verticalAlignment = Alignment.CenterVertically) { // الصف
            SudoIcon(icon, null, Modifier.size(28.dp), tint = c.accent) // الأيقونة
            Column(Modifier.weight(1f).padding(horizontal = Spacing.md), verticalArrangement = Arrangement.Center) { // النصوص
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.ink) // العنوان
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = c.inkMuted) // الوصف
            }
            SudoIcon(DR.drawable.ic_chevron_right, null, tint = c.inkMuted) // السهم
        }
    }
}
