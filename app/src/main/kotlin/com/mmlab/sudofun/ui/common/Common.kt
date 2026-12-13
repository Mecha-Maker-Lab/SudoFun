package com.mmlab.sudofun.ui.common // مكوّنات الواجهة المشتركة

import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.heightIn // حد أدنى للارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.layout.sizeIn // حدود الحجم
import androidx.compose.foundation.layout.width // العرض
import androidx.compose.material3.AlertDialog // الحوار
import androidx.compose.material3.IconButton // زر أيقونة
import androidx.compose.material3.LocalContentColor // لون المحتوى
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // توفير قيمة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.draw.alpha // الشفافية
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.heading // عنوان
import androidx.compose.ui.semantics.stateDescription // وصف الحالة
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.text.style.TextAlign // محاذاة النص
import androidx.compose.ui.unit.Dp // وحدة
import androidx.compose.ui.unit.dp // الوحدات
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.GearLoader // مؤشر التحميل
import com.mmlab.sudofun.designsystem.component.InkTextButton // زر نصي
import com.mmlab.sudofun.designsystem.component.OutlinePillButton // زر محدد
import com.mmlab.sudofun.designsystem.component.PillButton // زر رئيسي
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.PillShape // الكبسولة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.ui.RewardMode // وضع المكافأة

/** شريط العنوان: زر رجوع اختياري (معكوس في RTL) وعنوان بدلالة "عنوان" لقارئ الشاشة. */
@Composable
fun ScreenTopBar(title: String, onBack: (() -> Unit)? = null, actions: @Composable () -> Unit = {}) { // الشريط
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = Spacing.xs), verticalAlignment = Alignment.CenterVertically) { // الصف
        if (onBack != null) IconButton(onClick = onBack, modifier = Modifier.size(Spacing.touch)) { SudoIcon(DR.drawable.ic_arrow_back, stringResource(R.string.action_back)) } // الرجوع
        else Spacer(Modifier.width(Spacing.md - Spacing.xs)) // محاذاة العنوان
        Text(title, style = MaterialTheme.typography.titleLarge, color = Sudo.colors.ink, modifier = Modifier.weight(1f).semantics { heading() }) // العنوان
        actions() // إجراءات إضافية
    }
}

/** عنوان قسم. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) { // العنوان
    Text(text, style = MaterialTheme.typography.titleMedium, color = Sudo.colors.ink, modifier = modifier.padding(top = Spacing.lg, bottom = Spacing.sm).semantics { heading() }) // النص
}

/** حالة التحميل: ترس يدور مع نص. */
@Composable
fun LoadingState(text: String = stringResource(R.string.state_loading), modifier: Modifier = Modifier) { // التحميل
    Column(modifier.fillMaxSize().padding(Spacing.xl), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { // التوسيط
        GearLoader(Modifier.size(56.dp), description = text) // المؤشر
        Spacer(Modifier.height(Spacing.md)) // فاصل
        Text(text, style = MaterialTheme.typography.bodyLarge, color = Sudo.colors.inkMuted, textAlign = TextAlign.Center) // النص
    }
}

/** حالة فارغة أو خطأ: الروبوت بتعبير مناسب مع نص وزر اختياري. */
@Composable
fun RobotState(text: String, mood: RobotMood, modifier: Modifier = Modifier, action: String? = null, onAction: (() -> Unit)? = null) { // الحالة
    Column(modifier.fillMaxWidth().padding(Spacing.xl), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { // التوسيط
        Robot(mood, Modifier.size(120.dp), description = robotDescription(mood)) // الروبوت
        Spacer(Modifier.height(Spacing.md)) // فاصل
        Text(text, style = MaterialTheme.typography.bodyLarge, color = Sudo.colors.ink, textAlign = TextAlign.Center) // النص
        if (action != null && onAction != null) { Spacer(Modifier.height(Spacing.md)); PillButton(action, onAction) } // الزر
    }
}

/** وصف الروبوت لقارئ الشاشة. */
@Composable
fun robotDescription(mood: RobotMood): String = stringResource(when (mood) { RobotMood.WAVING -> R.string.cd_robot_waving; RobotMood.SEARCHING -> R.string.cd_robot_searching; RobotMood.CONFUSED -> R.string.cd_robot_confused; RobotMood.HAPPY -> R.string.cd_robot_happy; RobotMood.POINTING -> R.string.cd_robot_pointing }) // الوصف

/** حوار تأكيد قبل الإجراءات المدمّرة. */
@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) { // الحوار
    AlertDialog( // الحوار
        onDismissRequest = onDismiss, // الإغلاق
        title = { Text(title) }, text = { Text(text) }, // العنوان والنص
        confirmButton = { PillButton(confirm, onClick = { onDismiss(); onConfirm() }) }, // التأكيد
        dismissButton = { InkTextButton(stringResource(R.string.action_cancel), onClick = onDismiss) }, // الإلغاء
        containerColor = Sudo.colors.surface, // السطح
    )
}

/** زر أداة في شريط اللعب: أيقونة فوق نص، بهدف لمس كبير، وحالة تفعيل ظاهرة بالشكل لا باللون وحده. */
@Composable
fun ToolButton(icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, active: Boolean = false, badge: String? = null, stateText: String? = null, minSize: Dp = Spacing.gameTouch) { // الزر
    val c = Sudo.colors // الألوان
    Box(modifier.sizeIn(minWidth = minSize, minHeight = minSize), contentAlignment = Alignment.Center) { // الحاوية
        androidx.compose.material3.TextButton(onClick = onClick, enabled = enabled, modifier = Modifier.sizeIn(minWidth = minSize, minHeight = minSize).semantics { if (stateText != null) stateDescription = stateText }) { // الزر
            CompositionLocalProvider(LocalContentColor provides if (active) c.accent else c.ink) { // اللون
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(if (enabled) 1f else 0.38f)) { // العمود
                    Box { // الأيقونة مع الشارة
                        SudoIcon(icon, null) // الأيقونة
                        if (badge != null) Text(badge, style = MaterialTheme.typography.labelSmall, color = c.onAccent, modifier = Modifier.align(Alignment.TopEnd).padding(start = 18.dp).background(c.accent, PillShape).padding(horizontal = 4.dp)) // العدد
                    }
                    Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, textDecoration = if (active) androidx.compose.ui.text.style.TextDecoration.Underline else null) // النص (مسطّر عند التفعيل)
                }
            }
        }
    }
}

/**
 * زر مكافأة: بإعلان أو مجانًا (بعد الشراء أو في الجلسة الأولى)، أو معطّل دون اتصال مع تلميح نصي.
 */
@Composable
fun RewardButton(adText: String, freeText: String, mode: RewardMode, onClick: () -> Unit, modifier: Modifier = Modifier) { // الزر
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) { // العمود
        when (mode) { // حسب الوضع
            RewardMode.FREE -> PillButton(freeText, onClick, Modifier.fillMaxWidth()) // مجاني
            RewardMode.AD -> OutlinePillButton(adText, onClick, Modifier.fillMaxWidth(), icon = DR.drawable.ic_smart_display) // بإعلان
            RewardMode.OFFLINE -> { OutlinePillButton(adText, {}, Modifier.fillMaxWidth(), enabled = false, icon = DR.drawable.ic_smart_display); Text(stringResource(R.string.ad_offline), style = MaterialTheme.typography.bodySmall, color = Sudo.colors.inkMuted, modifier = Modifier.padding(top = Spacing.xs)) } // معطّل مع السبب
        }
    }
}
