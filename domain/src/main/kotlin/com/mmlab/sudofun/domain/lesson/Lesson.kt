package com.mmlab.sudofun.domain.lesson // حزمة الدروس

import com.mmlab.sudofun.domain.gen.Generator // المولّد
import com.mmlab.sudofun.domain.logic.CellDigit // خلية ورقم
import com.mmlab.sudofun.domain.logic.LogicSolver // المحلّل
import com.mmlab.sudofun.domain.logic.Step // خطوة
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Cage // القفص
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import kotlinx.serialization.Serializable // JSON
import kotlin.random.Random // العشوائية

/**
 * درس تفاعلي: وضعية حقيقية من لغز، تُعرض فيها التقنية مظلّلة، ثم يضع اللاعب الرقم الذي تكشفه.
 * @param values القيم وقت الدرس. @param removed مرشحون محذوفون قبل الدرس. @param step خطوة التقنية.
 * @param target الرقم الذي يجب على اللاعب وضعه لإنهاء الدرس.
 */
@Serializable
data class Lesson(
    val technique: Technique, // التقنية
    val variant: Variant, // النمط (كلاسيكي أو Killer)
    val values: List<Int>, // القيم
    val removed: List<CellDigit>, // المحذوف سابقًا
    val cages: List<Cage>, // الأقفاص
    val step: Step, // الخطوة
    val target: CellDigit, // الهدف
)

/** يبحث عن وضعية تعليمية لكل تقنية في ألغاز مولّدة (وقت التطوير فقط). */
object LessonFinder {
    /** التقنيات التي تحتاج Killer. */
    private val killerOnly = setOf(Technique.CAGE_COMBINATION, Technique.INNIES_OUTIES) // تقنيات الأقفاص

    /** يبحث عن درس للتقنية خلال عدد محاولات. */
    fun find(t: Technique, random: Random, attempts: Int = 400): Lesson? { // البحث
        var fallback: Lesson? = null // درس احتياطي
        repeat(attempts) { // المحاولات
            val variant = if (t in killerOnly) Variant.KILLER else Variant.CLASSIC // النمط
            val level = when { variant == Variant.KILLER -> if (t == Technique.INNIES_OUTIES) Level.HARD else Level.EASY; else -> Level.entries.first { it.tier >= t.tier } } // المستوى
            val p = Generator.generate(variant, level, random, "lesson") // لغز
            val s = LogicSolver(p.grid, p.cages, p.givens) // المحلّل
            val removed = mutableListOf<CellDigit>() // المحذوف حتى الآن
            while (true) { // خطوة خطوة
                val step = s.nextStep() ?: break // الخطوة
                if (step.technique == t) { // وجدنا التقنية
                    val values = s.values.toList() // لقطة القيم
                    val target = if (step.placements.isNotEmpty()) step.placements[0] else { // الهدف
                        s.apply(step) // نطبق الحذف
                        val follow = s.nextStep(2)?.takeIf { it.placements.isNotEmpty() } ?: break // مفرد صار ممكنًا
                        follow.placements[0] // الهدف
                    }
                    val lesson = Lesson(t, variant, values, removed.toList(), p.cages, step, target) // الدرس
                    val related = step.placements.isNotEmpty() || step.eliminations.any { it.cell == target.cell } // الهدف مرتبط مباشرة بالحذف
                    val emptyCount = values.count { it == 0 } // عدد الفراغات
                    if (related && emptyCount in 20..55) return lesson // درس مثالي
                    if (fallback == null) fallback = lesson // احتياطي
                    break // لغز آخر
                }
                removed += step.eliminations // نسجل المحذوف
                s.apply(step) // نكمل
            }
            if (fallback != null && it > attempts / 2) return fallback // نكتفي بالاحتياطي بعد نصف المحاولات
        }
        return fallback // النتيجة
    }
}
