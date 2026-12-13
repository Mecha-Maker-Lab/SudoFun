package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.produceState // حالة منتجة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.res.pluralStringResource // الجمع
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.unit.dp // الوحدات
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.game.Scoring // النقاط
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.common.SectionTitle // العنوان
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت
import kotlinx.coroutines.Dispatchers // الخيوط
import kotlinx.coroutines.withContext // تبديل الخيط

/** طريقة اللعب: الروبوت يشرح القواعد، ثم التحكم، ومعادلة النقاط، ودروس التقنيات التفاعلية. */
@Composable
fun HowToScreen(vm: MainViewModel, onBack: () -> Unit, onLesson: (Technique) -> Unit, onKids: () -> Unit) { // الشاشة
    val c = Sudo.colors // الألوان
    val available by produceState(emptySet<Technique>()) { value = withContext(Dispatchers.IO) { vm.c.lessons.all.map { it.technique }.toSet() } } // الدروس المتاحة
    ScreenFrame(vm, banner = false, top = { ScreenTopBar(stringResource(R.string.howto_title), onBack) }) { // الإطار
        RivetedCard(Modifier.fillMaxWidth()) { // القواعد
            Row(verticalAlignment = Alignment.CenterVertically) { // الرأس
                Robot(RobotMood.POINTING, Modifier.size(88.dp), description = robotDescription(RobotMood.POINTING)) // الروبوت يشرح
                Text(stringResource(R.string.howto_rules), style = MaterialTheme.typography.titleLarge, color = c.ink, modifier = Modifier.padding(start = Spacing.md)) // العنوان
            }
            listOf(R.string.howto_rule_1, R.string.howto_rule_2, R.string.howto_rule_3, R.string.howto_rule_4, R.string.howto_rule_diagonal, R.string.howto_rule_killer).forEachIndexed { i, r -> Text("${i + 1}. " + stringResource(r), style = MaterialTheme.typography.bodyLarge, color = c.ink, modifier = Modifier.padding(top = Spacing.sm)) } // القواعد
        }
        NavCard(DR.drawable.ic_child_care, stringResource(R.string.howto_kids_rules), null, onKids, Modifier.padding(top = Spacing.md)) // قواعد الأطفال
        SectionTitle(stringResource(R.string.howto_controls)) // التحكم
        Text(stringResource(R.string.howto_controls_desc), style = MaterialTheme.typography.bodyLarge, color = c.ink) // الشرح
        SectionTitle(stringResource(R.string.howto_scoring)) // النقاط
        RivetedCard(Modifier.fillMaxWidth()) { // المعادلة
            Text(stringResource(R.string.howto_scoring_formula), style = MaterialTheme.typography.bodyLarge, color = c.ink) // المعادلة
            Text(stringResource(R.string.howto_scoring_table), style = MaterialTheme.typography.titleSmall, color = c.ink, modifier = Modifier.padding(top = Spacing.md)) // الجدول
            Variant.entries.forEach { v -> v.levels.forEach { l -> // كل مستوى
                val name = if (v.isKids) stringResource(Names.variant(v)) else stringResource(Names.variant(v)) + " · " + stringResource(Names.level(l)) // الاسم
                val par = Scoring.parSeconds(v, l) / 60 // الدقائق المرجعية
                Text(stringResource(R.string.howto_scoring_row, name, Scoring.base(v, l), pluralStringResource(R.plurals.minutes, par, par)), style = MaterialTheme.typography.bodyMedium, color = c.inkMuted, modifier = Modifier.padding(top = 2.dp)) // السطر
            } }
        }
        SectionTitle(stringResource(R.string.howto_lessons)) // الدروس
        Text(stringResource(R.string.howto_lessons_desc), style = MaterialTheme.typography.bodyMedium, color = c.inkMuted, modifier = Modifier.padding(bottom = Spacing.sm)) // الوصف
        Column { Technique.entries.filter { it in available }.forEach { t -> NavCard(DR.drawable.ic_school, stringResource(Names.technique(t)), stringResource(Names.techniqueDesc(t)), { onLesson(t) }, Modifier.padding(bottom = Spacing.sm)) } } // الدروس المتاحة فقط
    }
}
