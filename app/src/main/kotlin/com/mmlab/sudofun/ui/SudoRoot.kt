package com.mmlab.sudofun.ui // حزمة الواجهة

import android.content.ActivityNotFoundException // لا تطبيق مناسب
import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.isSystemInDarkTheme // وضع النظام
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.consumeWindowInsets // استهلاك الحواف
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.material3.NavigationBar // الشريط السفلي
import androidx.compose.material3.NavigationBarItem // عنصر الشريط
import androidx.compose.material3.NavigationBarItemDefaults // ألوان العنصر
import androidx.compose.material3.Scaffold // الهيكل
import androidx.compose.material3.SnackbarHost // مضيف الرسائل
import androidx.compose.material3.SnackbarHostState // حالة الرسائل
import androidx.compose.material3.SnackbarResult // نتيجة الرسالة
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // توفير القيم
import androidx.compose.runtime.LaunchedEffect // أثر
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.remember // تذكر
import androidx.compose.runtime.saveable.rememberSaveable // تذكر دائم
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.platform.LocalConfiguration // الإعدادات
import androidx.compose.ui.platform.LocalContext // السياق
import androidx.compose.ui.res.stringResource // النصوص
import androidx.lifecycle.compose.collectAsStateWithLifecycle // جمع آمن
import androidx.lifecycle.createSavedStateHandle // SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel // ViewModel في Compose
import androidx.lifecycle.viewmodel.initializer // المُنشئ
import androidx.lifecycle.viewmodel.viewModelFactory // المصنع
import androidx.navigation.NavDestination.Companion.hasRoute // فحص المسار
import androidx.navigation.NavGraph.Companion.findStartDestination // البداية
import androidx.navigation.compose.NavHost // مضيف التنقل
import androidx.navigation.compose.composable // وجهة
import androidx.navigation.compose.currentBackStackEntryAsState // الوجهة الحالية
import androidx.navigation.compose.rememberNavController // المتحكم
import androidx.navigation.toRoute // قراءة المعاملات
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.core.Formats // التنسيق
import com.mmlab.sudofun.data.Appearance // المظهر
import com.mmlab.sudofun.designsystem.R as DR // الأيقونات
import com.mmlab.sudofun.designsystem.component.SudoIcon // الأيقونة
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.designsystem.theme.SudoFunTheme // السمة
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.ui.common.ExternalLauncher // الخروج
import com.mmlab.sudofun.ui.common.LocalExternal // الخروج
import com.mmlab.sudofun.ui.common.LocalFormats // التنسيق
import com.mmlab.sudofun.ui.common.LocalGate // البوابة
import com.mmlab.sudofun.ui.common.Names // الأسماء
import com.mmlab.sudofun.ui.common.ParentalGate // البوابة
import com.mmlab.sudofun.ui.common.ParentalGateDialog // حوار البوابة
import com.mmlab.sudofun.ui.game.GameScreen // اللعب
import com.mmlab.sudofun.ui.game.GameViewModel // منطق اللعب
import com.mmlab.sudofun.ui.nav.* // المسارات
import com.mmlab.sudofun.ui.screens.* // الشاشات

/** تبويب في الشريط السفلي. */
private data class Tab(val route: Any, val label: Int, val icon: Int) // التبويب

/** التبويبات الأربعة. */
private val tabs = listOf(Tab(HomeRoute, R.string.nav_home, DR.drawable.ic_home), Tab(DailyRoute, R.string.nav_daily, DR.drawable.ic_calendar_month), Tab(StatsRoute, R.string.nav_stats, DR.drawable.ic_bar_chart), Tab(SettingsRoute, R.string.nav_settings, DR.drawable.ic_settings)) // القائمة

/** جذر الواجهة: السمة (8 تركيبات)، التنقل، الرسائل، بوابة الوالدين، والشاشة الافتتاحية. */
@Composable
fun SudoRoot(vm: MainViewModel, showSplash: Boolean) { // الجذر
    val s by vm.settings.collectAsStateWithLifecycle() // الإعدادات
    val dark = when (s?.appearance) { Appearance.DARK -> true; Appearance.LIGHT -> false; else -> isSystemInDarkTheme() } // المظهر
    SudoFunTheme(theme = Names.sudo(s?.theme ?: com.mmlab.sudofun.data.ThemeId.TRADITIONAL), darkTheme = dark) { // السمة
        val ctx = LocalContext.current // السياق
        val formats = remember(LocalConfiguration.current) { Formats(ctx) } // التنسيق
        var gateAction by remember { mutableStateOf<(() -> Unit)?>(null) } // الإجراء المنتظر
        val gate = remember { ParentalGate { a -> gateAction = a } } // البوابة
        val external = remember { ExternalLauncher { i -> gateAction = { try { ctx.startActivity(i) } catch (_: ActivityNotFoundException) { vm.message(UiMessage(R.string.no_app_found)) } } } } // الخروج عبر البوابة
        var splash by rememberSaveable { mutableStateOf(showSplash) } // الافتتاحية مرة لكل تشغيل
        CompositionLocalProvider(LocalFormats provides formats, LocalGate provides gate, LocalExternal provides external) { // القيم
            Box(Modifier.fillMaxSize().background(Sudo.colors.background)) { // الحاوية
                if (s != null) AppScaffold(vm) // التطبيق بعد قراءة الإعدادات
                if (splash) AnimatedSplash { splash = false } // الافتتاحية
            }
            gateAction?.let { a -> ParentalGateDialog(onPass = { gateAction = null; a() }, onDismiss = { gateAction = null }) } // حوار البوابة
        }
    }
}

/** الهيكل مع الشريط السفلي ومضيف التنقل. */
@Composable
private fun AppScaffold(vm: MainViewModel) { // الهيكل
    val nav = rememberNavController() // المتحكم
    val entry by nav.currentBackStackEntryAsState() // الوجهة
    val dest = entry?.destination // الوجهة الحالية
    val showBar = tabs.any { t -> dest?.hasRoute(t.route::class) == true } // الشريط في التبويبات فقط
    val snack = remember { SnackbarHostState() } // الرسائل
    val msg by vm.message.collectAsStateWithLifecycle() // الرسالة
    val msgText = msg?.let { stringResource(it.text) }; val msgAction = msg?.action?.let { stringResource(it) } // النصوص
    LaunchedEffect(msg) { val m = msg ?: return@LaunchedEffect; val r = snack.showSnackbar(msgText!!, msgAction); if (r == SnackbarResult.ActionPerformed) m.onAction?.invoke(); vm.messageShown() } // العرض
    val c = Sudo.colors // الألوان
    fun go(route: Any) = nav.navigate(route) { popUpTo(nav.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } // تنقل التبويبات
    Scaffold( // الهيكل
        containerColor = c.background, // الخلفية
        snackbarHost = { SnackbarHost(snack) }, // الرسائل
        bottomBar = { if (showBar) NavigationBar(containerColor = c.surface) { tabs.forEach { t -> val sel = dest?.hasRoute(t.route::class) == true; NavigationBarItem(selected = sel, onClick = { go(t.route) }, icon = { SudoIcon(t.icon, null) }, label = { Text(stringResource(t.label)) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = c.onAccent, indicatorColor = c.accent, selectedTextColor = c.ink, unselectedIconColor = c.inkMuted, unselectedTextColor = c.inkMuted)) } } }, // الشريط
    ) { pad -> // المحتوى
        NavHost(nav, startDestination = HomeRoute, modifier = Modifier.padding(pad).consumeWindowInsets(pad)) { // المضيف
            composable<HomeRoute> { HomeScreen(vm, onPlay = { nav.navigate(it) }, onOpen = { nav.navigate(it) }) } // الرئيسية
            composable<DailyRoute> { DailyScreen(vm, onPlay = { nav.navigate(it) }, onTrophies = { nav.navigate(TrophiesRoute) }) } // اليومي
            composable<StatsRoute> { StatsScreen(vm) } // الإحصاءات
            composable<SettingsRoute> { SettingsScreen(vm, onThemes = { nav.navigate(ThemesRoute) }, onHowTo = { nav.navigate(HowToRoute) }) } // الإعدادات
            composable<TrophiesRoute> { TrophiesScreen(vm, onBack = { nav.popBackStack() }) } // الكؤوس
            composable<ThemesRoute> { ThemesScreen(vm, onBack = { nav.popBackStack() }) } // السمات
            composable<HowToRoute> { HowToScreen(vm, onBack = { nav.popBackStack() }, onLesson = { nav.navigate(LessonRoute(it.name)) }, onKids = { nav.navigate(KidsRulesRoute()) }) } // طريقة اللعب
            composable<KidsRulesRoute> { e -> val r = e.toRoute<KidsRulesRoute>(); KidsRulesScreen(onBack = { nav.popBackStack() }, onGo = { nav.popBackStack(); r.variant?.let { v -> nav.navigate(GameRoute(v, "EASY", Source.ENDLESS.name)) } }) } // قواعد الأطفال
            composable<LessonRoute> { e -> LessonScreen(vm, Technique.valueOf(e.toRoute<LessonRoute>().technique), onBack = { nav.popBackStack() }) } // الدرس
            composable<ArchiveRoute> { e -> ArchiveScreen(vm, com.mmlab.sudofun.domain.model.Level.valueOf(e.toRoute<ArchiveRoute>().level), onBack = { nav.popBackStack() }, onPlay = { nav.navigate(it) }) } // الأرشيف
            composable<GameRoute> { // اللعب
                val gvm: GameViewModel = viewModel(factory = viewModelFactory { initializer { GameViewModel(vm.c, createSavedStateHandle()) } }) // المنطق
                GameScreen(gvm, vm, onBack = { nav.popBackStack() }, onWon = { r -> nav.navigate(r) { popUpTo<GameRoute> { inclusive = true } } }, onLesson = { nav.navigate(LessonRoute(it.name)) }) // الشاشة
            }
            composable<ResultRoute> { e -> ResultScreen(vm, e.toRoute(), onHome = { nav.popBackStack(HomeRoute, inclusive = false) }, onNext = { r -> nav.navigate(r) { popUpTo<ResultRoute> { inclusive = true } } }, onDaily = { nav.popBackStack(); go(DailyRoute) }) } // النتيجة
        }
    }
}
