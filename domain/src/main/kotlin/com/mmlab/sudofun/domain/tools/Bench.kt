package com.mmlab.sudofun.domain.tools // أدوات وقت التطوير

import com.mmlab.sudofun.domain.gen.Generator // المولّد
import com.mmlab.sudofun.domain.logic.Rater // المقيّم
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.solver.BacktrackSolver // المحلّل
import kotlin.random.Random // العشوائية

/** قياس سرعة التوليد وتوزيع الصعوبة (وقت التطوير فقط). */
fun main() { // البدء
    val r = Random(1) // البذرة
    val hist = IntArray(8) // التوزيع
    val t0 = System.currentTimeMillis() // الوقت
    repeat(1) { // 300 لغز أدنى
        val sol = BacktrackSolver(Variant.CLASSIC.grid).randomFill(r)!! // الحل
        val g = sol.toMutableList(); val bt = BacktrackSolver(Variant.CLASSIC.grid) // المعطى
        for (c in (0 until 81).shuffled(r)) { val k = g[c]; g[c] = 0; if (bt.countSolutions(g, 2) != 1) g[c] = k } // الحفر
        val rt = Rater.rate(Variant.CLASSIC.grid, emptyList(), g) // التقييم
        hist[if (rt.solved) rt.maxTier else 7]++ // التسجيل
    }
    println("minimal dist ${hist.toList()} in ${System.currentTimeMillis() - t0}ms") // الطباعة
    for (v in listOf(Variant.KILLER)) for (l in v.levels) { // كل نمط ومستوى
        val t = System.currentTimeMillis() // الوقت
        repeat(6) { Generator.generate(v, l, r, "x") } // ثلاثة ألغاز
        println("$v $l avg ${(System.currentTimeMillis() - t) / 6}ms") // المتوسط
    }
}
