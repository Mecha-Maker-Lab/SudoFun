package com.mmlab.sudofun.data // حزمة البيانات

import android.content.Context // السياق
import com.mmlab.sudofun.domain.game.GameState // حالة اللعبة
import com.mmlab.sudofun.domain.lesson.Lesson // الدرس
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.model.parseDigits // التحويل
import com.mmlab.sudofun.domain.progress.Achievement // الإنجاز
import com.mmlab.sudofun.domain.progress.StatsBook // الإحصاءات
import kotlinx.coroutines.flow.Flow // تدفق
import kotlinx.coroutines.flow.first // أول قيمة
import kotlinx.serialization.builtins.ListSerializer // قائمة JSON

/** مستودع التقدم. */
class ProgressRepository(context: Context) {
    private val store = Stores.progress(context) // المخزن
    /** تدفق التقدم. */
    val data: Flow<ProgressData> = store.data // القراءة
    /** القيمة الحالية. */
    suspend fun current(): ProgressData = store.data.first() // أول قيمة
    /** تحديث ذري. */
    suspend fun update(f: (ProgressData) -> ProgressData): ProgressData = store.updateData(f) // الكتابة
    /** تحديث الإحصاءات. */
    suspend fun stats(f: (StatsBook) -> StatsBook) = update { it.copy(stats = f(it.stats)) } // الإحصاءات
    /** إضافة شارات. */
    suspend fun award(a: Set<Achievement>) = update { it.copy(achievements = it.achievements + a) } // الشارات
    /** مسح كل التقدم. */
    suspend fun clear() = store.updateData { ProgressData() } // المسح
}

/** مستودع الألعاب المحفوظة (حفظ تلقائي بعد كل حركة). */
class GamesRepository(context: Context) {
    private val store = Stores.games(context) // المخزن
    /** تدفق الألعاب. */
    val data: Flow<SavedGames> = store.data // القراءة
    /** لعبة خانة. */
    suspend fun get(slot: String): GameState? = store.data.first().games[slot] // القراءة
    /** حفظ لعبة. */
    suspend fun save(slot: String, s: GameState) { store.updateData { it.copy(games = it.games + (slot to s), last = slot) } } // الحفظ
    /** حذف لعبة (بعد الفوز أو تركها). */
    suspend fun remove(slot: String) { store.updateData { d -> d.copy(games = d.games - slot, last = d.last.takeIf { it != slot }) } } // الحذف
    /** مسح الكل. */
    suspend fun clear() { store.updateData { SavedGames() } } // المسح

    companion object { // الخانات
        /** خانة اللعبة: معرّف اللغز للأرشيف واليومي، والنمط والمستوى للعب اللانهائي. */
        fun slotOf(p: Puzzle): String = when (p.source) { Source.ARCHIVE, Source.DAILY -> p.id; else -> "endless-${p.variant.name}-${p.level.name}" } // المفتاح
    }
}

/** أرشيف الألغاز المضمّن: 100 لغز موثّق لكل مستوى كلاسيكي. */
class ArchiveRepository(private val context: Context) {
    /** كل الألغاز حسب المستوى (تُقرأ مرة واحدة عند الحاجة). */
    val byLevel: Map<Level, List<Puzzle>> by lazy { // القراءة الكسولة
        val counters = HashMap<Level, Int>() // ترقيم لكل مستوى
        context.assets.open("archive.txt").bufferedReader().readLines().filter { it.isNotBlank() }.map { line -> // كل سطر
            val (lv, g, s) = line.split(';') // الأجزاء
            val level = Level.valueOf(lv); val i = (counters[level] ?: 0) + 1; counters[level] = i // الترقيم
            Puzzle("archive-${level.name}-$i", Variant.CLASSIC, level, parseDigits(g), parseDigits(s), source = Source.ARCHIVE) // اللغز
        }.groupBy { it.level } // التجميع
    }
    /** لغز بالمعرّف. */
    fun byId(id: String): Puzzle? = byLevel.values.asSequence().flatten().firstOrNull { it.id == id } // البحث
}

/** دروس التقنيات المضمّنة. */
class LessonRepository(private val context: Context) {
    /** كل الدروس. */
    val all: List<Lesson> by lazy { AppJson.decodeFromString(ListSerializer(Lesson.serializer()), context.assets.open("lessons.json").bufferedReader().readText()) } // القراءة
    /** درس التقنية إن وُجد. */
    fun forTechnique(t: Technique): Lesson? = all.firstOrNull { it.technique == t } // البحث
}

/** مخزون الألغاز المولّدة مسبقًا: يملؤه عامل الخلفية، ويأخذ منه اللعب فلا ينتظر اللاعب. */
class PoolRepository(private val context: Context) {
    private val store = Stores.pool(context) // المخزن
    /** مفتاح المخزون. */
    private fun key(v: Variant, l: Level) = "${v.name}_${l.name}" // المفتاح

    /** يزرع المخزون أول مرة من الألغاز المضمّنة. */
    suspend fun seedIfNeeded() { // الزرع
        if (store.data.first().seeded) return // مزروع
        val bundled = AppJson.decodeFromString(ListSerializer(Puzzle.serializer()), context.assets.open("pool.json").bufferedReader().readText()) // المضمّن
        store.updateData { d -> d.copy(puzzles = bundled.groupBy { key(it.variant, it.level) }, seeded = true) } // الحفظ
    }

    /** عدد الألغاز الجاهزة. */
    suspend fun count(v: Variant, l: Level): Int = store.data.first().puzzles[key(v, l)].orEmpty().size // العد
    /** إضافة لغز مولّد. */
    suspend fun add(p: Puzzle) { store.updateData { d -> val k = key(p.variant, p.level); d.copy(puzzles = d.puzzles + (k to (d.puzzles[k].orEmpty() + p))) } } // الإضافة
    /** أخذ لغز (أو null إن فرغ المخزون). */
    suspend fun take(v: Variant, l: Level): Puzzle? { // الأخذ
        var taken: Puzzle? = null // المأخوذ
        store.updateData { d -> val list = d.puzzles[key(v, l)].orEmpty(); taken = list.firstOrNull(); if (taken == null) d else d.copy(puzzles = d.puzzles + (key(v, l) to list.drop(1))) } // الإزالة
        return taken // النتيجة
    }
    /** عدّاد البذور (لكل لغز مولّد بذرة جديدة). */
    suspend fun nextSeed(): Long = store.updateData { it.copy(counter = it.counter + 1) }.counter // العدّاد
}
