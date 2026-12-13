package com.mmlab.sudofun // الحزمة

import android.content.res.Configuration // إعدادات اللغة والمظهر
import androidx.activity.ComponentActivity // نشاط الاختبار
import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // القيم السياقية
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.platform.LocalConfiguration // الإعدادات
import androidx.compose.ui.platform.LocalContext // السياق
import androidx.compose.ui.platform.LocalLayoutDirection // الاتجاه
import androidx.compose.ui.platform.LocalResources // الموارد
import androidx.compose.ui.test.junit4.createAndroidComposeRule // قاعدة Compose
import androidx.compose.ui.test.onAllNodesWithText // البحث بالنص
import androidx.compose.ui.test.onRoot // الجذر
import androidx.compose.ui.unit.LayoutDirection // الاتجاه
import androidx.lifecycle.SavedStateHandle // الحالة
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityCheckOptions // خيارات فحص الوصول
import com.github.takahirom.roborazzi.RoborazziATFAccessibilityChecker // فاحص الوصول
import com.github.takahirom.roborazzi.captureRoboImage // اللقطة
import com.github.takahirom.roborazzi.checkRoboAccessibility // فحص الوصول
import com.google.android.apps.common.testing.accessibility.framework.AccessibilityCheckPreset // مجموعة الفحوص
import com.mmlab.sudofun.core.Formats // التنسيق
import com.mmlab.sudofun.data.ThemeId // السمة
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.designsystem.theme.SudoFunTheme // السمة
import com.mmlab.sudofun.domain.game.GameEngine // المحرك
import com.mmlab.sudofun.domain.game.GameState // الحالة
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Achievement // الإنجازات
import com.mmlab.sudofun.domain.progress.StatsBook // الإحصاءات
import com.mmlab.sudofun.ui.AnimatedSplash // الافتتاحية
import com.mmlab.sudofun.ui.MainViewModel // ViewModel
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.game.GameScreen // اللعب
import com.mmlab.sudofun.ui.game.GameViewModel // منطق اللعب
import com.mmlab.sudofun.ui.nav.ResultRoute // النتيجة
import com.mmlab.sudofun.ui.screens.* // الشاشات
import kotlinx.coroutines.runBlocking // تشغيل متزامن
import org.junit.Rule // القاعدة
import org.junit.Test // اختبار
import org.junit.runner.RunWith // المشغّل
import org.robolectric.ParameterizedRobolectricTestRunner // مشغّل بمعاملات
import org.robolectric.annotation.Config // الإعدادات
import org.robolectric.annotation.GraphicsMode // رسم حقيقي
import java.time.LocalDate // التاريخ
import java.util.Locale // اللغة

/**
 * لقطات كل الشاشات بالعربية والإنجليزية × الفاتح والداكن، مع فحص الوصول الآلي (ATF) على كل شاشة.
 * التسجيل: ./gradlew :app:recordRoborazziDebug  — اللقطات في app/build/outputs/roborazzi
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest(private val lang: String, private val dark: Boolean) {
    companion object { // المعاملات
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}-dark={1}")
        fun params() = listOf(arrayOf<Any>("ar", false), arrayOf<Any>("ar", true), arrayOf<Any>("en", false), arrayOf<Any>("en", true)) // الأربعة
    }

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>() // القاعدة

    /** يجهز البيانات ويعرض الشاشة ويلتقطها ويفحص الوصول. */
    fun shot(name: String, theme: ThemeId = ThemeId.TRADITIONAL, seed: suspend (SudoFunApp) -> Unit = {}, content: @Composable (MainViewModel) -> Unit) = Shots.shot(compose, lang, dark, name, theme, seed, content) // اللقطة

    @Test fun splash() = shot("00_splash") { AnimatedSplash {} } // الافتتاحية
    @Test fun home() = shot("01_home", seed = Shots::seedProgress) { vm -> HomeScreen(vm, {}, {}) } // الرئيسية
    @Test fun game() = shot("02_game", seed = { Shots.seedGame(it, Variant.CLASSIC) }) { vm -> Shots.Game(vm, Variant.CLASSIC) } // اللعب
    @Test fun gameKids() = shot("03_kids", seed = { Shots.seedGame(it, Variant.KIDS6) }) { vm -> Shots.Game(vm, Variant.KIDS6) } // الأطفال
    @Test fun gameKiller() = shot("04_killer", seed = { Shots.seedGame(it, Variant.KILLER) }) { vm -> Shots.Game(vm, Variant.KILLER) } // Killer
    @Test fun gameDiagonal() = shot("05_diagonal", seed = { Shots.seedGame(it, Variant.DIAGONAL) }) { vm -> Shots.Game(vm, Variant.DIAGONAL) } // القطري
    @Test fun daily() = shot("06_daily", seed = Shots::seedProgress) { vm -> DailyScreen(vm, {}, {}) } // اليومي
    @Test fun trophies() = shot("07_trophies", seed = Shots::seedProgress) { vm -> TrophiesScreen(vm) {} } // الكؤوس
    @Test fun stats() = shot("08_stats", seed = Shots::seedProgress) { vm -> StatsScreen(vm) } // الإحصاءات
    @Test fun archive() = shot("09_archive", seed = Shots::seedProgress) { vm -> ArchiveScreen(vm, Level.HARD, {}, {}) } // الأرشيف
    @Test fun result() = shot("10_result") { vm -> ResultScreen(vm, ResultRoute("CLASSIC", "HARD", "ENDLESS", null, 2310, 612_000, 1, 0, true, false, "FIRST_WIN,NO_HINTS", false), {}, {}, {}) } // النتيجة
    @Test fun themes() = shot("11_themes", theme = ThemeId.ARABIC) { vm -> ThemesScreen(vm) {} } // السمات
    @Test fun howTo() = shot("12_howto") { vm -> HowToScreen(vm, {}, {}, {}) } // طريقة اللعب
    @Test fun lesson() = shot("13_lesson") { vm -> LessonScreen(vm, Technique.HIDDEN_SINGLE) {} } // الدرس
    @Test fun kidsRules() = shot("14_kids_rules") { KidsRulesScreen({}, {}) } // قواعد الأطفال
    @Test fun settings() = shot("15_settings") { vm -> SettingsScreen(vm, {}, {}) } // الإعدادات
}

/** لقطات السمات الأربع × الفاتح والداكن (8 تركيبات) على شاشة اللعب. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ThemeScreenshotTest(private val theme: ThemeId, private val dark: Boolean) {
    companion object { // المعاملات
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}-dark={1}")
        fun params() = ThemeId.entries.flatMap { t -> listOf(arrayOf<Any>(t, false), arrayOf<Any>(t, true)) } // الثمانية
    }

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>() // القاعدة

    @Test fun game() = Shots.shot(compose, "ar", dark, "theme_game_${theme.name.lowercase()}", theme, { Shots.seedGame(it, Variant.CLASSIC) }) { vm -> Shots.Game(vm, Variant.CLASSIC) } // اللعب بالسمة
    @Test fun home() = Shots.shot(compose, "en", dark, "theme_home_${theme.name.lowercase()}", theme, Shots::seedProgress) { vm -> HomeScreen(vm, {}, {}) } // الرئيسية بالسمة
}

/** أدوات مشتركة للقطات. */
object Shots {
    /** يعرض المحتوى باللغة والمظهر والسمة، ثم يلتقط ويفحص الوصول (أي خطأ ATF يُفشل الاختبار). */
    fun shot(compose: androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, ComponentActivity>, lang: String, dark: Boolean, name: String, theme: ThemeId, seed: suspend (SudoFunApp) -> Unit, content: @Composable (MainViewModel) -> Unit) { // اللقطة
        val app = compose.activity.application as SudoFunApp // التطبيق
        val locale = if (lang == "ar") Locale.forLanguageTag("ar-u-nu-latn") else Locale.ENGLISH // اللغة
        val cfg = Configuration(compose.activity.resources.configuration).apply { setLocale(locale); setLayoutDirection(locale); uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO } // الإعدادات
        val ctx = compose.activity.createConfigurationContext(cfg) // سياق باللغة
        runBlocking { app.container.progress.clear(); app.container.games.clear(); app.container.settings.setTheme(theme); app.container.settings.setIntroSeen(); repeat(2) { app.container.settings.markSessionEnded() }; seed(app) } // بيانات نظيفة ثابتة
        val vm = MainViewModel(app.container) // ViewModel
        compose.setContent { // المحتوى
            CompositionLocalProvider(LocalContext provides ctx, LocalResources provides ctx.resources, LocalConfiguration provides cfg, LocalLayoutDirection provides if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr) { // اللغة
                SudoFunTheme(Names.sudo(theme), darkTheme = dark, reducedMotion = true) { // السمة بلا حركة
                    CompositionLocalProvider(LocalFormats provides Formats(ctx)) { Box(Modifier.fillMaxSize().background(Sudo.colors.background)) { content(vm) } } // الشاشة
                }
            }
        }
        compose.waitUntil(30_000) { vm.settings.value != null } // انتظار الإعدادات
        val loading = ctx.getString(com.mmlab.sudofun.R.string.state_loading) // نص التحميل بهذه اللغة
        compose.waitUntil(30_000) { compose.mainClock.advanceTimeBy(100); compose.onAllNodesWithText(loading, substring = true).fetchSemanticsNodes().isEmpty() } // انتظار انتهاء القراءة من الأصول
        compose.mainClock.advanceTimeBy(2_000) // استقرار التحميل والحركات
        compose.waitForIdle() // الاستقرار
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/${name}_${lang}_${if (dark) "dark" else "light"}.png") // اللقطة
        compose.onRoot().checkRoboAccessibility(RoborazziATFAccessibilityCheckOptions(RoborazziATFAccessibilityChecker(AccessibilityCheckPreset.LATEST, boardCellSize), RoborazziATFAccessibilityChecker.CheckLevel.Error)) // فحص الوصول (الاستثناء الوحيد: حجم خلايا اللوحة)
    }

    /**
     * الاستثناء الوحيد الموثّق: خلية لوحة 9×9 على هاتف بعرض 360-411dp لا يمكن أن تبلغ 48dp (9 × 48 = 432dp).
     * البدائل المتاحة: اللوحة تأخذ كامل العرض، ولوحة المفاتيح بالأسهم، ووصف دلالي لكل خلية لقارئ الشاشة،
     * وخلايا أكبر في الوضع الأفقي والأجهزة اللوحية. كل أهداف اللمس الأخرى تُفحص بلا استثناء.
     */
    private val boardCellSize = object : org.hamcrest.TypeSafeMatcher<Any>() { // المطابق
        override fun describeTo(d: org.hamcrest.Description) { d.appendText("board cell touch target") } // الوصف
        override fun matchesSafely(item: Any): Boolean { // المطابقة
            val (check, element) = when (item) { // النوع
                is com.google.android.apps.common.testing.accessibility.framework.AccessibilityViewCheckResult -> item.accessibilityHierarchyCheck to item.element // نتيجة عرض
                is com.google.android.apps.common.testing.accessibility.framework.AccessibilityHierarchyCheckResult -> item.sourceCheckClass to item.element // نتيجة شجرة
                else -> return false // غير ذلك
            }
            val id = element?.resourceName.orEmpty() // معرّف العنصر
            return check == com.google.android.apps.common.testing.accessibility.framework.checks.TouchTargetSizeCheck::class.java && id.endsWith(com.mmlab.sudofun.ui.game.CELL_TAG) // خلية لوحة فقط
        }
    }

    /** تقدم ثابت للعرض: إحصاءات وأيام يومية وشارات وألغاز أرشيف. */
    suspend fun seedProgress(app: SudoFunApp) { // الزرع
        val today = LocalDate.now() // اليوم
        var book = StatsBook() // الإحصاءات
        repeat(5) { book = book.started(Variant.CLASSIC, Level.EASY).won(Variant.CLASSIC, Level.EASY, 300_000L + it * 20_000, 1400 + it * 10) } // سهل
        repeat(3) { book = book.started(Variant.CLASSIC, Level.HARD).won(Variant.CLASSIC, Level.HARD, 900_000L, 2200) }; book = book.started(Variant.CLASSIC, Level.HARD).lost(Variant.CLASSIC, Level.HARD) // صعب
        val days = (1..6).map { today.minusDays(it.toLong()).toString() }.toSet() + (1..today.minusMonths(1).lengthOfMonth()).map { java.time.YearMonth.from(today.minusMonths(1)).atDay(it).toString() } // أيام
        app.container.progress.update { it.copy(stats = book, dailyDone = days, archiveSolved = (1..12).map { i -> "archive-HARD-$i" }.toSet(), achievements = setOf(Achievement.FIRST_WIN, Achievement.FLAWLESS, Achievement.EASY_DONE, Achievement.HARD_DONE, Achievement.MONTH_TROPHY)) } // الحفظ
    }

    /** جولة محفوظة ثابتة لكل نمط (بعض الأرقام والملاحظات). */
    suspend fun seedGame(app: SudoFunApp, v: Variant) { // الزرع
        val c = app.container // الحاوية
        val p = when (v) { // اللغز
            Variant.CLASSIC -> c.archive.byLevel.getValue(Level.MEDIUM).first() // من الأرشيف
            Variant.KILLER -> { c.pool.seedIfNeeded(); c.pool.take(Variant.KILLER, Level.MEDIUM)!! } // من المخزون المضمّن
            Variant.DIAGONAL -> { c.pool.seedIfNeeded(); c.pool.take(Variant.DIAGONAL, Level.HARD)!! } // من المخزون المضمّن
            else -> com.mmlab.sudofun.domain.gen.Generator.generate(v, Level.EASY, kotlin.random.Random(7), "shot") // توليد ثابت البذرة
        }.copy(source = com.mmlab.sudofun.domain.model.Source.ENDLESS) // لا نهائي
        var s = GameState(p, started = true, elapsedMs = 245_000) // الحالة
        val empty = p.givens.indices.filter { p.givens[it] == 0 } // الفارغة
        empty.take(4).forEach { s = GameEngine.place(s, it, p.solution[it]).state } // أرقام صحيحة
        empty.drop(4).take(3).forEach { cell -> listOf(p.solution[cell], (p.solution[cell] % p.grid.size) + 1).forEach { d -> s = GameEngine.toggleNote(s, cell, d) } } // ملاحظات
        c.games.save("endless-${v.name}-${p.level.name}", s) // الحفظ
    }

    /** شاشة اللعب لجولة محفوظة. */
    @Composable
    fun Game(vm: MainViewModel, v: Variant) { // اللعب
        val level = when (v) { Variant.CLASSIC -> Level.MEDIUM; Variant.KILLER -> Level.MEDIUM; Variant.DIAGONAL -> Level.HARD; else -> Level.EASY } // المستوى
        val handle = SavedStateHandle(mapOf("variant" to v.name, "level" to level.name, "source" to "ENDLESS", "ref" to null, "fresh" to false, "sel" to 10)) // معاملات المسار
        val gvm = androidx.compose.runtime.remember { GameViewModel(vm.c, handle) } // المنطق
        GameScreen(gvm, vm, {}, {}, {}) // الشاشة
    }
}
