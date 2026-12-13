package com.mmlab.sudofun.ui.game // حزمة شاشة اللعب

import androidx.lifecycle.SavedStateHandle // حالة تنجو من موت العملية
import androidx.lifecycle.ViewModel // ViewModel
import androidx.lifecycle.viewModelScope // نطاق ViewModel
import androidx.navigation.toRoute // قراءة معاملات المسار
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.audio.Sfx // الأصوات
import com.mmlab.sudofun.core.AppContainer // الحاوية
import com.mmlab.sudofun.data.GamesRepository // الألعاب المحفوظة
import com.mmlab.sudofun.data.Settings // الإعدادات
import com.mmlab.sudofun.domain.game.GameEngine // محرك اللعب
import com.mmlab.sudofun.domain.game.GameState // حالة اللعب
import com.mmlab.sudofun.domain.game.HintResult // نتيجة التلميح
import com.mmlab.sudofun.domain.game.MoveEvent // أحداث الحركة
import com.mmlab.sudofun.domain.game.MoveResult // نتيجة الحركة
import com.mmlab.sudofun.domain.game.Status // حالة الجولة
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Daily // اليومي
import com.mmlab.sudofun.ui.nav.GameRoute // مسار اللعب
import com.mmlab.sudofun.ui.nav.ResultRoute // مسار النتيجة
import kotlinx.coroutines.Dispatchers // الخيوط
import kotlinx.coroutines.Job // مهمة
import kotlinx.coroutines.channels.Channel // قناة الأحداث
import kotlinx.coroutines.delay // انتظار
import kotlinx.coroutines.flow.MutableStateFlow // حالة
import kotlinx.coroutines.flow.StateFlow // حالة للقراءة
import kotlinx.coroutines.flow.receiveAsFlow // قراءة القناة
import kotlinx.coroutines.flow.update // تحديث
import kotlinx.coroutines.isActive // هل ما زال يعمل
import kotlinx.coroutines.launch // تشغيل
import kotlinx.coroutines.withContext // تبديل الخيط
import java.time.LocalDate // التاريخ

/** التلميح المفتوح: النتيجة وهل عُرض الشرح. */
data class HintUi(val result: HintResult, val explained: Boolean = false) // التلميح

/** حالة شاشة اللعب. */
data class GameUi(
    val loading: Boolean = true, // التحميل
    val error: Boolean = false, // فشل التحضير
    val game: GameState? = null, // الجولة
    val settings: Settings = Settings(), // الإعدادات
    val selected: Int = -1, // الخلية المحددة
    val notesMode: Boolean = false, // وضع الملاحظات
    val activeDigit: Int = 0, // الرقم النشط في وضع "الرقم أولًا"
    val hint: HintUi? = null, // التلميح المفتوح
    val hintOffer: Boolean = false, // عرض التلميح الإضافي بعد نفاد الثلاثة
    val paused: Boolean = false, // متوقفة مؤقتًا
    val title: Int = 0, // اسم النمط
) {
    /** هل الجولة جارية وقابلة للعب الآن؟ */
    val playable: Boolean get() = game?.status == Status.PLAYING && !paused && !loading // الفحص
}

/** أحداث لمرة واحدة. */
sealed interface GameEvent {
    /** صوت/اهتزاز. */ data class Play(val sfx: Sfx) : GameEvent // الصوت
    /** رسالة قصيرة. */ data class Message(val text: Int) : GameEvent // الرسالة
    /** الانتقال إلى النتيجة. */ data class Won(val route: ResultRoute) : GameEvent // الفوز
}

/** منطق شاشة اللعب: التحميل والاستئناف والحركات والتلميحات والمؤقت والحفظ بعد كل حركة. */
class GameViewModel(private val c: AppContainer, private val handle: SavedStateHandle) : ViewModel() {
    private val route = handle.toRoute<GameRoute>() // المسار
    private val variant = Variant.valueOf(route.variant) // النمط
    private val level = Level.valueOf(route.level) // المستوى
    private val source = Source.valueOf(route.source) // المصدر
    private var slot = "" // خانة الحفظ
    private val _ui = MutableStateFlow(GameUi(selected = handle["sel"] ?: -1, notesMode = handle["notes"] ?: false)) // الحالة
    /** الحالة للواجهة. */
    val ui: StateFlow<GameUi> = _ui // للقراءة
    private val events = Channel<GameEvent>(Channel.BUFFERED) // الأحداث
    /** تدفق الأحداث. */
    val eventFlow = events.receiveAsFlow() // للقراءة
    private var timer: Job? = null // المؤقت
    private var sinceSave = 0L // الوقت منذ آخر حفظ

    init { load() } // التحميل عند الإنشاء

    /** يحمّل الجولة: يستأنف المحفوظة أو ينشئ جديدة. */
    fun load() { // التحميل
        _ui.update { it.copy(loading = true, error = false) } // البدء
        viewModelScope.launch { // التشغيل
            runCatching { // حماية من أي فشل
                val settings = c.settings.current() // الإعدادات
                val fresh = route.fresh && handle.get<Boolean>("created") != true // لغز جديد مرة واحدة فقط (لا يتكرر بعد موت العملية)
                val (s, isNew) = when (source) { // حسب المصدر
                    Source.ARCHIVE -> { val p = withContext(Dispatchers.IO) { c.archive.byId(route.ref!!) }!!; slot = p.id; resumeOr(slot) { GameState(p, rules = settings.rules) } } // الأرشيف
                    Source.DAILY -> { val d = LocalDate.parse(route.ref!!); slot = Daily.id(d); resumeOr(slot) { GameState(c.puzzles.daily(d), rules = settings.rules) } } // اليومي
                    else -> { slot = "endless-${variant.name}-${level.name}"; if (fresh) GameState(c.puzzles.endless(variant, level), rules = settings.rules) to true else resumeOr(slot) { GameState(c.puzzles.endless(variant, level), rules = settings.rules) } } // اللانهائي
                }
                handle["created"] = true // أُنشئت الجولة
                val game = GameEngine.withRules(s, settings.rules) // القواعد الحالية
                if (isNew) { c.recorder.started(game); save(game) } // جولة جديدة تُحسب ملعوبة
                _ui.update { it.copy(loading = false, game = game, settings = settings, title = com.mmlab.sudofun.ui.common.Names.variant(variant)) } // الجاهزية
                observeSettings() // متابعة تغيّر الإعدادات
                startTimer() // المؤقت
            }.onFailure { _ui.update { it.copy(loading = false, error = true) } } // الخطأ
        }
    }

    /** يستأنف المحفوظ إن وُجد وكان غير منتهٍ، وإلا ينشئ جديدًا. */
    private suspend fun resumeOr(slot: String, create: suspend () -> GameState): Pair<GameState, Boolean> { // الاستئناف
        val saved = c.games.get(slot) // المحفوظ
        return if (saved != null && saved.status != Status.WON) saved to false else create() to true // استئناف أو جديد
    }

    /** يتابع الإعدادات (القواعد والمؤقت والإدخال) أثناء اللعب. */
    private fun observeSettings() { viewModelScope.launch { c.settings.settings.collect { s -> _ui.update { u -> u.copy(settings = s, game = u.game?.let { GameEngine.withRules(it, s.rules) }, activeDigit = if (s.numberFirst) u.activeDigit else 0) } } } } // التحديث

    /** مؤقت يتقدم كل ثانية أثناء اللعب فقط. */
    private fun startTimer() { // البدء
        timer?.cancel() // إلغاء السابق
        timer = viewModelScope.launch { // الحلقة
            while (isActive) { // حتى الإلغاء
                delay(1000) // ثانية
                val u = _ui.value // الحالة
                if (u.playable) { // أثناء اللعب فقط
                    val g = GameEngine.tick(u.game!!, 1000) // التقدم
                    _ui.update { it.copy(game = g) } // التحديث
                    sinceSave += 1000; if (sinceSave >= 10_000) save(g) // حفظ دوري للوقت
                }
            }
        }
    }

    /** يحفظ الجولة في الخلفية (نطاق التطبيق حتى لا يُلغى بإغلاق الشاشة). */
    private fun save(g: GameState) { sinceSave = 0; val s = slot; c.scope.launch { c.games.save(s, g) } } // الحفظ

    /** يطبق حالة جديدة ويحفظها. */
    private fun commit(g: GameState) { _ui.update { it.copy(game = g) }; save(g) } // التطبيق

    /** تحديد خلية. */
    fun select(cell: Int) { // التحديد
        val u = _ui.value; if (!u.playable) return // غير متاح
        handle["sel"] = cell; _ui.update { it.copy(selected = cell) } // الحفظ
        if (u.settings.numberFirst && u.activeDigit > 0) input(u.activeDigit) // الرقم أولًا: وضع مباشر
    }

    /** لمس زر رقم. */
    fun digit(d: Int) { // الرقم
        val u = _ui.value; if (!u.playable) return // غير متاح
        if (u.settings.numberFirst) { _ui.update { it.copy(activeDigit = if (it.activeDigit == d) 0 else d) }; return } // تبديل الرقم النشط
        if (u.selected < 0) { events.trySend(GameEvent.Message(R.string.game_select_cell_first)); return } // لا خلية
        input(d) // الإدخال
    }

    /** إدخال رقم أو ملاحظة في الخلية المحددة. */
    fun input(d: Int) { // الإدخال
        val u = _ui.value; val g = u.game ?: return; val cell = u.selected // الحالة
        if (!u.playable || cell < 0 || g.isGiven(cell)) return // غير مسموح
        if (u.notesMode) { if (g.values[cell] == 0) { commit(GameEngine.toggleNote(g, cell, d)); events.trySend(GameEvent.Play(Sfx.NOTE)) }; return } // ملاحظة
        handle(GameEngine.place(g, cell, d)) // وضع الرقم
    }

    /** يعالج نتيجة الحركة: الصوت والحفظ والفوز وانتهاء الأخطاء. */
    private fun handle(r: MoveResult) { // المعالجة
        commit(r.state) // الحفظ
        when (r.event) { // حسب الحدث
            MoveEvent.PLACED, MoveEvent.NONE -> if (r.event == MoveEvent.PLACED) events.trySend(GameEvent.Play(Sfx.CLICK)) // نقرة الترس
            MoveEvent.MISTAKE -> events.trySend(GameEvent.Play(Sfx.ERROR)) // خطأ
            MoveEvent.FAILED -> { events.trySend(GameEvent.Play(Sfx.FAIL)); c.scope.launch { c.recorder.lost(r.state) } } // انتهت الأخطاء
            MoveEvent.FULL_WITH_ERRORS -> events.trySend(GameEvent.Message(R.string.game_full_with_errors)) // ممتلئة بأخطاء
            MoveEvent.WON -> win(r.state) // الفوز
        }
    }

    /** الفوز: التسجيل ثم الانتقال إلى النتيجة. */
    private fun win(g: GameState) { // الفوز
        timer?.cancel(); events.trySend(GameEvent.Play(Sfx.WIN)) // الصوت
        viewModelScope.launch { // التسجيل
            val w = withContext(Dispatchers.IO) { c.recorder.won(g) } // الحفظ
            events.send(GameEvent.Won(ResultRoute(variant.name, level.name, source.name, route.ref, w.score, w.timeMs, w.mistakes, w.hints, w.bestTime, w.bestScore, w.badges.joinToString(",") { it.name }, w.monthComplete))) // الانتقال
        }
    }

    /** محو الخلية المحددة. */
    fun erase() { val u = _ui.value; val g = u.game ?: return; if (u.playable && u.selected >= 0) commit(GameEngine.erase(g, u.selected)) } // المحو
    /** تراجع. */
    fun undo() { val u = _ui.value; if (u.playable) commit(GameEngine.undo(u.game!!)) } // التراجع
    /** إعادة. */
    fun redo() { val u = _ui.value; if (!u.playable) return; val g = GameEngine.redo(u.game!!); commit(g); if (g.status == Status.WON) win(g) } // الإعادة
    /** ملاحظات تلقائية. */
    fun autoNotes() { val u = _ui.value; if (u.playable) commit(GameEngine.autoNotes(u.game!!)) } // التعبئة
    /** تبديل وضع الملاحظات. */
    fun toggleNotes() { val v = !_ui.value.notesMode; handle["notes"] = v; _ui.update { it.copy(notesMode = v) } } // التبديل

    /** تحريك التحديد بالأسهم (اللوحة دائمًا من اليسار لليمين). */
    fun move(dr: Int, dc: Int) { // التحريك
        val u = _ui.value; val n = u.game?.puzzle?.grid?.size ?: return // الحجم
        val cur = if (u.selected < 0) 0 else u.selected // البداية
        val r = (cur / n + dr).coerceIn(0, n - 1); val col = (cur % n + dc).coerceIn(0, n - 1) // الموضع الجديد
        handle["sel"] = r * n + col; _ui.update { it.copy(selected = r * n + col) } // التحديث
    }

    /** طلب تلميح: يُحسب عند فتحه، أو يعرض التلميح الإضافي بعد نفاد الثلاثة. */
    fun requestHint() { // الطلب
        val u = _ui.value; val g = u.game ?: return; if (!u.playable || u.hint != null) return // غير متاح
        if (!GameEngine.canHint(g)) { _ui.update { it.copy(hintOffer = true) }; return } // نفدت
        val h = GameEngine.findHint(g) // البحث عن الخطوة التالية
        val counted = GameEngine.consumeHint(g) // العد
        commit(counted); _ui.update { it.copy(hint = HintUi(h), hintOffer = false, selected = focusCell(h)) } // الفتح
        events.trySend(GameEvent.Play(Sfx.HINT)) // لمسة السمة
    }

    /** الخلية التي يدور حولها التلميح. */
    private fun focusCell(h: HintResult): Int = when (h) { is HintResult.WrongCell -> h.cell; is HintResult.Reveal -> h.cell; is HintResult.Logical -> h.step.placements.firstOrNull()?.cell ?: h.step.eliminations.firstOrNull()?.cell ?: _ui.value.selected } // الخلية

    /** عرض شرح التقنية. */
    fun explainHint() { _ui.update { it.copy(hint = it.hint?.copy(explained = true)) } } // الشرح
    /** كشف التلميح (تطبيقه). */
    fun revealHint() { val u = _ui.value; val h = u.hint ?: return; _ui.update { it.copy(hint = null) }; handle(GameEngine.applyHint(u.game!!, h.result)) } // الكشف
    /** إغلاق التلميح. */
    fun closeHint() { _ui.update { it.copy(hint = null, hintOffer = false) } } // الإغلاق
    /** فتح التلميح الإضافي (بعد إعلان أو مجانًا) ثم طلبه. */
    fun unlockExtraHint() { val g = _ui.value.game ?: return; commit(GameEngine.unlockExtraHint(g)); _ui.update { it.copy(hintOffer = false) }; requestHint() } // الفتح

    /** الفرصة الثانية بعد الخطأ الثالث. */
    fun secondChance() { val g = _ui.value.game ?: return; commit(GameEngine.secondChance(g)) } // الفرصة
    /** إعادة اللغز من البداية. */
    fun restart() { val g = _ui.value.game ?: return; val n = GameEngine.restart(g); commit(n); _ui.update { it.copy(hint = null, selected = -1, paused = false) }; c.scope.launch { c.recorder.started(n) } } // الإعادة

    /** إيقاف مؤقت (يُستدعى أيضًا عند الذهاب للخلفية). */
    fun pause() { val u = _ui.value; val g = u.game ?: return; if (g.status != Status.PLAYING || u.paused) return; _ui.update { it.copy(paused = true) }; save(g) } // الإيقاف
    /** استئناف. */
    fun resume() { _ui.update { it.copy(paused = false) } } // الاستئناف

    override fun onCleared() { _ui.value.game?.let { if (it.status == Status.PLAYING && slot.isNotEmpty()) save(it) }; super.onCleared() } // حفظ أخير
}
