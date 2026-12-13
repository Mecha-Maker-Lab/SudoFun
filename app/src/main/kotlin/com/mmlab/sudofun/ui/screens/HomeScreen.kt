package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.animation.core.LinearEasing // منحنى خطي
import androidx.compose.animation.core.animateFloat // قيمة متحركة
import androidx.compose.animation.core.infiniteRepeatable // تكرار
import androidx.compose.animation.core.rememberInfiniteTransition // انتقال لا نهائي
import androidx.compose.animation.core.tween // حركة زمنية
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.material3.AlertDialog // الحوار
import androidx.compose.material3.ExperimentalMaterial3Api // تجريبي
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.ModalBottomSheet // اللوح السفلي
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.heading // عنوان
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.data.SavedGames // الألعاب المحفوظة
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.AppSymbol // الشعار
import com.mmlab.sudofun.designsystem.component.InkTextButton // زر نصي
import com.mmlab.sudofun.designsystem.component.OutlinePillButton // زر محدد
import com.mmlab.sudofun.designsystem.component.PatternBackground // النمط
import com.mmlab.sudofun.designsystem.component.PillButton // زر رئيسي
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.theme.Motion // الحركة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.game.Status // حالة الجولة
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.SectionTitle // عنوان القسم
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت
import com.mmlab.sudofun.ui.nav.ArchiveRoute // الأرشيف
import com.mmlab.sudofun.ui.nav.DailyRoute // اليومي
import com.mmlab.sudofun.ui.nav.GameRoute // اللعب
import com.mmlab.sudofun.ui.nav.HowToRoute // طريقة اللعب
import com.mmlab.sudofun.ui.nav.KidsRulesRoute // قواعد الأطفال
import com.mmlab.sudofun.ui.nav.ThemesRoute // السمات
import com.mmlab.sudofun.ui.nav.TrophiesRoute // الكؤوس
import java.time.LocalDate // التاريخ

/** الرئيسية: الشعار بتروس تدور ببطء، ومتابعة اللعبة، والتحدي اليومي، والأنماط، والتعلم والسمات. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: MainViewModel, onPlay: (GameRoute) -> Unit, onOpen: (Any) -> Unit) { // الشاشة
    val c = Sudo.colors // الألوان
    val settings by vm.settings.collectAsStateWithLifecycle() // الإعدادات
    val saved by vm.c.games.data.collectAsStateWithLifecycle(SavedGames()) // الألعاب المحفوظة
    val progress by vm.c.progress.data.collectAsStateWithLifecycle(null) // التقدم
    var picker by rememberSaveable { mutableStateOf<String?>(null) } // النمط المفتوح في اللوح
    var resumeAsk by rememberSaveable { mutableStateOf<String?>(null) } // سؤال الاستئناف (النمط_المستوى)
    val spin by rememberInfiniteTransition(label = "gear").animateFloat(0f, 360f, infiniteRepeatable(tween(20_000, easing = LinearEasing)), label = "spin") // دوران بطيء للترس
    val reduced = Sudo.reducedMotion // تقليل الحركة
    PatternBackground(Modifier.fillMaxSize(), rotate = true) { // النمط بشفافية 6%
        ScreenFrame(vm, banner = true) { // الإطار مع البانر
            Row(Modifier.fillMaxWidth().padding(vertical = Spacing.md), verticalAlignment = Alignment.CenterVertically) { // الرأس
                AppSymbol(Modifier.size(64.dp), gearRotation = if (reduced) 0f else spin) // الشعار
                Column(Modifier.padding(start = Spacing.md)) { // النصوص
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, color = c.ink, modifier = Modifier.semantics { heading() }) // الاسم
                    Text(stringResource(R.string.home_greeting), style = MaterialTheme.typography.bodyLarge, color = c.inkMuted) // الترحيب
                }
            }
            if (settings?.introSeen == false) RivetedCard(Modifier.fillMaxWidth().padding(bottom = Spacing.md)) { // ترحيب الروبوت أول مرة
                Row(verticalAlignment = Alignment.CenterVertically) { // الصف
                    Robot(RobotMood.WAVING, Modifier.size(72.dp), description = robotDescription(RobotMood.WAVING)) // الروبوت يلوّح
                    Text(stringResource(R.string.robot_intro), style = MaterialTheme.typography.bodyLarge, color = c.ink, modifier = Modifier.weight(1f).padding(horizontal = Spacing.md)) // النص
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) { PillButton(stringResource(R.string.home_learn), { vm.introSeen(); onOpen(HowToRoute) }); InkTextButton(stringResource(R.string.action_close), { vm.introSeen() }) } // الأزرار
            }
            val last = saved.last?.let { saved.games[it] }?.takeIf { it.status != Status.WON } // آخر لعبة غير منتهية
            if (last != null) { // متابعة
                val p = last.puzzle // اللغز
                val name = if (p.variant.isKids) stringResource(Names.variant(p.variant)) else stringResource(R.string.home_continue_detail, stringResource(Names.variant(p.variant)), stringResource(Names.level(p.level))) // الوصف
                NavCard(DR.drawable.ic_play_arrow, stringResource(R.string.home_continue), name, { onPlay(GameRoute(p.variant.name, p.level.name, p.source.name, ref = when (p.source) { Source.ARCHIVE -> p.id; Source.DAILY -> p.id.removePrefix("daily-"); else -> null })) }, Modifier.padding(bottom = Spacing.sm)) // البطاقة
            }
            val today = LocalDate.now(); val doneToday = progress?.dailyDone?.contains(today.toString()) == true // اليوم
            NavCard(DR.drawable.ic_calendar_month, stringResource(R.string.home_daily_title), stringResource(if (doneToday) R.string.home_daily_done else R.string.home_daily_play), { if (doneToday) onOpen(DailyRoute) else onPlay(GameRoute(Variant.CLASSIC.name, com.mmlab.sudofun.domain.progress.Daily.levelFor(today).name, Source.DAILY.name, today.toString())) }) // اليومي
            SectionTitle(stringResource(R.string.home_modes)) // الأنماط
            ModeCard(DR.drawable.ic_grid_view, R.string.variant_classic, R.string.variant_classic_desc) { picker = Variant.CLASSIC.name } // كلاسيكي
            ModeCard(DR.drawable.ic_child_care, R.string.variant_kids, R.string.variant_kids_desc) { picker = "KIDS" } // الأطفال
            ModeCard(DR.drawable.ic_close, R.string.variant_diagonal, R.string.variant_diagonal_desc) { picker = Variant.DIAGONAL.name } // القطري
            ModeCard(DR.drawable.ic_extension, R.string.variant_killer, R.string.variant_killer_desc) { picker = Variant.KILLER.name } // Killer
            Spacer(Modifier.height(Spacing.md)) // فاصل
            NavCard(DR.drawable.ic_school, stringResource(R.string.home_learn), stringResource(R.string.home_learn_desc), { onOpen(HowToRoute) }, Modifier.padding(bottom = Spacing.sm)) // التعلم
            NavCard(DR.drawable.ic_palette, stringResource(R.string.home_themes), stringResource(R.string.home_themes_desc), { onOpen(ThemesRoute) }, Modifier.padding(bottom = Spacing.sm)) // السمات
            NavCard(DR.drawable.ic_emoji_events, stringResource(R.string.home_trophies), null, { onOpen(TrophiesRoute) }, Modifier.padding(bottom = Spacing.md)) // الكؤوس
        }
    }
    picker?.let { v -> // لوح اختيار المستوى
        ModalBottomSheet(onDismissRequest = { picker = null }, containerColor = c.surface) { // اللوح
            Column(Modifier.fillMaxWidth().padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl)) { // المحتوى
                if (v == "KIDS") { // الأطفال: الحجم فقط
                    Text(stringResource(R.string.pick_kids_size), style = MaterialTheme.typography.titleLarge, color = c.ink, modifier = Modifier.semantics { heading() }) // العنوان
                    Spacer(Modifier.height(Spacing.md)) // فاصل
                    listOf(Variant.KIDS4, Variant.KIDS6).forEach { k -> PillButton(stringResource(Names.variant(k)), { picker = null; pick(k, Level.EASY, saved) { resumeAsk = it } ?.let(onPlay) }, Modifier.fillMaxWidth().padding(bottom = Spacing.sm), minHeight = Spacing.kidsTouch) } // الحجمان بأهداف 64dp
                    InkTextButton(stringResource(R.string.howto_kids_rules), { picker = null; onOpen(KidsRulesRoute()) }) // القواعد المصوّرة
                } else { // نمط بمستويات
                    val variant = Variant.valueOf(v) // النمط
                    Text(stringResource(R.string.pick_level), style = MaterialTheme.typography.titleLarge, color = c.ink, modifier = Modifier.semantics { heading() }) // العنوان
                    Text(stringResource(Names.variant(variant)), style = MaterialTheme.typography.bodyMedium, color = c.inkMuted) // النمط
                    Spacer(Modifier.height(Spacing.md)) // فاصل
                    variant.levels.forEach { l -> // المستويات
                        Row(Modifier.fillMaxWidth().padding(bottom = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) { // الصف
                            PillButton(stringResource(Names.level(l)), { picker = null; pick(variant, l, saved) { resumeAsk = it }?.let(onPlay) }, Modifier.weight(1f), minHeight = Spacing.gameTouch) // لا نهائي
                            if (variant == Variant.CLASSIC) OutlinePillButton(stringResource(R.string.source_archive), { picker = null; onOpen(ArchiveRoute(l.name)) }, icon = DR.drawable.ic_inventory_2, minHeight = Spacing.gameTouch) // الأرشيف
                        }
                    }
                    if (variant == Variant.CLASSIC) Text(stringResource(R.string.source_endless_desc) + " · " + stringResource(R.string.source_archive_desc), style = MaterialTheme.typography.bodySmall, color = c.inkMuted) // شرح المصدرين
                }
            }
        }
    }
    resumeAsk?.let { key -> // استئناف أم جديد؟
        val (v, l) = key.split('_') // النمط والمستوى
        AlertDialog( // الحوار
            onDismissRequest = { resumeAsk = null }, containerColor = c.surface, // الإغلاق
            title = { Text(stringResource(R.string.confirm_new_title)) }, text = { Text(stringResource(R.string.confirm_new_desc)) }, // النص
            confirmButton = { PillButton(stringResource(R.string.action_resume), { resumeAsk = null; onPlay(GameRoute(v, l, Source.ENDLESS.name)) }) }, // الاستئناف
            dismissButton = { Row { InkTextButton(stringResource(R.string.action_cancel), { resumeAsk = null }); OutlinePillButton(stringResource(R.string.action_new_game), { resumeAsk = null; onPlay(GameRoute(v, l, Source.ENDLESS.name, fresh = true)) }) } }, // جديد أو إلغاء
        )
    }
}

/** يقرر: جولة جديدة مباشرة، أو سؤال الاستئناف إن وُجدت جولة محفوظة في هذا المستوى. */
private fun pick(v: Variant, l: Level, saved: SavedGames, ask: (String) -> Unit): GameRoute? { // القرار
    val s = saved.games["endless-${v.name}-${l.name}"] // المحفوظة
    if (s != null && s.status != Status.WON && s.started) { ask("${v.name}_${l.name}"); return null } // اسأل
    return GameRoute(v.name, l.name, Source.ENDLESS.name, fresh = s != null) // جديد
}

/** بطاقة نمط. */
@Composable
private fun ModeCard(icon: Int, title: Int, desc: Int, onClick: () -> Unit) = NavCard(icon, stringResource(title), stringResource(desc), onClick, Modifier.padding(bottom = Spacing.sm)) // البطاقة
