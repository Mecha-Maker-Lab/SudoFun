package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.ExperimentalLayoutApi // تجريبي
import androidx.compose.foundation.layout.FlowRow // صف ملتف
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.layout.width // العرض
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.draw.alpha // الشفافية
import androidx.compose.ui.res.pluralStringResource // الجمع
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.text.style.TextAlign // المحاذاة
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.progress.Achievement // الإنجازات
import com.mmlab.sudofun.domain.progress.Daily // اليومي
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.common.SectionTitle // عنوان القسم
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت
import java.time.LocalDate // التاريخ

/** خزانة الكؤوس: كأس لكل شهر يومي مكتمل بزخرفة السمة، والشارات المحلية (مكتسبة أو مقفلة). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrophiesScreen(vm: MainViewModel, onBack: () -> Unit) { // الشاشة
    val c = Sudo.colors; val f = LocalFormats.current // الألوان والتنسيق
    val progress by vm.c.progress.data.collectAsStateWithLifecycle(null) // التقدم
    val done = progress?.dailyDone.orEmpty().mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet() // الأيام
    val months = Daily.completedMonths(done) // الأشهر المكتملة
    val owned = progress?.achievements.orEmpty() // الشارات
    ScreenFrame(vm, banner = false, top = { ScreenTopBar(stringResource(R.string.trophies_title), onBack) }) { // الإطار
        SectionTitle(stringResource(R.string.trophies_months)) // الأشهر
        if (months.isEmpty()) Row(verticalAlignment = Alignment.CenterVertically) { Robot(RobotMood.SEARCHING, Modifier.size(72.dp), description = robotDescription(RobotMood.SEARCHING)); Text(stringResource(R.string.trophies_empty), color = c.inkMuted, modifier = Modifier.padding(start = Spacing.md)) } // فارغة
        else FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) { // الكؤوس
            months.forEachIndexed { i, m -> val label = f.monthYear(m); Column(Modifier.width(96.dp).semantics(mergeDescendants = true) { contentDescription = label }, horizontalAlignment = Alignment.CenterHorizontally) { TrophyBadge(Modifier.size(80.dp), i); Text(label, style = MaterialTheme.typography.labelMedium, color = c.ink, textAlign = TextAlign.Center) } } // كل كأس
        }
        SectionTitle(stringResource(R.string.trophies_badges) + " · " + pluralStringResource(R.plurals.badges_count, Achievement.entries.size, owned.size, Achievement.entries.size)) // الشارات
        Achievement.entries.forEach { a -> // كل شارة
            val has = a in owned; val (t, d) = Names.achievement(a) // الحالة
            RivetedCard(Modifier.fillMaxWidth().padding(bottom = Spacing.sm)) { // البطاقة
                Row(verticalAlignment = Alignment.CenterVertically) { // الصف
                    SudoIcon(if (has) DR.drawable.ic_workspace_premium else DR.drawable.ic_lock, null, tint = if (has) c.accent else c.inkMuted) // الأيقونة (قفل أو شارة: شكل لا لون فقط)
                    Column(Modifier.weight(1f).padding(horizontal = Spacing.md).alpha(if (has) 1f else 0.75f)) { Text(stringResource(t), style = MaterialTheme.typography.titleSmall, color = c.ink); Text(stringResource(d), style = MaterialTheme.typography.bodySmall, color = c.inkMuted) } // النصوص
                    Text(stringResource(if (has) R.string.badge_unlocked else R.string.badge_locked), style = MaterialTheme.typography.labelMedium, color = if (has) c.success else c.inkMuted) // الحالة نصًا
                }
            }
        }
    }
}
