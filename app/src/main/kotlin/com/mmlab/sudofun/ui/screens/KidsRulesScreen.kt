package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.border // الحد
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
import androidx.compose.foundation.rememberScrollState // التمرير
import androidx.compose.foundation.verticalScroll // تمرير
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // توفير قيمة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.platform.LocalLayoutDirection // الاتجاه
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.unit.LayoutDirection // الاتجاه
import androidx.compose.ui.unit.dp // الوحدات
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.PillButton // زر
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.Robot // الروبوت
import com.mmlab.sudofun.designsystem.component.RobotMood // التعابير
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.ui.common.KidsSymbol // الصور
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.common.robotDescription // وصف الروبوت

/** لوحة 4×4 محلولة للرسم التوضيحي. */
private val demo = listOf(1, 2, 3, 4, 3, 4, 1, 2, 2, 1, 4, 3, 4, 3, 2, 1) // الحل

/** قواعد الأطفال القصيرة المصوّرة: صف، عمود، مربع. بأهداف لمس ≥ 64dp ونص قصير. */
@Composable
fun KidsRulesScreen(onBack: () -> Unit, onGo: () -> Unit) { // الشاشة
    val c = Sudo.colors // الألوان
    Column(Modifier.fillMaxSize()) { // العمود
        ScreenTopBar(stringResource(R.string.kids_rules_title), onBack) // الشريط
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Spacing.lg), horizontalAlignment = Alignment.CenterHorizontally) { // المحتوى
            Robot(RobotMood.WAVING, Modifier.size(110.dp), description = robotDescription(RobotMood.WAVING)) // الروبوت
            listOf(R.string.kids_rule_1 to { i: Int -> i / 4 == 0 }, R.string.kids_rule_2 to { i: Int -> i % 4 == 0 }, R.string.kids_rule_3 to { i: Int -> i / 4 < 2 && i % 4 < 2 }).forEach { (text, lit) -> // القواعد الثلاث
                RivetedCard(Modifier.fillMaxWidth().padding(top = Spacing.md), kids = true) { // البطاقة
                    Row(verticalAlignment = Alignment.CenterVertically) { // الصف
                        MiniKids(lit) // الرسم
                        Text(stringResource(text), style = MaterialTheme.typography.titleLarge, color = c.ink, modifier = Modifier.padding(start = Spacing.md)) // النص
                    }
                }
            }
            Spacer(Modifier.height(Spacing.lg)) // فاصل
            PillButton(stringResource(R.string.kids_rule_go), onGo, Modifier.fillMaxWidth(), icon = DR.drawable.ic_play_arrow, minHeight = Spacing.kidsTouch) // هيا نلعب
        }
    }
}

/** لوحة 4×4 صغيرة بالصور مع تظليل الجزء المشروح (بإطار سميك لا بلون فقط). */
@Composable
private fun MiniKids(lit: (Int) -> Boolean) { // الرسم
    val c = Sudo.colors // الألوان
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { // دائمًا من اليسار
        Column(Modifier.border(2.dp, c.ink).semantics { contentDescription = "" }) { // الشبكة (زخرفية: النص يشرح)
            for (r in 0 until 4) Row { for (col in 0 until 4) { val i = r * 4 + col; Box(Modifier.size(28.dp).background(if (lit(i)) c.accentSoft else c.surface).border(if (lit(i)) 1.5.dp else 0.5.dp, if (lit(i)) c.accent else c.border), contentAlignment = Alignment.Center) { KidsSymbol(demo[i], Modifier.fillMaxSize().padding(3.dp)) } } } // الخلايا
        }
    }
}
