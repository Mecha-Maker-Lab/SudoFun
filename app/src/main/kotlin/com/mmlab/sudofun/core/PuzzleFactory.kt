package com.mmlab.sudofun.core // حزمة البنية الأساسية

import com.mmlab.sudofun.data.PoolRepository // مخزون الألغاز الجاهزة
import com.mmlab.sudofun.domain.gen.Generator // المولّد
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Daily // التحدي اليومي
import kotlinx.coroutines.CoroutineScope // النطاق
import kotlinx.coroutines.Dispatchers // الخيوط
import kotlinx.coroutines.Job // مهمة
import kotlinx.coroutines.launch // تشغيل
import kotlinx.coroutines.sync.Mutex // قفل
import kotlinx.coroutines.sync.withLock // استخدام القفل
import kotlinx.coroutines.withContext // تبديل الخيط
import java.time.LocalDate // التاريخ
import java.util.concurrent.ConcurrentHashMap // ذاكرة آمنة
import kotlin.random.Random // العشوائية

/**
 * مصدر الألغاز اللانهائية: الأنماط السريعة تولَّد فورًا على خيط الحساب، والمستويات البطيئة
 * (كلاسيكي خبير/محترف/أقصى، القطري الصعب، Killer المتوسط والصعب) تُؤخذ من مخزون يُعاد ملؤه في الخلفية
 * حتى لا ينتظر اللاعب أبدًا. ألغاز التحدي اليومي تُحسب مسبقًا وتُحفظ في الذاكرة.
 */
class PuzzleFactory(private val pool: PoolRepository, private val scope: CoroutineScope) {
    /** الحد الأدنى لكل مستوى بطيء في المخزون. */
    private val target = 3 // ثلاثة جاهزة دائمًا
    private val refillLock = Mutex() // تعبئة واحدة في كل مرة
    private var refillJob: Job? = null // مهمة التعبئة الجارية
    private val dailyCache = ConcurrentHashMap<LocalDate, Puzzle>() // ألغاز الأيام المحسوبة

    /** المستويات التي يستغرق توليدها وقتًا ملحوظًا. */
    val slow: List<Pair<Variant, Level>> = listOf( // القائمة
        Variant.CLASSIC to Level.EXPERT, Variant.CLASSIC to Level.MASTER, Variant.CLASSIC to Level.EXTREME, // الكلاسيكي الصعب جدًا
        Variant.DIAGONAL to Level.HARD, Variant.KILLER to Level.MEDIUM, Variant.KILLER to Level.HARD, // القطري وKiller
    )

    /** لغز لا نهائي جديد. */
    suspend fun endless(variant: Variant, level: Level): Puzzle = withContext(Dispatchers.Default) { // على خيط الحساب
        val fromPool = if ((variant to level) in slow) pool.take(variant, level) else null // من المخزون أولًا
        val seed = pool.nextSeed() // بذرة فريدة
        val p = fromPool ?: Generator.generate(variant, level, Random(seed * 7919 + System.nanoTime()), "endless-$seed") // أو توليد فوري
        refill() // إعادة الملء في الخلفية
        p.copy(id = "endless-$seed", source = Source.ENDLESS) // معرّف فريد
    }

    /** لغز يوم محدد (محسوب مرة واحدة لكل يوم). */
    suspend fun daily(date: LocalDate): Puzzle = dailyCache[date] ?: withContext(Dispatchers.Default) { Daily.puzzle(date) }.also { dailyCache[date] = it } // الحساب

    /** يبدأ تجهيز لغز اليوم مسبقًا عند فتح التطبيق. */
    fun prefetchToday() { scope.launch { daily(LocalDate.now()) } } // التجهيز المسبق

    /** يملأ المخزون في الخلفية بأولوية منخفضة. */
    fun refill() { // التعبئة
        if (refillJob?.isActive == true) return // تعمل بالفعل
        refillJob = scope.launch(Dispatchers.Default) { // في الخلفية
            refillLock.withLock { // واحدة فقط
                pool.seedIfNeeded() // زرع المخزون المضمّن عند أول تشغيل
                for ((v, l) in slow) while (pool.count(v, l) < target) { val seed = pool.nextSeed(); pool.add(Generator.generate(v, l, Random(seed * 104729 + System.nanoTime()), "pool-$seed")) } // حتى الحد
            }
        }
    }
}
