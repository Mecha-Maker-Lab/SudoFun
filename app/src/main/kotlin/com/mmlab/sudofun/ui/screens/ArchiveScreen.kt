package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.border // الحد
import androidx.compose.foundation.clickable // النقر
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.ExperimentalLayoutApi // تجريبي
import androidx.compose.foundation.layout.FlowRow // صف ملتف
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.shape.RoundedCornerShape // زوايا
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.produceState // حالة منتجة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.res.pluralStringResource // الجمع
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.Role // الدور
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.data.SavedGames // الألعاب
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.GearProgressBar // شريط التقدم
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.Radii // الزوايا
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.LoadingState // التحميل
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.nav.GameRoute // اللعب
import kotlinx.coroutines.Dispatchers // الخيوط
import kotlinx.coroutines.withContext // تبديل الخيط

/** أرشيف 100 لغز موثّق لكل مستوى مع تقدم كل لغز (محلول، قيد الحل، لم يبدأ). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArchiveScreen(vm: MainViewModel, level: Level, onBack: () -> Unit, onPlay: (GameRoute) -> Unit) { // الشاشة
    val c = Sudo.colors // الألوان
    val list by produceState<List<Puzzle>?>(null, level) { value = withContext(Dispatchers.IO) { vm.c.archive.byLevel[level].orEmpty() } } // القراءة من الأصول خارج الخيط الرئيسي
    val progress by vm.c.progress.data.collectAsStateWithLifecycle(null) // التقدم
    val saved by vm.c.games.data.collectAsStateWithLifecycle(SavedGames()) // الجارية
    ScreenFrame(vm, banner = true, top = { ScreenTopBar(stringResource(R.string.archive_title) + " · " + stringResource(Names.level(level)), onBack) }) { // الإطار
        val items = list // القائمة
        if (items == null) { LoadingState(); return@ScreenFrame } // التحميل
        val solved = items.count { progress?.archiveSolved?.contains(it.id) == true } // المحلول
        GearProgressBar(solved, items.size, label = pluralStringResource(R.plurals.puzzles_solved, solved, solved)) // التقدم بتروس متشابكة
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(vertical = Spacing.md)) { // الشبكة
            items.forEachIndexed { i, p -> // كل لغز
                val done = progress?.archiveSolved?.contains(p.id) == true; val going = saved.games.containsKey(p.id) && !done // الحالة
                val state = stringResource(when { done -> R.string.archive_solved; going -> R.string.archive_in_progress; else -> R.string.archive_open }) // نص الحالة
                val label = stringResource(R.string.archive_puzzle, i + 1) + ", " + state // الوصف
                Box(Modifier.size(56.dp).background(if (done) c.accentSoft else c.surface, RoundedCornerShape(Radii.field)).border(if (going) 2.dp else 1.dp, if (going) c.accent else c.border, RoundedCornerShape(Radii.field)) // البلاطة
                    .clickable(role = Role.Button) { onPlay(GameRoute(Variant.CLASSIC.name, level.name, Source.ARCHIVE.name, p.id)) }.semantics(mergeDescendants = true) { contentDescription = label }, contentAlignment = Alignment.Center) { // النقر
                    Text((i + 1).toString(), style = MaterialTheme.typography.titleMedium, color = c.ink) // الرقم
                    if (done) SudoIcon(DR.drawable.ic_check_circle, null, Modifier.size(16.dp).align(Alignment.TopEnd).padding(2.dp), tint = c.success) // علامة الحل (شكل مع اللون)
                    if (going) SudoIcon(DR.drawable.ic_edit, null, Modifier.size(16.dp).align(Alignment.TopEnd).padding(2.dp), tint = c.accent) // قيد الحل
                }
            }
        }
    }
}

