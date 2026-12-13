package com.mmlab.sudofun.ui.game // حزمة شاشة اللعب

import androidx.activity.compose.LocalActivity // النشاط الحالي
import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.border // الحد
import androidx.compose.foundation.clickable // النقر
import androidx.compose.foundation.focusable // قابلية التركيز
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.BoxWithConstraints // صندوق بقياسات
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.heightIn // حد الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.safeDrawingPadding // حواف الشاشة
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.layout.widthIn // حد العرض
import androidx.compose.foundation.rememberScrollState // التمرير
import androidx.compose.foundation.verticalScroll // تمرير عمودي
import androidx.compose.material3.AlertDialog // الحوار
import androidx.compose.material3.IconButton // زر أيقونة
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // توفير قيمة
import androidx.compose.runtime.DisposableEffect // أثر مع تنظيف
import androidx.compose.runtime.LaunchedEffect // أثر
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.remember // تذكر
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.draw.alpha // الشفافية
import androidx.compose.ui.focus.FocusRequester // طالب التركيز
import androidx.compose.ui.focus.focusRequester // ربط التركيز
import androidx.compose.ui.input.key.Key // المفاتيح
import androidx.compose.ui.input.key.KeyEventType // نوع الحدث
import androidx.compose.ui.input.key.key // المفتاح
import androidx.compose.ui.input.key.onPreviewKeyEvent // التقاط لوحة المفاتيح
import androidx.compose.ui.input.key.type // النوع
import androidx.compose.ui.platform.LocalLayoutDirection // الاتجاه
import androidx.compose.ui.platform.LocalView // العرض (للاهتزاز وإبقاء الشاشة)
import androidx.compose.ui.res.pluralStringResource // الجمع
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.Role // الدور
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.liveRegion // منطقة حية
import androidx.compose.ui.semantics.LiveRegionMode // نمطها
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.text.font.FontWeight // سماكة الخط
import androidx.compose.ui.text.style.TextAlign // المحاذاة
import androidx.compose.ui.text.style.TextDecoration // تسطير
import androidx.compose.ui.unit.LayoutDirection // الاتجاه
import androidx.compose.ui.unit.dp // الوحدات
import androidx.compose.ui.unit.sp // وحدة الخط
import androidx.lifecycle.Lifecycle // دورة الحياة
import androidx.lifecycle.compose.LifecycleEventEffect // أثر دورة الحياة
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.InkTextButton // زر نصي
import com.mmlab.sudofun.designsystem.component.OutlinePillButton // زر محدد
import com.mmlab.sudofun.designsystem.component.PillButton // زر رئيسي
import com.mmlab.sudofun.designsystem.component.RivetedCard // بطاقة
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.PillShape // الكبسولة
import com.mmlab.sudofun.designsystem.theme.Radii // الزوايا
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.game.GameEngine // المحرك
import com.mmlab.sudofun.domain.game.GameState // الحالة
import com.mmlab.sudofun.domain.game.HintResult // التلميح
import com.mmlab.sudofun.domain.game.Limits // الحدود
import com.mmlab.sudofun.domain.game.Status // حالة الجولة
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.UiMessage // الرسائل
import com.mmlab.sudofun.ui.common.ConfirmDialog // التأكيد
import com.mmlab.sudofun.ui.common.KidsSymbol // صور الأطفال
import com.mmlab.sudofun.ui.common.LoadingState // التحميل
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.RewardButton // زر المكافأة
import com.mmlab.sudofun.ui.common.RobotState // حالة الروبوت
import com.mmlab.sudofun.ui.common.ToolButton // زر الأداة
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت
import com.mmlab.sudofun.ui.nav.ResultRoute // النتيجة

/** شاشة اللعب: اللوحة في الأعلى ثم الأدوات ثم صف الأرقام (وفي الوضع الأفقي اللوحة على جانب). */
@Composable
fun GameScreen(vm: GameViewModel, main: MainViewModel, onBack: () -> Unit, onWon: (ResultRoute) -> Unit, onLesson: (Technique) -> Unit) { // الشاشة
    val ui by vm.ui.collectAsStateWithLifecycle() // الحالة
    val ads by main.ads.collectAsStateWithLifecycle() // الإعلانات
    val view = LocalView.current // العرض
    val activity = LocalActivity.current // النشاط (للإعلان بمكافأة)
    val focus = remember { FocusRequester() } // التركيز للوحة المفاتيح
    var confirmRestart by rememberSaveable { mutableStateOf(false) } // تأكيد الإعادة
    val fail: (Int) -> Unit = { main.message(UiMessage(it)) } // رسالة فشل الإعلان
    LaunchedEffect(Unit) { vm.eventFlow.collect { e -> when (e) { is GameEvent.Play -> main.c.feedback.on(e.sfx, vm.ui.value.settings, view); is GameEvent.Message -> main.message(UiMessage(e.text)); is GameEvent.Won -> onWon(e.route) } } } // الأحداث
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { vm.pause() } // إيقاف تلقائي في الخلفية
    DisposableEffect(view) { view.keepScreenOn = true; onDispose { view.keepScreenOn = false } } // إبقاء الشاشة أثناء اللعب فقط
    LaunchedEffect(ui.loading) { if (!ui.loading) runCatching { focus.requestFocus() } } // التركيز للوحة المفاتيح
    val g = ui.game // الجولة
    Box(Modifier.fillMaxSize().background(Sudo.colors.background).safeDrawingPadding().focusRequester(focus).focusable().onPreviewKeyEvent { e -> if (e.type != KeyEventType.KeyDown) false else keyboard(e.key, vm) }) { // الحاوية مع لوحة المفاتيح
        when { // الحالات
            ui.loading -> Column { GameTopBar(ui, onBack, null); LoadingState(stringResource(R.string.preparing)) } // التحضير
            ui.error || g == null -> Column { GameTopBar(ui, onBack, null); RobotState(stringResource(R.string.preparing_error), RobotMood.CONFUSED, action = stringResource(R.string.action_retry), onAction = vm::load) } // الخطأ
            else -> GameLayout(ui, g, vm, onBack) // اللعب
        }
    }
    if (g != null && ui.hint != null) HintSheet(ui, g, vm, onLesson) // التلميح
    if (g != null && ui.hintOffer) AlertDialog( // التلميح الإضافي
        onDismissRequest = vm::closeHint, containerColor = Sudo.colors.surface, // الإغلاق
        title = { Text(stringResource(R.string.hint_title)) }, // العنوان
        text = { Text(stringResource(R.string.hint_none_left)) }, // النص
        confirmButton = { if (GameEngine.canUnlockExtraHint(g)) RewardButton(stringResource(R.string.hint_extra_ad), stringResource(R.string.hint_extra_free), ads.reward, { main.reward(activity, fail) { vm.unlockExtraHint() } }) }, // المكافأة
        dismissButton = { InkTextButton(stringResource(R.string.action_close), vm::closeHint) }, // الإغلاق
    )
    if (g?.status == Status.FAILED) FailedDialog(g, ads.reward, onSecond = { main.reward(activity, fail) { vm.secondChance() } }, onRestart = vm::restart, onHome = onBack) // انتهت الأخطاء
    if (confirmRestart) ConfirmDialog(stringResource(R.string.confirm_restart_title), stringResource(R.string.confirm_restart_desc), stringResource(R.string.action_restart), vm::restart) { confirmRestart = false } // تأكيد الإعادة
    if (ui.paused && g?.status == Status.PLAYING) PausedOverlay(vm::resume, onRestart = { confirmRestart = true }) // التوقف
}

/** معالجة لوحة المفاتيح الخارجية: الأسهم والأرقام وBackspace وN للملاحظات. */
private fun keyboard(k: Key, vm: GameViewModel): Boolean { // المعالجة
    val digits = mapOf(Key.One to 1, Key.Two to 2, Key.Three to 3, Key.Four to 4, Key.Five to 5, Key.Six to 6, Key.Seven to 7, Key.Eight to 8, Key.Nine to 9, Key.NumPad1 to 1, Key.NumPad2 to 2, Key.NumPad3 to 3, Key.NumPad4 to 4, Key.NumPad5 to 5, Key.NumPad6 to 6, Key.NumPad7 to 7, Key.NumPad8 to 8, Key.NumPad9 to 9) // الأرقام
    when (k) { // حسب المفتاح
        Key.DirectionUp -> vm.move(-1, 0); Key.DirectionDown -> vm.move(1, 0) // أعلى وأسفل
        Key.DirectionLeft -> vm.move(0, -1); Key.DirectionRight -> vm.move(0, 1) // يسار ويمين (اللوحة LTR دائمًا)
        Key.Backspace, Key.Delete -> vm.erase() // المحو
        Key.N -> vm.toggleNotes() // الملاحظات
        else -> { val d = digits[k] ?: return false; val n = vm.ui.value.game?.puzzle?.grid?.size ?: 9; if (d <= n) vm.input(d) } // رقم
    }
    return true // عولج
}

/** شريط العنوان: الرجوع والعنوان والإيقاف المؤقت. */
@Composable
private fun GameTopBar(ui: GameUi, onBack: () -> Unit, onPause: (() -> Unit)?) { // الشريط
    val g = ui.game // الجولة
    val title = when { g == null -> ""; g.puzzle.source == Source.DAILY -> stringResource(R.string.game_daily_title, stringResource(Names.level(g.puzzle.level))); g.puzzle.variant.isKids -> stringResource(Names.variant(g.puzzle.variant)); else -> stringResource(R.string.game_title, stringResource(Names.variant(g.puzzle.variant)), stringResource(Names.level(g.puzzle.level))) } // العنوان
    com.mmlab.sudofun.ui.common.ScreenTopBar(title, onBack) { if (onPause != null) IconButton(onPause, Modifier.size(Spacing.touch)) { SudoIcon(DR.drawable.ic_pause, stringResource(R.string.tool_pause)) } } // الشريط
}

/** الترتيب حسب الاتجاه: عمودي في الهاتف، وجانبي عندما يكون العرض أكبر من الارتفاع. */
@Composable
private fun GameLayout(ui: GameUi, g: GameState, vm: GameViewModel, onBack: () -> Unit) { // الترتيب
    BoxWithConstraints(Modifier.fillMaxSize()) { // القياس
        val wide = maxWidth > maxHeight && maxWidth >= 560.dp // أفقي
        if (wide) Row(Modifier.fillMaxSize().padding(Spacing.md), horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) { // صف
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) { BoardArea(ui, g, vm, Modifier.widthIn(max = Spacing.boardMax)) } // اللوحة على جانب
            Column(Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) { // الأدوات
                GameTopBar(ui, onBack, vm::pause); InfoRow(ui, g); Tools(ui, g, vm); NumberPad(ui, g, vm) // العناصر
            }
        } else Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) { // عمود
            GameTopBar(ui, onBack, vm::pause); InfoRow(ui, g) // الأعلى
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = Spacing.md), contentAlignment = Alignment.Center) { BoardArea(ui, g, vm, Modifier.widthIn(max = Spacing.boardMax)) } // اللوحة
            Tools(ui, g, vm); NumberPad(ui, g, vm); Spacer(Modifier.height(Spacing.sm)) // الأدوات والأرقام
        }
    }
}

/** اللوحة مع تظليل التلميح. */
@Composable
private fun BoardArea(ui: GameUi, g: GameState, vm: GameViewModel, modifier: Modifier) { // اللوحة
    val check = g.rules.instantCheck // الفحص الفوري
    val model = BoardModel(g.puzzle.grid, g.values, g.puzzle.givens, g.notes, wrong = if (check) g.values.indices.filter { g.isWrong(it) }.toSet() else emptySet(), conflicts = g.conflicts(), cages = g.puzzle.cages, pictures = g.puzzle.variant.isKids && ui.settings.kidsPictures) // النموذج
    Board(model, ui.selected, vm::select, modifier, highlight = ui.hint?.let { hintHighlight(it, g) } ?: BoardHighlight(), sameDigit = ui.activeDigit, enabled = ui.playable) // اللوحة
}

/** خلايا تظليل التلميح: المنطقة أولًا، ثم النمط بعد الشرح. */
fun hintHighlight(h: HintUi, g: GameState): BoardHighlight = when (val r = h.result) { // التظليل
    is HintResult.WrongCell -> BoardHighlight(target = r.cell) // الخلية الخاطئة
    is HintResult.Reveal -> BoardHighlight(target = r.cell) // الخلية
    is HintResult.Logical -> { // الخطوة المنطقية
        val s = r.step; val grid = g.puzzle.grid // الخطوة
        val area = if (s.technique == Technique.CAGE_COMBINATION) s.houses.flatMap { g.puzzle.cages.getOrNull(it)?.cells.orEmpty() }.toSet() else s.houses.flatMap { grid.houses.getOrNull(it)?.toList().orEmpty() }.toSet() // البيوت أو القفص
        val target = s.placements.firstOrNull()?.cell ?: -1 // الهدف
        if (h.explained) BoardHighlight(area, s.pattern.toSet() + s.eliminations.map { it.cell }, target) else BoardHighlight(area, emptySet(), target) // حسب المرحلة
    }
}

/** صف المعلومات: الأخطاء والمؤقت والتلميحات المتبقية (نص دائمًا مع اللون). */
@Composable
private fun InfoRow(ui: GameUi, g: GameState) { // الصف
    val c = Sudo.colors; val f = LocalFormats.current // الألوان والتنسيق
    Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.xs), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { // الصف
        if (g.rules.instantCheck) Text(if (g.rules.mistakeLimit) stringResource(R.string.game_mistakes, g.mistakes, Limits.MAX_MISTAKES) else stringResource(R.string.game_mistakes_off, g.mistakes), style = MaterialTheme.typography.labelLarge, color = if (g.mistakes > 0) c.error else c.inkMuted, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) else Spacer(Modifier.size(1.dp)) // الأخطاء
        val left = Limits.FREE_HINTS + (if (g.extraHintUnlocked) 1 else 0) - g.hintsUsed // التلميحات المتبقية
        Text(pluralStringResource(R.plurals.hints_left, left.coerceAtLeast(0), left.coerceAtLeast(0)), style = MaterialTheme.typography.labelLarge, color = c.inkMuted) // التلميحات
        if (ui.settings.showTimer) Text(stringResource(R.string.game_time, f.clock(g.elapsedMs)), style = MaterialTheme.typography.labelLarge, color = c.inkMuted) // المؤقت
    }
}

/** شريط الأدوات. */
@Composable
private fun Tools(ui: GameUi, g: GameState, vm: GameViewModel) { // الأدوات
    val left = (Limits.FREE_HINTS + (if (g.extraHintUnlocked) 1 else 0) - g.hintsUsed).coerceAtLeast(0) // المتبقي
    Row(Modifier.fillMaxWidth().padding(horizontal = Spacing.sm), horizontalArrangement = Arrangement.SpaceEvenly) { // الصف
        ToolButton(DR.drawable.ic_undo, stringResource(R.string.tool_undo), vm::undo, enabled = g.history.isNotEmpty()) // تراجع
        ToolButton(DR.drawable.ic_redo, stringResource(R.string.tool_redo), vm::redo, enabled = g.redo.isNotEmpty()) // إعادة
        ToolButton(DR.drawable.ic_ink_eraser, stringResource(R.string.tool_erase), vm::erase) // محو
        ToolButton(DR.drawable.ic_edit, stringResource(R.string.tool_notes), vm::toggleNotes, active = ui.notesMode, stateText = stringResource(if (ui.notesMode) R.string.tool_notes_on else R.string.tool_notes_off)) // الملاحظات
        if (!g.puzzle.variant.isKids) ToolButton(DR.drawable.ic_auto_fix_high, stringResource(R.string.tool_auto_notes), vm::autoNotes) // تلقائية
        ToolButton(DR.drawable.ic_lightbulb, stringResource(R.string.tool_hint), vm::requestHint, badge = left.toString()) // تلميح
    }
}

/** صف الأرقام مع العدد المتبقي، ويخفت الزر عند اكتمال الرقم. */
@Composable
private fun NumberPad(ui: GameUi, g: GameState, vm: GameViewModel) { // الأرقام
    val c = Sudo.colors; val n = g.puzzle.grid.size // الألوان والحجم
    val kids = g.puzzle.variant.isKids; val pictures = kids && ui.settings.kidsPictures // الأطفال
    val minH = if (kids) Spacing.kidsTouch + 8.dp else Spacing.gameTouch + 8.dp // الارتفاع
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { // 1 إلى 9 من اليسار دائمًا
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = Spacing.sm, vertical = Spacing.xs)) { // نقيس العرض المتاح
        val perRow = if (maxWidth >= (Spacing.gameTouch + 4.dp) * n) n else (n + 1) / 2 // صف واحد إن اتسع وإلا صفان حتى لا يقل الزر عن الحجم الآمن
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { for (row in (1..n).chunked(perRow)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) { // الصفوف
            for (d in row) { // كل رقم
                val left = g.remaining(d); val active = ui.activeDigit == d // المتبقي والنشاط
                val name = if (pictures) stringResource(R.string.cd_picture, d) + " " + stringResource(Names.kidsPicture(d)) else stringResource(R.string.cd_digit, d) // الاسم
                val state = if (left == 0) stringResource(R.string.cd_digit_done) else pluralStringResource(R.plurals.remaining_digits, left, left) // الحالة
                Column(Modifier.weight(1f).heightIn(min = minH).border(if (active) 2.5.dp else 1.dp, if (active) c.accent else c.border, androidx.compose.foundation.shape.RoundedCornerShape(if (kids) Radii.kidsCard else Radii.field)).background(if (active) c.accentSoft else c.surface, androidx.compose.foundation.shape.RoundedCornerShape(if (kids) Radii.kidsCard else Radii.field)) // الإطار
                    .clickable(role = Role.Button, onClickLabel = name) { vm.digit(d) }.semantics(mergeDescendants = true) { contentDescription = "$name, $state" }.alpha(if (left == 0) 0.38f else 1f).padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { // النقر والوصف
                    if (pictures) KidsSymbol(d, Modifier.size(36.dp)) else Text(d.toString(), fontSize = if (n <= 6) 30.sp else 26.sp, fontWeight = FontWeight.SemiBold, color = c.accent, textDecoration = if (active) TextDecoration.Underline else null) // الرقم أو الصورة
                    Text(left.toString(), style = MaterialTheme.typography.labelSmall, color = c.inkMuted) // المتبقي
                }
            }
            if (row.size < perRow) Spacer(Modifier.weight((perRow - row.size).toFloat())) // محاذاة الصف الأقصر
        } }
        }
    }
}

/** لوح التلميح: انظر ← الشرح ← الحل، مع رابط الدرس. */
@Composable
private fun HintSheet(ui: GameUi, g: GameState, vm: GameViewModel, onLesson: (Technique) -> Unit) { // التلميح
    val h = ui.hint ?: return; val c = Sudo.colors // التلميح
    val sep = stringResource(R.string.list_sep) // الفاصل
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) { // في الأسفل فوق الأرقام
        RivetedCard(Modifier.fillMaxWidth().widthIn(max = 640.dp).padding(Spacing.md).semantics { liveRegion = LiveRegionMode.Polite }) { // البطاقة
            Row(verticalAlignment = Alignment.CenterVertically) { // الرأس
                Robot(RobotMood.POINTING, Modifier.size(56.dp), description = robotDescription(RobotMood.POINTING)) // الروبوت يشير
                Text(when (val r = h.result) { is HintResult.Logical -> if (h.explained) stringResource(Names.technique(r.step.technique)) else stringResource(R.string.hint_title); else -> stringResource(R.string.hint_title) }, style = MaterialTheme.typography.titleMedium, color = c.ink, modifier = Modifier.padding(start = Spacing.sm).weight(1f)) // العنوان
            }
            Spacer(Modifier.height(Spacing.sm)) // فاصل
            val body = when (val r = h.result) { // النص
                is HintResult.WrongCell -> stringResource(R.string.hint_wrong_cell) // خطأ
                is HintResult.Reveal -> stringResource(R.string.hint_reveal_cell, r.digit, r.cell / g.puzzle.grid.size + 1, r.cell % g.puzzle.grid.size + 1) // كشف
                is HintResult.Logical -> if (!h.explained) stringResource(R.string.hint_look) else { // الخطوة
                    val s = r.step; val n = g.puzzle.grid.size // الخطوة
                    val action = s.placements.firstOrNull()?.let { stringResource(R.string.hint_reveal_cell, it.digit, it.cell / n + 1, it.cell % n + 1) } ?: stringResource(R.string.hint_eliminate, s.eliminations.map { it.digit }.distinct().sorted().joinToString(sep)) // الإجراء
                    stringResource(Names.techniqueDesc(s.technique)) + "\n" + action // الشرح والإجراء
                }
            }
            Text(body, style = MaterialTheme.typography.bodyLarge, color = c.ink) // النص
            Spacer(Modifier.height(Spacing.md)) // فاصل
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) { // الأزرار
                val logical = h.result as? HintResult.Logical // منطقي؟
                if (logical != null && !h.explained) PillButton(stringResource(R.string.hint_explain), vm::explainHint) else PillButton(stringResource(R.string.hint_reveal), vm::revealHint) // الخطوة التالية
                if (logical != null && h.explained && logical.step.technique.lesson != null) OutlinePillButton(stringResource(R.string.hint_lesson), { onLesson(logical.step.technique) }) // الدرس
                InkTextButton(stringResource(R.string.action_close), vm::closeHint) // الإغلاق
            }
        }
    }
}

/** حوار انتهاء الأخطاء: فرصة ثانية (مرة) أو إعادة. */
@Composable
private fun FailedDialog(g: GameState, mode: com.mmlab.sudofun.ui.RewardMode, onSecond: () -> Unit, onRestart: () -> Unit, onHome: () -> Unit) { // الحوار
    AlertDialog( // الحوار
        onDismissRequest = {}, containerColor = Sudo.colors.surface, // لا إغلاق بالخارج
        icon = { Robot(RobotMood.CONFUSED, Modifier.size(72.dp), description = robotDescription(RobotMood.CONFUSED)) }, // الروبوت المحتار
        title = { Text(stringResource(R.string.failed_title)) }, // العنوان
        text = { Column { Text(stringResource(R.string.failed_desc)); if (g.secondChanceUsed) Text(stringResource(R.string.failed_used), color = Sudo.colors.inkMuted, modifier = Modifier.padding(top = Spacing.sm)) } }, // النص
        confirmButton = { Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) { // الأزرار
            if (!g.secondChanceUsed) RewardButton(stringResource(R.string.failed_second_ad), stringResource(R.string.failed_second_free), mode, onSecond) // الفرصة الثانية
            OutlinePillButton(stringResource(R.string.action_restart), onRestart) // الإعادة
            InkTextButton(stringResource(R.string.action_home), onHome) // الرئيسية
        } },
    )
}

/** غطاء التوقف المؤقت: اللوحة مخفية. */
@Composable
private fun PausedOverlay(onResume: () -> Unit, onRestart: () -> Unit) { // الغطاء
    Column(Modifier.fillMaxSize().background(Sudo.colors.background).clickable(onClick = onResume).safeDrawingPadding().padding(Spacing.xl), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) { // الغطاء
        Robot(RobotMood.WAVING, Modifier.size(120.dp), description = robotDescription(RobotMood.WAVING)) // الروبوت
        Text(stringResource(R.string.game_paused), style = MaterialTheme.typography.headlineSmall, color = Sudo.colors.ink, modifier = Modifier.padding(top = Spacing.md)) // العنوان
        Text(stringResource(R.string.game_paused_desc), style = MaterialTheme.typography.bodyMedium, color = Sudo.colors.inkMuted, textAlign = TextAlign.Center) // الوصف
        Spacer(Modifier.height(Spacing.lg)) // فاصل
        PillButton(stringResource(R.string.action_resume), onResume, icon = DR.drawable.ic_play_arrow, minHeight = Spacing.gameTouch) // الاستئناف
        Spacer(Modifier.height(Spacing.sm)) // فاصل
        InkTextButton(stringResource(R.string.action_restart), onRestart) // الإعادة
    }
}
