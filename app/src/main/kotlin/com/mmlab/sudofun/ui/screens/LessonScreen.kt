package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.heightIn // حد الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.layout.widthIn // حد العرض
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // توفير قيمة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableIntStateOf // حالة
import androidx.compose.runtime.produceState // حالة منتجة
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.platform.LocalLayoutDirection // الاتجاه
import androidx.compose.ui.platform.LocalView // العرض
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.LiveRegionMode // المنطقة الحية
import androidx.compose.ui.semantics.liveRegion // المنطقة الحية
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.unit.LayoutDirection // الاتجاه
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.audio.Sfx // الأصوات
import com.mmlab.sudofun.designsystem.component.OutlinePillButton // زر
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.logic.LogicSolver // المحلّل (للمرشحين)
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Grid // الشبكة
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.LoadingState // التحميل
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.RobotState // الحالة
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت
import com.mmlab.sudofun.ui.game.Board // اللوحة
import com.mmlab.sudofun.ui.game.BoardHighlight // التظليل
import com.mmlab.sudofun.ui.game.BoardModel // النموذج
import kotlinx.coroutines.Dispatchers // الخيوط
import kotlinx.coroutines.withContext // تبديل الخيط

/** درس تفاعلي: وضعية حقيقية بالمرشحين، التقنية مظلّلة، واللاعب يجد رقم الخلية المنقّطة. */
@Composable
fun LessonScreen(vm: MainViewModel, technique: Technique, onBack: () -> Unit) { // الشاشة
    val c = Sudo.colors // الألوان
    val view = LocalView.current // للاهتزاز
    val settings by vm.settings.collectAsStateWithLifecycle() // الإعدادات
    val lesson by produceState<com.mmlab.sudofun.domain.lesson.Lesson?>(null) { value = withContext(Dispatchers.IO) { vm.c.lessons.forTechnique(technique) } } // الدرس
    var answer by rememberSaveable { mutableIntStateOf(0) } // آخر إجابة (0 لا شيء)
    val name = stringResource(Names.technique(technique)) // الاسم
    ScreenFrame(vm, banner = false, top = { ScreenTopBar(stringResource(R.string.lesson_title, name), onBack) }) { // الإطار
        val l = lesson // الدرس
        if (l == null) { if (vm.c.lessons.all.isEmpty()) LoadingState() else RobotState(stringResource(R.string.lesson_unavailable), RobotMood.CONFUSED); return@ScreenFrame } // غير متاح
        val grid = l.variant.grid // الشبكة
        val cand = LogicSolver(grid, l.cages, l.values, l.removed).cand // المرشحون
        val done = answer == l.target.digit // انتهى؟
        val values = if (done) l.values.toMutableList().also { it[l.target.cell] = l.target.digit } else l.values // القيم بعد الحل
        val notes = List(grid.size * grid.size) { i -> if (values[i] == 0) cand[i] else 0 } // الملاحظات
        val area = (if (technique == Technique.CAGE_COMBINATION) l.step.houses.flatMap { l.cages.getOrNull(it)?.cells.orEmpty() } else l.step.houses.flatMap { grid.houses.getOrNull(it)?.toList().orEmpty() }).toSet() // المنطقة
        RivetedCard(Modifier.fillMaxWidth()) { // الشرح
            Row(verticalAlignment = Alignment.CenterVertically) { // الصف
                Robot(if (done) RobotMood.HAPPY else RobotMood.POINTING, Modifier.size(64.dp), description = robotDescription(if (done) RobotMood.HAPPY else RobotMood.POINTING)) // الروبوت
                Text(stringResource(Names.techniqueDesc(technique)), style = MaterialTheme.typography.bodyLarge, color = c.ink, modifier = Modifier.padding(start = Spacing.md)) // الشرح
            }
            Text(when { done -> stringResource(R.string.lesson_done, name); answer != 0 -> stringResource(R.string.lesson_try_again); else -> stringResource(R.string.lesson_task) }, style = MaterialTheme.typography.titleSmall, color = if (answer != 0 && !done) c.error else c.ink, modifier = Modifier.padding(top = Spacing.sm).semantics { liveRegion = LiveRegionMode.Polite }) // المهمة أو النتيجة
        }
        Board(BoardModel(grid, values, l.values, notes, cages = l.cages), selected = l.target.cell, onSelect = {}, modifier = Modifier.fillMaxWidth().widthIn(max = Spacing.boardMax).padding(vertical = Spacing.md), highlight = BoardHighlight(area, l.step.pattern.toSet() + l.step.eliminations.map { it.cell }, l.target.cell), enabled = false) // اللوحة (للعرض: الإجابة من أزرار الأرقام)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { // الأرقام من اليسار
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { for (row in (1..grid.size).chunked(if (grid.size > 6) 5 else grid.size)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) { // صفان للتسعة حتى يبلغ كل زر الحجم الآمن
                for (d in row) OutlinePillButton(d.toString(), { answer = d; vm.settings.value?.let { s -> vm.c.feedback.on(if (d == l.target.digit) Sfx.WIN else Sfx.ERROR, s, view) } }, Modifier.weight(1f).heightIn(min = Spacing.gameTouch), enabled = !done, minHeight = Spacing.gameTouch) // زر الرقم
                if (row.size < 5 && grid.size > 6) Spacer(Modifier.weight((5 - row.size).toFloat())) // محاذاة الصف الثاني
            } }
        }
    }
}
