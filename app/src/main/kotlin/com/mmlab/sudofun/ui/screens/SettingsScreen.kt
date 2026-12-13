package com.mmlab.sudofun.ui.screens // حزمة الشاشات

import android.content.Intent // النية
import androidx.core.net.toUri // تحويل النص إلى رابط
import androidx.activity.compose.LocalActivity // النشاط
import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.border // الحد
import androidx.compose.foundation.clickable // النقر
import androidx.compose.foundation.layout.Arrangement // الترتيب
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.foundation.layout.heightIn // حد الارتفاع
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.selection.selectable // قابل للاختيار
import androidx.compose.foundation.selection.selectableGroup // مجموعة اختيار
import androidx.compose.foundation.selection.toggleable // قابل للتبديل
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.platform.LocalContext // السياق
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.Role // الدور
import androidx.compose.ui.text.style.TextAlign // المحاذاة
import androidx.compose.ui.unit.dp // الوحدات
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import com.mmlab.sudofun.BuildConfig // رقم الإصدار
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.core.AppConfig // الثوابت
import com.mmlab.sudofun.core.LocaleManager // اللغة
import com.mmlab.sudofun.data.Appearance // المظهر
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.MechanicalSwitch // المفتاح الميكانيكي
import com.mmlab.sudofun.designsystem.component.OutlinePillButton // زر محدد
import com.mmlab.sudofun.designsystem.component.PillButton // زر
import com.mmlab.sudofun.designsystem.component.RivetedCard // البطاقة
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.PillShape // الكبسولة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.ui.MainViewModel // الجذر
import com.mmlab.sudofun.ui.common.ConfirmDialog // التأكيد
import com.mmlab.sudofun.ui.common.LocalExternal // الخروج
import com.mmlab.sudofun.ui.common.LocalGate // البوابة
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.ScreenTopBar // الشريط
import com.mmlab.sudofun.ui.common.SectionTitle // عنوان القسم

/** الإعدادات: اللغة والمظهر والسمة، وقواعد اللعب، والصوت، والإعلانات والشراء، وحول التطبيق. */
@Composable
fun SettingsScreen(vm: MainViewModel, onThemes: () -> Unit, onHowTo: () -> Unit) { // الشاشة
    val s = vm.settings.collectAsStateWithLifecycle().value ?: return // الإعدادات
    val billing by vm.billing.collectAsStateWithLifecycle() // الشراء
    val ads by vm.ads.collectAsStateWithLifecycle() // الإعلانات
    val privacyRequired by vm.c.ads.privacyRequired.collectAsStateWithLifecycle() // خيارات الخصوصية مطلوبة؟
    val ctx = LocalContext.current; val activity = LocalActivity.current // السياق والنشاط
    val gate = LocalGate.current; val external = LocalExternal.current // البوابة والخروج
    var confirmClear by rememberSaveable { mutableStateOf(false) } // تأكيد المسح
    val lang = LocaleManager.current(ctx) // اللغة الحالية
    val r = vm.c.settings // المستودع
    ScreenFrame(vm, banner = false, top = { ScreenTopBar(stringResource(R.string.settings_title)) }) { // الإطار
        SectionTitle(stringResource(R.string.settings_section_look)) // المظهر
        RivetedCard(Modifier.fillMaxWidth()) { // البطاقة
            Label(DR.drawable.ic_language, stringResource(R.string.settings_language)) // اللغة
            Segmented(listOf(stringResource(R.string.lang_ar), stringResource(R.string.lang_en)), if (lang == "ar") 0 else 1) { LocaleManager.set(ctx, if (it == 0) LocaleManager.ARABIC else LocaleManager.ENGLISH) } // الخيار
            Label(DR.drawable.ic_dark_mode, stringResource(R.string.settings_appearance)) // الوضع
            Segmented(listOf(stringResource(R.string.appearance_system), stringResource(R.string.appearance_light), stringResource(R.string.appearance_dark)), s.appearance.ordinal) { vm.setAppearance(Appearance.entries[it]) } // الخيار
            Row(Modifier.fillMaxWidth().heightIn(min = Spacing.touch).padding(top = Spacing.sm), verticalAlignment = Alignment.CenterVertically) { // السمة
                SudoIcon(DR.drawable.ic_palette, null, tint = Sudo.colors.accent) // الأيقونة
                Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) { Text(stringResource(R.string.settings_theme), color = Sudo.colors.ink); Text(stringResource(Names.theme(s.theme)), style = MaterialTheme.typography.bodySmall, color = Sudo.colors.inkMuted) } // النص
                OutlinePillButton(stringResource(R.string.action_choose), onThemes) // الاختيار
            }
        }
        SectionTitle(stringResource(R.string.settings_section_play)) // اللعب
        RivetedCard(Modifier.fillMaxWidth()) { // البطاقة
            Toggle(stringResource(R.string.settings_number_first), stringResource(R.string.settings_number_first_desc), s.numberFirst) { v -> vm.toggle { r.setNumberFirst(v) } } // الرقم أولًا
            Toggle(stringResource(R.string.settings_mistake_limit), stringResource(R.string.settings_mistake_limit_desc), s.mistakeLimit) { v -> vm.toggle { r.setMistakeLimit(v) } } // حد الأخطاء
            Toggle(stringResource(R.string.settings_instant_check), stringResource(R.string.settings_instant_check_desc), s.instantCheck) { v -> vm.toggle { r.setInstantCheck(v) } } // الفحص الفوري
            Toggle(stringResource(R.string.settings_show_timer), null, s.showTimer) { v -> vm.toggle { r.setShowTimer(v) } } // المؤقت
            Toggle(stringResource(R.string.settings_kids_pictures), stringResource(R.string.settings_kids_pictures_desc), s.kidsPictures) { v -> vm.toggle { r.setKidsPictures(v) } } // صور الأطفال
        }
        SectionTitle(stringResource(R.string.settings_section_feedback)) // الصوت واللمس
        RivetedCard(Modifier.fillMaxWidth()) { // البطاقة
            Toggle(stringResource(R.string.settings_sound), null, s.sound) { v -> vm.toggle { r.setSound(v) } } // الصوت
            Toggle(stringResource(R.string.settings_haptics), null, s.haptics) { v -> vm.toggle { r.setHaptics(v) } } // الاهتزاز
        }
        SectionTitle(stringResource(R.string.settings_section_purchase)) // الإعلانات
        RivetedCard(Modifier.fillMaxWidth()) { // البطاقة
            if (ads.adFree) Row(verticalAlignment = Alignment.CenterVertically) { SudoIcon(DR.drawable.ic_check_circle, null, tint = Sudo.colors.success); Text(stringResource(R.string.settings_ads_removed), color = Sudo.colors.ink, modifier = Modifier.padding(start = Spacing.sm)) } // تم الشراء
            else { // العرض
                Text(stringResource(R.string.settings_remove_ads_desc), style = MaterialTheme.typography.bodyMedium, color = Sudo.colors.inkMuted) // الوصف
                PillButton(billing.price?.let { stringResource(R.string.settings_remove_ads_price, it) } ?: stringResource(R.string.settings_remove_ads), { gate.guard { activity?.let { vm.buy(it) } } }, Modifier.fillMaxWidth().padding(top = Spacing.sm), icon = DR.drawable.ic_shopping_cart) // الشراء عبر البوابة
            }
            OutlinePillButton(stringResource(R.string.settings_restore), { vm.restore() }, Modifier.fillMaxWidth().padding(top = Spacing.sm), icon = DR.drawable.ic_restore) // الاستعادة
            if (privacyRequired) OutlinePillButton(stringResource(R.string.settings_privacy_options), { activity?.let { a -> gate.guard { vm.c.ads.showPrivacyOptions(a) } } }, Modifier.fillMaxWidth().padding(top = Spacing.sm), icon = DR.drawable.ic_privacy_tip) // خيارات الخصوصية
        }
        SectionTitle(stringResource(R.string.settings_section_about)) // حول
        RivetedCard(Modifier.fillMaxWidth()) { // البطاقة
            Link(DR.drawable.ic_menu_book, stringResource(R.string.settings_how_to), onClick = onHowTo) // طريقة اللعب
            val shareText = stringResource(R.string.share_text, AppConfig.PLAY_STORE_URL) // نص المشاركة
            Link(DR.drawable.ic_share, stringResource(R.string.settings_share)) { external.open(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText), null)) } // المشاركة
            val subject = stringResource(R.string.contact_subject) // الموضوع
            Link(DR.drawable.ic_mail, stringResource(R.string.settings_contact)) { external.open(Intent(Intent.ACTION_SENDTO, "mailto:${AppConfig.CONTACT_EMAIL}".toUri()).putExtra(Intent.EXTRA_SUBJECT, subject)) } // التواصل
            Link(DR.drawable.ic_apps, stringResource(R.string.settings_more_apps)) { external.open(Intent(Intent.ACTION_VIEW, AppConfig.DEVELOPER_PAGE_URL.toUri())) } // تطبيقات أخرى
            Link(DR.drawable.ic_privacy_tip, stringResource(R.string.settings_privacy)) { external.open(Intent(Intent.ACTION_VIEW, AppConfig.PRIVACY_POLICY_URL.toUri())) } // سياسة الخصوصية
            Link(DR.drawable.ic_delete_forever, stringResource(R.string.settings_clear), stringResource(R.string.settings_clear_desc)) { confirmClear = true } // مسح البيانات
        }
        Text(stringResource(R.string.settings_version, BuildConfig.VERSION_NAME.removeSuffix("-debug")), style = MaterialTheme.typography.bodySmall, color = Sudo.colors.inkMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.lg)) // الإصدار
    }
    if (confirmClear) ConfirmDialog(stringResource(R.string.settings_clear), stringResource(R.string.settings_clear_confirm), stringResource(R.string.action_clear), { vm.clearData() }) { confirmClear = false } // التأكيد
}

/** عنوان صغير بأيقونة. */
@Composable
private fun Label(icon: Int, text: String) { Row(Modifier.padding(top = Spacing.sm, bottom = Spacing.xs), verticalAlignment = Alignment.CenterVertically) { SudoIcon(icon, null, tint = Sudo.colors.accent); Text(text, color = Sudo.colors.ink, modifier = Modifier.padding(start = Spacing.md)) } } // العنوان

/** مفتاح تشغيل/إيقاف ميكانيكي على كامل السطر. */
@Composable
private fun Toggle(title: String, desc: String?, checked: Boolean, onChange: (Boolean) -> Unit) { // السطر
    Row(Modifier.fillMaxWidth().heightIn(min = Spacing.touch).toggleable(checked, role = Role.Switch, onValueChange = onChange).padding(vertical = Spacing.xs), verticalAlignment = Alignment.CenterVertically) { // الصف كله قابل للتبديل
        Column(Modifier.weight(1f)) { Text(title, color = Sudo.colors.ink); if (desc != null) Text(desc, style = MaterialTheme.typography.bodySmall, color = Sudo.colors.inkMuted) } // النصوص
        MechanicalSwitch(checked, null) // المفتاح (الحدث على الصف)
    }
}

/** خيارات متجاورة: المحدد بخلفية مملوءة وحد أعرض. */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) { // الخيارات
    val c = Sudo.colors // الألوان
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) { // الصف
        options.forEachIndexed { i, o -> // كل خيار
            val sel = i == selected // محدد؟
            Box(Modifier.weight(1f).heightIn(min = Spacing.touch).background(if (sel) c.accent else c.surface, PillShape).border(if (sel) 2.dp else 1.dp, if (sel) c.accent else c.border, PillShape).selectable(sel, role = Role.RadioButton) { onSelect(i) }, contentAlignment = Alignment.Center) { // الخيار
                Text(o, color = if (sel) c.onAccent else c.ink, style = MaterialTheme.typography.labelLarge, maxLines = 1) // النص
            }
        }
    }
}

/** سطر رابط. */
@Composable
private fun Link(icon: Int, title: String, desc: String? = null, onClick: () -> Unit) { // السطر
    Row(Modifier.fillMaxWidth().heightIn(min = Spacing.touch).clickable(role = Role.Button, onClick = onClick), verticalAlignment = Alignment.CenterVertically) { // الصف
        SudoIcon(icon, null, tint = Sudo.colors.accent) // الأيقونة
        Column(Modifier.weight(1f).padding(horizontal = Spacing.md)) { Text(title, color = Sudo.colors.ink); if (desc != null) Text(desc, style = MaterialTheme.typography.bodySmall, color = Sudo.colors.inkMuted) } // النصوص
        SudoIcon(DR.drawable.ic_chevron_right, null, tint = Sudo.colors.inkMuted) // السهم
    }
}

