package com.mmlab.sudofun // حزمة الاختبار

import android.content.res.Configuration // الإعدادات
import androidx.activity.ComponentActivity // نشاط الاختبار
import androidx.compose.runtime.CompositionLocalProvider // القيم السياقية
import androidx.compose.ui.platform.LocalConfiguration // الإعدادات
import androidx.compose.ui.platform.LocalContext // السياق
import androidx.compose.ui.test.hasContentDescription // البحث بالوصف
import androidx.compose.ui.test.junit4.createAndroidComposeRule // القاعدة
import androidx.compose.ui.test.onNodeWithText // البحث بالنص
import androidx.compose.ui.test.performClick // النقر
import androidx.lifecycle.SavedStateHandle // الحالة المحفوظة
import com.google.common.truth.Truth.assertThat // التحقق
import com.mmlab.sudofun.core.Formats // التنسيق
import com.mmlab.sudofun.data.ThemeId // السمة
import com.mmlab.sudofun.designsystem.theme.SudoFunTheme // السمة
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.ui.MainViewModel // ViewModel الرئيسي
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.game.GameScreen // الشاشة
import com.mmlab.sudofun.ui.game.GameViewModel // منطق اللعب
import kotlinx.coroutines.runBlocking // تشغيل متزامن
import org.junit.Rule // القاعدة
import org.junit.Test // اختبار
import org.junit.runner.RunWith // المشغّل
import org.robolectric.RobolectricTestRunner // Robolectric
import org.robolectric.annotation.Config // الإعدادات
import java.util.Locale // اللغة

/**
 * اختبار تفاعل حقيقي مع شاشة اللعب عبر شجرة الدلالات (ما يراه قارئ الشاشة):
 * اختيار خلية ← رقم ← تراجع ← إعادة، ثم "موت العملية": ViewModel جديد بالمعاملات نفسها يستأنف اللوحة كما هي.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi") // هاتف شائع
class GameInteractionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>() // القاعدة

    private fun handle() = SavedStateHandle(mapOf("variant" to "CLASSIC", "level" to "MEDIUM", "source" to "ENDLESS", "ref" to null, "fresh" to false)) // معاملات المسار

    @Test fun selectPlaceUndoRedoAndResumeAfterProcessDeath() { // السيناريو الكامل
        val app = compose.activity.application as SudoFunApp // التطبيق
        val c = app.container // الحاوية
        runBlocking { c.games.clear(); c.settings.setTheme(ThemeId.TRADITIONAL); c.settings.setIntroSeen(); Shots.seedGame(app, Variant.CLASSIC) } // لعبة محفوظة ثابتة
        val p = c.archive.byLevel.getValue(Level.MEDIUM).first() // اللغز نفسه
        val cell = p.givens.indices.filter { p.givens[it] == 0 }[8] // خلية فارغة بلا ملاحظات
        val d = p.solution[cell] // الرقم الصحيح
        val label = "Row ${cell / 9 + 1}, column ${cell % 9 + 1}" // وصف الخلية
        val cfg = Configuration(compose.activity.resources.configuration).apply { setLocale(Locale.ENGLISH) } // الإنجليزية
        val ctx = compose.activity.createConfigurationContext(cfg) // السياق
        val main = MainViewModel(c) // الرئيسي
        val game = GameViewModel(c, handle()) // اللعب
        compose.setContent { // المحتوى
            CompositionLocalProvider(LocalContext provides ctx, LocalConfiguration provides cfg) { // اللغة
                SudoFunTheme(Names.sudo(ThemeId.TRADITIONAL), darkTheme = false, reducedMotion = true) { // السمة
                    CompositionLocalProvider(LocalFormats provides Formats(ctx)) { GameScreen(game, main, {}, {}, {}) } // الشاشة
                }
            }
        }
        compose.waitUntil(30_000) { game.ui.value.game != null && main.settings.value != null } // التحميل
        compose.waitForIdle() // الاستقرار

        compose.onNode(hasContentDescription("$label, empty")).performClick() // اختيار الخلية
        compose.onNode(hasContentDescription("Number $d, ", substring = true)).performClick() // وضع الرقم
        compose.waitForIdle() // الاستقرار
        compose.onNode(hasContentDescription("$label, $d")).assertExistsCompat() // ظهر الرقم في الخلية
        assertThat(game.ui.value.game!!.values[cell]).isEqualTo(d) // والحالة تطابق

        compose.onNodeWithText("Undo").performClick() // تراجع
        compose.waitForIdle() // الاستقرار
        compose.onNode(hasContentDescription("$label, empty")).assertExistsCompat() // عادت فارغة
        compose.onNodeWithText("Redo").performClick() // إعادة
        compose.waitForIdle() // الاستقرار
        assertThat(game.ui.value.game!!.values[cell]).isEqualTo(d) // رجع الرقم

        // موت العملية: ViewModel جديد يقرأ من التخزين بالمعاملات نفسها
        compose.waitUntil(10_000) { runBlocking { c.games.get("endless-CLASSIC-MEDIUM")?.values?.get(cell) == d } } // الحفظ التلقائي وصل
        val revived = GameViewModel(c, handle()) // ViewModel جديد
        compose.waitUntil(30_000) { revived.ui.value.game != null } // التحميل
        assertThat(revived.ui.value.game!!.values[cell]).isEqualTo(d) // استؤنفت كما هي
        assertThat(revived.ui.value.game!!.history).isNotEmpty() // ومعها السجل
    }

    /** يتحقق من وجود عقدة واحدة على الأقل. */
    private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertExistsCompat() { assertExists() } // التحقق
}
