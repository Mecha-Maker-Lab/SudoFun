package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.activity.compose.LocalActivity // النشاط
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.LaunchedEffect // أثر
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.heading // عنوان
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.unit.dp // الوحدات
import com.google.android.play.core.review.ReviewManagerFactory // التقييم داخل التطبيق
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.Celebration // الاحتفال
import com.mmlab.sudofun.designsystem.component.OutlinePillButton // زر محدد
import com.mmlab.sudofun.designsystem.component.PillButton // زر رئيسي
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Achievement // الإنجازات
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت
import com.mmlab.sudofun.ui.nav.GameRoute // اللعب
import com.mmlab.sudofun.ui.nav.ResultRoute // النتيجة
import kotlinx.coroutines.flow.first // أول قيمة

/** يُطلب التقييم مرة واحدة على الأكثر في كل تشغيل. */
private object ReviewOnce { var asked = false } // العلم

/** شاشة الفوز: احتفال بالشرر والتروس، والنقاط، والأرقام القياسية، والشارات الجديدة. */
@Composable
fun ResultScreen(vm: MainViewModel, r: ResultRoute, onHome: () -> Unit, onNext: (GameRoute) -> Unit, onDaily: () -> Unit) { // الشاشة
    val c = Sudo.colors; val f = LocalFormats.current // الألوان والتنسيق
    val activity = LocalActivity.current // النشاط
    val variant = Variant.valueOf(r.variant); val level = Level.valueOf(r.level); val source = Source.valueOf(r.source) // اللغز
    LaunchedEffect(Unit) { // التقييم بعد لحظة إيجابية، وليس في الجلسة الأولى
        val s = vm.c.settings.current(); val wins = vm.c.progress.data.first().stats.entries.values.sumOf { it.wins } // الشروط
        if (!ReviewOnce.asked && s.firstSessionDone && wins >= 3 && activity != null) { // مرة واحدة
            ReviewOnce.asked = true // العلم
            val m = ReviewManagerFactory.create(activity) // المدير
            m.requestReviewFlow().addOnSuccessListener { info -> m.launchReviewFlow(activity, info) } // Play يقرر عرضه أو لا
        }
    }
    Box(Modifier.fillMaxSize()) { // الحاوية
        ScreenFrame(vm, banner = true) { // الإطار مع البانر
            Column(Modifier.fillMaxWidth().padding(top = Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally) { // الرأس
                Robot(RobotMood.HAPPY, Modifier.size(120.dp), description = robotDescription(RobotMood.HAPPY)) // الروبوت سعيد
                Text(stringResource(R.string.result_title), style = MaterialTheme.typography.headlineMedium, color = c.ink, modifier = Modifier.semantics { heading() }) // العنوان
                Text(if (variant.isKids) stringResource(Names.variant(variant)) else stringResource(R.string.game_title, stringResource(Names.variant(variant)), stringResource(Names.level(level))), style = MaterialTheme.typography.bodyLarge, color = c.inkMuted) // النمط
            }
            Spacer(Modifier.height(Spacing.md)) // فاصل
            RivetedCard(Modifier.fillMaxWidth()) { // الأرقام
                Line(stringResource(R.string.result_score), r.score.toString(), if (r.bestScore) stringResource(R.string.result_best) else null) // النقاط
                Line(stringResource(R.string.result_time), f.clock(r.timeMs), if (r.bestTime) stringResource(R.string.result_best) else null) // الوقت
                Line(stringResource(R.string.result_mistakes), r.mistakes.toString(), null) // الأخطاء
                Line(stringResource(R.string.result_hints), r.hints.toString(), null) // التلميحات
            }
            if (r.monthComplete) RivetedCard(Modifier.fillMaxWidth().padding(top = Spacing.md)) { Row(verticalAlignment = Alignment.CenterVertically) { SudoIcon(DR.drawable.ic_emoji_events, null, tint = c.accent); Text(stringResource(R.string.daily_month_complete), color = c.ink, modifier = Modifier.padding(start = Spacing.sm)) } } // كأس الشهر
            val badges = r.badges.split(',').filter { it.isNotBlank() }.mapNotNull { runCatching { Achievement.valueOf(it) }.getOrNull() } // الشارات الجديدة
            if (badges.isNotEmpty()) RivetedCard(Modifier.fillMaxWidth().padding(top = Spacing.md)) { // الشارات
                Text(stringResource(R.string.result_new_badges), style = MaterialTheme.typography.titleMedium, color = c.ink) // العنوان
                badges.forEach { b -> val (t, d) = Names.achievement(b); Row(Modifier.padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) { SudoIcon(DR.drawable.ic_workspace_premium, null, tint = c.accent); Column(Modifier.padding(start = Spacing.sm)) { Text(stringResource(t), color = c.ink, style = MaterialTheme.typography.bodyLarge); Text(stringResource(d), color = c.inkMuted, style = MaterialTheme.typography.bodySmall) } } } // كل شارة
            }
            Spacer(Modifier.height(Spacing.lg)) // فاصل
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) { // الأزرار
                when (source) { // حسب المصدر
                    Source.DAILY -> PillButton(stringResource(R.string.daily_title), onDaily, Modifier.fillMaxWidth(), icon = DR.drawable.ic_calendar_month) // التقويم
                    Source.ARCHIVE -> nextArchive(r.ref)?.let { id -> PillButton(stringResource(R.string.result_next), { onNext(GameRoute(variant.name, level.name, source.name, id)) }, Modifier.fillMaxWidth(), icon = DR.drawable.ic_play_arrow) } // التالي في الأرشيف
                    else -> PillButton(stringResource(R.string.result_next), { onNext(GameRoute(variant.name, level.name, Source.ENDLESS.name, fresh = true)) }, Modifier.fillMaxWidth(), icon = DR.drawable.ic_play_arrow) // لغز جديد
                }
                OutlinePillButton(stringResource(R.string.action_home), onHome, Modifier.fillMaxWidth(), icon = DR.drawable.ic_home) // الرئيسية
            }
            Spacer(Modifier.height(Spacing.lg)) // فاصل
        }
        Celebration(Modifier.fillMaxSize()) // الشرر والتروس (يحترم تقليل الحركة)
    }
}

/** معرّف اللغز التالي في الأرشيف (archive-LEVEL-i). */
private fun nextArchive(id: String?): String? { val parts = id?.split('-') ?: return null; val i = parts.last().toIntOrNull() ?: return null; return if (i < 100) parts.dropLast(1).joinToString("-") + "-" + (i + 1) else null } // التالي

/** سطر رقم في بطاقة النتيجة مع شارة "رقم قياسي" نصية. */
@Composable
private fun Line(label: String, value: String, badge: String?) { // السطر
    val c = Sudo.colors // الألوان
    Row(Modifier.fillMaxWidth().padding(vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) { // الصف
        Text(label, style = MaterialTheme.typography.bodyLarge, color = c.inkMuted, modifier = Modifier.weight(1f)) // التسمية
        if (badge != null) Text(badge, style = MaterialTheme.typography.labelLarge, color = c.success, modifier = Modifier.padding(end = Spacing.sm)) // رقم قياسي
        Text(value, style = MaterialTheme.typography.titleMedium, color = c.ink) // القيمة
    }
}
