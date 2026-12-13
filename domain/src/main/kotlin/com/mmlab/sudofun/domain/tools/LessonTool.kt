package com.mmlab.sudofun.domain.tools // أدوات وقت التطوير

import com.mmlab.sudofun.domain.lesson.Lesson // الدرس
import com.mmlab.sudofun.domain.lesson.LessonFinder // الباحث
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.model.parseDigits // التحويل
import kotlinx.serialization.json.Json // JSON
import java.io.File // الملفات

/**
 * يكمل الدروس الناقصة (التقنيات النادرة مثل Swordfish وJellyfish) بالبحث في ألغاز الأرشيف المضمّنة،
 * لأن هذه التقنيات نادرة الظهور في الألغاز المولّدة عشوائيًا. وقت التطوير فقط.
 */
fun main(args: Array<String>) { // البدء
    val dir = File(args.firstOrNull() ?: "assets") // مجلد الأصول
    val json = Json { encodeDefaults = false } // JSON مضغوط
    val file = File(dir, "lessons.json") // ملف الدروس
    val lessons = json.decodeFromString<List<Lesson>>(file.readText()).toMutableList() // الموجود
    val puzzles = File(dir, "archive.txt").readLines().filter { it.isNotBlank() }.mapIndexed { i, line -> // ألغاز الأرشيف
        val (l, g, s) = line.split(";") // الأجزاء
        Puzzle("archive-$i", Variant.CLASSIC, Level.valueOf(l), parseDigits(g), parseDigits(s), source = Source.ARCHIVE) // اللغز
    }.sortedByDescending { it.level.ordinal } // الأصعب أولًا
    val missing = Technique.entries.filter { t -> t.lesson != null && lessons.none { it.technique == t } } // الناقص
    for (t in missing) { // كل تقنية ناقصة
        val found = LessonFinder.search(t, puzzles.asSequence()) // البحث
        println("lesson $t -> ${found != null}") // التقدم
        if (found != null) lessons += found // الإضافة
    }
    // ما بقي ناقصًا: نولّد ألغاز Master وExtreme بالتوازي ضمن مهلة زمنية حتى تظهر التقنية
    val left = java.util.concurrent.ConcurrentHashMap<Technique, Lesson>() // ما وُجد
    val backup = java.util.concurrent.ConcurrentHashMap<Technique, Lesson>() // وضعيات غير مثالية احتياطًا
    val still = missing.filter { t -> lessons.none { it.technique == t } } // الباقي
    val deadline = System.currentTimeMillis() + (args.getOrNull(1)?.toLong() ?: 20L) * 60_000 // المهلة بالدقائق
    val threads = (1..Runtime.getRuntime().availableProcessors()).map { w -> // العمّال
        Thread { // خيط
            var i = 0L // العدّاد
            while (System.currentTimeMillis() < deadline && still.any { !left.containsKey(it) }) { // حتى المهلة أو الاكتمال
                val level = if (i % 2 == 0L) Level.EXTREME else Level.MASTER // المستوى
                val p = com.mmlab.sudofun.domain.gen.Generator.generate(Variant.CLASSIC, level, kotlin.random.Random(5_000_000L * w + i++), "lesson") // لغز
                for (t in still) if (!left.containsKey(t)) LessonFinder.fromPuzzle(t, p)?.let { (lesson, ideal) -> if (ideal) left.putIfAbsent(t, lesson)?.let { } ?: println("lesson $t -> true (generated)") else backup.putIfAbsent(t, lesson) } // التقنية
            }
        }.apply { start() } // التشغيل
    }
    threads.forEach { it.join() } // الانتظار
    still.filter { !left.containsKey(it) }.forEach { t -> backup[t]?.let { left[t] = it; println("lesson $t -> true (fallback)") } } // الاحتياطي إن لم نجد مثاليًا
    lessons += left.values // الإضافة
    still.filter { !left.containsKey(it) }.forEach { println("lesson $it -> false") } // ما لم يوجد
    file.writeText(json.encodeToString(lessons.sortedBy { it.technique.ordinal })) // الكتابة بترتيب التقنيات
}
