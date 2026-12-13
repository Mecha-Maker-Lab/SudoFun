package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.PrimaryScrollableTabRow // شريط التبويب
import androidx.compose.material3.Tab // تبويب
import androidx.compose.material3.TabRowDefaults // افتراضيات التبويب
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset // مؤشر
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableIntStateOf // حالة
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.component.MeterBar // شريط النسبة
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.LoadingState // التحميل
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.RobotState // الحالة الفارغة
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط

/** الإحصاءات: لكل نمط (كلاسيكي، أطفال، قطري، Killer) ولكل مستوى، مع أفضل وقت وأفضل نقاط. */
@Composable
fun StatsScreen(vm: MainViewModel) { // الشاشة
    val c = Sudo.colors; val f = LocalFormats.current // الألوان والتنسيق
    val progress by vm.c.progress.data.collectAsStateWithLifecycle(null) // التقدم
    var tab by rememberSaveable { mutableIntStateOf(0) } // التبويب
    val groups = listOf(listOf(Variant.CLASSIC), listOf(Variant.KIDS4, Variant.KIDS6), listOf(Variant.DIAGONAL), listOf(Variant.KILLER)) // المجموعات
    val titles = listOf(R.string.variant_classic, R.string.variant_kids, R.string.variant_diagonal, R.string.variant_killer) // العناوين
    ScreenFrame(vm, banner = true, top = { // الإطار
        Column { ScreenTopBar(stringResource(R.string.stats_title)); PrimaryScrollableTabRow(selectedTabIndex = tab, containerColor = c.background, contentColor = c.ink, edgePadding = Spacing.md, indicator = { TabRowDefaults.PrimaryIndicator(Modifier.tabIndicatorOffset(tab), color = c.accent) }) { titles.forEachIndexed { i, t -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(t)) }, selectedContentColor = c.ink, unselectedContentColor = c.inkMuted) } } } // التبويبات
    }) {
        val p = progress // التقدم
        if (p == null) { LoadingState(); return@ScreenFrame } // التحميل
        val entries = groups[tab].flatMap { v -> v.levels.map { l -> Triple(v, l, p.stats[v, l]) } } // الصفوف
        if (entries.all { it.third.played == 0 }) { RobotState(stringResource(R.string.stats_empty), RobotMood.SEARCHING); return@ScreenFrame } // فارغة
        entries.forEach { (v, l, s) -> // كل مستوى
            RivetedCard(Modifier.fillMaxWidth().padding(bottom = Spacing.sm)) { // البطاقة
                Text(if (v.isKids) stringResource(Names.variant(v)) else stringResource(Names.level(l)), style = MaterialTheme.typography.titleMedium, color = c.ink) // العنوان
                StatLine(stringResource(R.string.stats_played), s.played.toString()) // الملعوبة
                StatLine(stringResource(R.string.stats_wins), s.wins.toString()) // الانتصارات
                StatLine(stringResource(R.string.stats_win_rate), stringResource(R.string.percent, s.winRate)) // النسبة
                MeterBar(s.winRate / 100f, Modifier.fillMaxWidth().padding(vertical = Spacing.xs)) // شريط النسبة
                StatLine(stringResource(R.string.stats_best_time), s.bestTimeMs?.let { f.clock(it) } ?: stringResource(R.string.stats_none)) // أفضل وقت
                StatLine(stringResource(R.string.stats_best_score), if (s.bestScore > 0) s.bestScore.toString() else stringResource(R.string.stats_none)) // أفضل نقاط
                StatLine(stringResource(R.string.stats_streak), s.currentStreak.toString()) // السلسلة الحالية
                StatLine(stringResource(R.string.stats_longest), s.longestStreak.toString()) // أطول سلسلة
            }
        }
    }
}

/** سطر إحصاء. */
@Composable
private fun StatLine(label: String, value: String) { // السطر
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, style = MaterialTheme.typography.bodyMedium, color = Sudo.colors.inkMuted); Text(value, style = MaterialTheme.typography.bodyLarge, color = Sudo.colors.ink) } // التسمية والقيمة
}

