package com.mmlab.sudofun.domain.tools // أدوات وقت التطوير

import com.mmlab.sudofun.domain.gen.Generator // المولّد
import com.mmlab.sudofun.domain.lesson.LessonFinder // الدروس
import com.mmlab.sudofun.domain.logic.Technique // التقنيات
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.model.toDigitString // التحويل لنص
import kotlinx.serialization.json.Json // JSON
import java.io.File // الملفات
import kotlin.random.Random // العشوائية

/**
 * يولّد الملفات المضمّنة في التطبيق (يُشغَّل يدويًا: ./gradlew :domain:generateAssets):
 * - archive.txt: 100 لغز موثّق لكل مستوى كلاسيكي (600)، بصيغة "المستوى;المعطى;الحل".
 * - pool.json: مخزون ابتدائي من الألغاز البطيئة التوليد كي لا ينتظر اللاعب أبدًا عند أول تشغيل.
 * - lessons.json: وضعيات الدروس التفاعلية.
 */
fun main(args: Array<String>) { // البدء
    val out = File(args.firstOrNull() ?: "assets").apply { mkdirs() } // مجلد الإخراج
    val json = Json { encodeDefaults = false } // JSON مضغوط
    // الأرشيف: بذرة ثابتة لكل لغز ليكون قابلًا لإعادة الإنتاج
    val lines = Level.entries.flatMap { level -> // كل مستوى
        (1..100).map { i -> // كل لغز
            val p = Generator.generate(Variant.CLASSIC, level, Random(level.ordinal * 100_000L + i), "archive-${level.name}-$i", Source.ARCHIVE) // التوليد
            "${level.name};${p.givens.toDigitString()};${p.solution.toDigitString()}" // السطر
        }.also { println("archive ${level.name} done") } // التقدم
    }
    File(out, "archive.txt").writeText(lines.joinToString("\n") + "\n") // الكتابة
    // المخزون الابتدائي
    val slow = listOf(Variant.CLASSIC to Level.MASTER, Variant.CLASSIC to Level.EXTREME, Variant.CLASSIC to Level.EXPERT, Variant.DIAGONAL to Level.HARD, Variant.KILLER to Level.MEDIUM, Variant.KILLER to Level.HARD) // الأبطأ توليدًا
    val pool = slow.flatMap { (v, l) -> (1..4).map { i -> Generator.generate(v, l, Random(9_000_000L + v.ordinal * 1000L + l.ordinal * 10L + i), "pool-${v.name}-${l.name}-$i") } } // التوليد
    File(out, "pool.json").writeText(json.encodeToString(pool)) // الكتابة
    println("pool done") // التقدم
    // الدروس
    val lessons = Technique.entries.mapNotNull { t -> LessonFinder.find(t, Random(77_000L + t.ordinal)).also { println("lesson $t -> ${it != null}") } } // البحث
    File(out, "lessons.json").writeText(json.encodeToString(lessons)) // الكتابة
}
