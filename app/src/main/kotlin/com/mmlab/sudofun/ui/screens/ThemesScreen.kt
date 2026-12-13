package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.border // الحد
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.heightIn // حد الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.foundation.layout.widthIn // حد العرض
import androidx.compose.foundation.selection.selectable // قابل للاختيار
import androidx.compose.foundation.selection.selectableGroup // مجموعة
import androidx.compose.foundation.shape.RoundedCornerShape // زوايا
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.Role // الدور
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.data.Appearance // المظهر
import com.mmlab.sudofun.data.ThemeId // السمة
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.PatternBackground // النمط
import com.mmlab.sudofun.designsystem.component.PillButton // زر
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.theme.Radii // الزوايا
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.designsystem.theme.SudoFunTheme // السمة
import com.mmlab.sudofun.domain.model.Grid // الشبكة
import com.mmlab.sudofun.domain.model.parseDigits // تحويل الأرقام
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.common.SectionTitle // العنوان
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت
import com.mmlab.sudofun.ui.game.Board // اللوحة
import com.mmlab.sudofun.ui.game.BoardModel // نموذج اللوحة
import androidx.compose.foundation.isSystemInDarkTheme // وضع النظام

/** لوحة عيّنة للمعاينة (لغز كلاسيكي مع بعض الأرقام الموضوعة). */
private val sampleGivens = parseDigits("530070000600195000098000060800060003400803001700020006060000280000419005000080079") // المعطاة
private val sampleValues = parseDigits("534070000600195000098300060800060003420803001700020006060000280000419005000080079") // مع أرقام اللاعب

/** اختيار السمة مع معاينة حية قبل الاعتماد (كل السمات مجانية، وكل منها بالوضعين). */
@Composable
fun ThemesScreen(vm: MainViewModel, onBack: () -> Unit) { // الشاشة
    val s = vm.settings.collectAsStateWithLifecycle().value ?: return // الإعدادات
    var pick by rememberSaveable { mutableStateOf(s.theme) } // السمة المعاينة
    val dark = when (s.appearance) { Appearance.DARK -> true; Appearance.LIGHT -> false; else -> isSystemInDarkTheme() } // المظهر الحالي
    ScreenFrame(vm, banner = false, top = { ScreenTopBar(stringResource(R.string.theme_title), onBack) }) { // الإطار
        Column(Modifier.selectableGroup()) { // الخيارات
            ThemeId.entries.forEach { t -> // كل سمة
                val sel = t == pick; val c = Sudo.colors // محددة؟
                Row(Modifier.fillMaxWidth().padding(bottom = Spacing.sm).heightIn(min = Spacing.touch).border(if (sel) 2.dp else 1.dp, if (sel) c.accent else c.border, RoundedCornerShape(Radii.card)).selectable(sel, role = Role.RadioButton) { pick = t }.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) { // الخيار
                    SudoFunTheme(Names.sudo(t), dark) { Box(Modifier.size(28.dp).border(2.dp, Sudo.colors.ink, RoundedCornerShape(8.dp)).padding(4.dp)) { Box(Modifier.size(16.dp).background(Sudo.colors.accent, RoundedCornerShape(4.dp))) } } // عيّنة اللون
                    Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) { Text(stringResource(Names.theme(t)), style = MaterialTheme.typography.titleMedium, color = c.ink); Text(stringResource(Names.themeDesc(t)), style = MaterialTheme.typography.bodySmall, color = c.inkMuted) } // النصوص
                    if (sel) SudoIcon(DR.drawable.ic_check_circle, stringResource(R.string.cd_selected), tint = c.accent) // علامة التحديد
                }
            }
        }
        SectionTitle(stringResource(R.string.theme_preview)) // المعاينة
        SudoFunTheme(Names.sudo(pick), dark) { // السمة المعاينة
            RivetedCard(Modifier.fillMaxWidth()) { // البطاقة
                PatternBackground(Modifier.fillMaxWidth().height(260.dp)) { // نمط السمة
                    Row(Modifier.padding(Spacing.sm), verticalAlignment = Alignment.CenterVertically) { // الصف
                        Board(BoardModel(Grid.CLASSIC, sampleValues, sampleGivens, List(81) { 0 }), selected = 2, onSelect = {}, modifier = Modifier.weight(1f).widthIn(max = 240.dp), enabled = false) // لوحة عيّنة
                        Robot(RobotMood.HAPPY, Modifier.size(110.dp), description = robotDescription(RobotMood.HAPPY)) // الروبوت بأداة السمة
                    }
                }
            }
        }
        Text(stringResource(R.string.theme_mode_hint), style = MaterialTheme.typography.bodySmall, color = Sudo.colors.inkMuted, modifier = Modifier.padding(vertical = Spacing.sm)) // ملاحظة الوضعين
        Spacer(Modifier.height(Spacing.sm)) // فاصل
        if (pick == s.theme) Text(stringResource(R.string.theme_current), color = Sudo.colors.inkMuted) else PillButton(stringResource(R.string.theme_apply), { vm.setTheme(pick) }, Modifier.fillMaxWidth()) // الاعتماد
        Spacer(Modifier.height(Spacing.lg)) // فاصل
    }
}

