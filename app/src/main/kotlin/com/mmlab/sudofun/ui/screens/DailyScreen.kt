package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.activity.compose.LocalActivity // النشاط
import androidx.compose.foundation.Canvas // الرسم
import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.border // الحد
import androidx.compose.foundation.clickable // النقر
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.aspectRatio // النسبة
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.heightIn // حد الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.shape.RoundedCornerShape // زوايا
import androidx.compose.material3.IconButton // زر أيقونة
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.geometry.Offset // نقطة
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
import com.mmlab.sudofun.designsystem.component.Ornaments.themeMotif // زخرفة السمة
import com.mmlab.sudofun.designsystem.component.PillButton // زر
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.Radii // الزوايا
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Daily // اليومي
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.UiMessage // الرسائل
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.RewardButton // زر المكافأة
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.nav.GameRoute // اللعب
import java.time.LocalDate // التاريخ
import java.time.YearMonth // الشهر

/**
 * التحدي اليومي: تقويم شهري بعلامات الحل (ميلادي مع اليوم الهجري)، وكأس لكل شهر مكتمل.
 * اليوم مجاني؛ الأيام السابقة بإعلان بمكافأة اختياري (أو مجانًا بعد الشراء).
 */
@Composable
fun DailyScreen(vm: MainViewModel, onPlay: (GameRoute) -> Unit, onTrophies: () -> Unit) { // الشاشة
    val c = Sudo.colors; val f = LocalFormats.current // الألوان والتنسيق
    val today = LocalDate.now() // اليوم
    var monthText by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) } // الشهر المعروض
    val month = YearMonth.parse(monthText) // التحويل
    var picked by rememberSaveable { mutableStateOf(today.toString()) } // اليوم المحدد
    val day = LocalDate.parse(picked) // التحويل
    val progress by vm.c.progress.data.collectAsStateWithLifecycle(null) // التقدم
    val saved by vm.c.games.data.collectAsStateWithLifecycle(SavedGames()) // الجارية
    val ads by vm.ads.collectAsStateWithLifecycle() // الإعلانات
    val activity = LocalActivity.current // النشاط
    val done = progress?.dailyDone.orEmpty().mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet() // الأيام المحلولة
    val play = { onPlay(GameRoute(Variant.CLASSIC.name, Daily.levelFor(day).name, Source.DAILY.name, day.toString())) } // فتح اليوم
    ScreenFrame(vm, banner = true, top = { ScreenTopBar(stringResource(R.string.daily_title)) { IconButton(onTrophies, Modifier.size(Spacing.touch)) { SudoIcon(DR.drawable.ic_emoji_events, stringResource(R.string.trophies_title)) } } }) { // الإطار
        RivetedCard(Modifier.fillMaxWidth()) { // التقويم
            Row(verticalAlignment = Alignment.CenterVertically) { // رأس الشهر
                IconButton({ monthText = month.minusMonths(1).toString() }, Modifier.size(Spacing.touch)) { SudoIcon(DR.drawable.ic_chevron_left, stringResource(R.string.daily_prev_month)) } // السابق
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { // العنوان
                    Row(verticalAlignment = Alignment.CenterVertically) { Text(f.monthYear(month), style = MaterialTheme.typography.titleMedium, color = c.ink); if (Daily.monthComplete(month, done)) SudoIcon(DR.drawable.ic_emoji_events, stringResource(R.string.daily_month_trophy), Modifier.padding(start = Spacing.xs).size(20.dp), tint = c.accent) } // الشهر مع الكأس
                    Text(f.hijriSpan(month), style = MaterialTheme.typography.bodySmall, color = c.inkMuted) // الهجري
                }
                IconButton({ monthText = month.plusMonths(1).toString() }, Modifier.size(Spacing.touch), enabled = month < YearMonth.from(today)) { SudoIcon(DR.drawable.ic_chevron_right, stringResource(R.string.daily_next_month)) } // التالي
            }
            val first = f.weekStart // أول يوم في الأسبوع
            Row(Modifier.fillMaxWidth()) { for (k in 0 until 7) Text(f.dayShort(first.plus(k.toLong())), style = MaterialTheme.typography.labelSmall, color = c.inkMuted, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1) } // أسماء الأيام
            val offset = (month.atDay(1).dayOfWeek.value - first.value + 7) % 7 // إزاحة اليوم الأول
            val cells = offset + month.lengthOfMonth(); val rows = (cells + 6) / 7 // الخلايا والصفوف
            for (r in 0 until rows) Row(Modifier.fillMaxWidth()) { // الصفوف
                for (k in 0 until 7) { // الأعمدة
                    val n = r * 7 + k - offset + 1 // رقم اليوم
                    if (n < 1 || n > month.lengthOfMonth()) { Spacer(Modifier.weight(1f)); continue } // خارج الشهر
                    val d = month.atDay(n); val isDone = d in done; val isToday = d == today; val future = d.isAfter(today); val sel = d == day // الحالة
                    val parts = listOfNotNull(f.fullDate(d), if (isToday) stringResource(R.string.daily_cd_today) else null, if (isDone) stringResource(R.string.daily_cd_done) else null) // الوصف
                    Box(Modifier.weight(1f).aspectRatio(1f).heightIn(min = Spacing.touch).padding(2.dp).background(if (sel) c.accentSoft else if (isDone) c.peer else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(Radii.field)).border(if (isToday) 2.dp else 0.dp, if (isToday) c.accent else androidx.compose.ui.graphics.Color.Transparent, RoundedCornerShape(Radii.field)) // الخلية
                        .clickable(enabled = !future, role = Role.Button) { picked = d.toString() }.semantics(mergeDescendants = true) { contentDescription = parts.joinToString(", ") }, contentAlignment = Alignment.Center) { // النقر
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { // المحتوى
                            Text(n.toString(), style = MaterialTheme.typography.bodyLarge, color = if (future) c.inkMuted else c.ink) // الميلادي
                            Text(f.hijriDay(d).toString(), style = MaterialTheme.typography.labelSmall, color = c.inkMuted) // الهجري
                        }
                        if (isDone) SudoIcon(DR.drawable.ic_check_circle, null, Modifier.size(14.dp).align(Alignment.TopEnd), tint = c.success) // علامة الحل
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md)) // فاصل
        RivetedCard(Modifier.fillMaxWidth()) { // اليوم المحدد
            Text(f.fullDate(day), style = MaterialTheme.typography.titleMedium, color = c.ink) // التاريخ
            Text(f.hijri(day), style = MaterialTheme.typography.bodyMedium, color = c.inkMuted) // الهجري
            Text(stringResource(R.string.daily_level, stringResource(Names.level(Daily.levelFor(day)))), style = MaterialTheme.typography.bodyMedium, color = c.inkMuted) // المستوى
            Spacer(Modifier.height(Spacing.md)) // فاصل
            val started = saved.games.containsKey(Daily.id(day)) // بدأ سابقًا (فُتح بالفعل)
            when { // الزر
                day in done -> Row(verticalAlignment = Alignment.CenterVertically) { SudoIcon(DR.drawable.ic_check_circle, null, tint = c.success); Text(stringResource(R.string.daily_today_done), color = c.ink, modifier = Modifier.padding(start = Spacing.sm)) } // محلول
                day == today || started -> PillButton(stringResource(if (day == today) R.string.daily_play_today else R.string.action_resume), play, Modifier.fillMaxWidth(), icon = DR.drawable.ic_play_arrow) // اليوم مجاني أو استئناف
                else -> RewardButton(stringResource(R.string.daily_past_ad), stringResource(R.string.daily_past_free), ads.reward, { vm.reward(activity, { vm.message(UiMessage(it)) }) { play() } }) // يوم سابق
            }
        }
        Spacer(Modifier.height(Spacing.md)) // فاصل
        val streak = Daily.streak(done, today) // السلسلة
        Text(stringResource(R.string.daily_streak) + ": " + pluralStringResource(R.plurals.streak_days, streak, streak), style = MaterialTheme.typography.bodyLarge, color = c.ink) // السلسلة
        Spacer(Modifier.height(Spacing.md)) // فاصل
    }
}

/** كأس بزخرفة السمة الحالية (للخزانة). */
@Composable
fun TrophyBadge(modifier: Modifier = Modifier, which: Int = 0) { // الكأس
    val c = Sudo.colors // الألوان
    Canvas(modifier) { // الرسم
        val w = size.width; val h = size.height; val st = w * 0.04f // الأبعاد
        themeMotif(c.theme, which, Offset(w / 2, h * 0.36f), w * 0.34f, c.accent.copy(alpha = 0.5f), st) // زخرفة السمة خلف الكأس
        val cup = androidx.compose.ui.graphics.Path().apply { moveTo(w * 0.3f, h * 0.2f); lineTo(w * 0.7f, h * 0.2f); cubicTo(w * 0.7f, h * 0.55f, w * 0.58f, h * 0.62f, w * 0.5f, h * 0.62f); cubicTo(w * 0.42f, h * 0.62f, w * 0.3f, h * 0.55f, w * 0.3f, h * 0.2f); close() } // الكأس
        drawPath(cup, c.accent); drawPath(cup, c.ink, style = androidx.compose.ui.graphics.drawscope.Stroke(st)) // التعبئة والحد
        drawLine(c.ink, Offset(w * 0.5f, h * 0.62f), Offset(w * 0.5f, h * 0.78f), st) // الساق
        drawRect(c.ink, Offset(w * 0.34f, h * 0.78f), androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.07f)) // القاعدة
    }
}
