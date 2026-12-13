package com.mmlab.sudofun.domain.gen // حزمة التوليد

import com.mmlab.sudofun.domain.logic.LogicSolver // المحلّل المنطقي
import com.mmlab.sudofun.domain.logic.Rater // المقيّم
import com.mmlab.sudofun.domain.model.Cage // القفص
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.solver.BacktrackSolver // محلّل التراجع
import com.mmlab.sudofun.domain.solver.Bits // البتات
import kotlin.random.Random // العشوائية

/**
 * مولّد ألغاز بالبذرة: نفس البذرة ⇒ نفس اللغز على كل جهاز (أساس التحدي اليومي).
 * كل لغز ناتج له حل وحيد، ويُقيَّم بالتقنيات اللازمة لحله لا بعدد الخلايا الفارغة.
 */
object Generator {

    /** مدى الدرجات المقبول لكل نمط ومستوى. */
    fun tierRange(variant: Variant, level: Level): IntRange = when (variant) { // حسب النمط
        Variant.CLASSIC -> level.tier..level.tier // درجة واحدة بالضبط
        Variant.KIDS4, Variant.KIDS6 -> 1..2 // المفردات فقط
        Variant.DIAGONAL -> when (level) { Level.EASY -> 1..2; Level.MEDIUM -> 3..3; else -> 4..5 } // سهل/متوسط/صعب
        Variant.KILLER -> if (level == Level.EASY) 1..2 else 3..5 // يُحسم المتوسط والصعب في killerLevel
    }

    /** يولّد لغزًا للنمط والمستوى. يحاول حتى ينجح (كل محاولة مستقلة وحتمية حسب البذرة). */
    fun generate(variant: Variant, level: Level, random: Random, id: String, source: Source = Source.ENDLESS): Puzzle { // التوليد
        while (true) { // حتى النجاح
            val p = when (variant) { // حسب النمط
                Variant.KILLER -> killerAttempt(level, random) // Killer
                Variant.KIDS4, Variant.KIDS6 -> kidsAttempt(variant, random) // الأطفال
                else -> classicAttempt(variant, level, random) // الكلاسيكي والقطري
            }
            if (p != null) return p.copy(id = id, source = source) // نجح
        }
    }

    /** محاولة واحدة للكلاسيكي/القطري. */
    fun classicAttempt(variant: Variant, level: Level, random: Random): Puzzle? { // المحاولة
        val grid = variant.grid // الشبكة
        val range = tierRange(variant, level) // المدى المطلوب
        val sol = BacktrackSolver(grid).randomFill(random) ?: return null // شبكة كاملة عشوائية
        val givens = sol.toMutableList() // نبدأ بكل الأرقام
        val order = (0 until grid.cellCount).shuffled(random) // ترتيب الحفر
        if (range.last <= 3) { // المستويات السهلة: نحفر ما دام الحل ممكنًا بتقنيات لا تتجاوز السقف
            for (c in order) { // كل خلية
                val keep = givens[c]; givens[c] = 0 // نجرب الإزالة
                if (!Rater.rate(grid, emptyList(), givens, range.last).solved) givens[c] = keep // نعيدها إن صار أصعب
            }
        } else { // المستويات الصعبة: نحفر حتى الحد الأدنى مع تفرّد الحل، ثم نقيّم
            val bt = BacktrackSolver(grid) // المحلّل
            for (c in order) { // كل خلية
                val keep = givens[c]; givens[c] = 0 // نجرب الإزالة
                if (bt.countSolutions(givens, 2) != 1) givens[c] = keep // نعيدها إن فقدنا التفرّد
            }
        }
        val r = Rater.rate(grid, emptyList(), givens) // التقييم الكامل
        if (!r.solved || r.maxTier !in range) return null // لا يطابق المستوى
        return Puzzle("", variant, level, givens.toList(), sol) // اللغز
    }

    /** محاولة للأطفال: مفردات فقط، مع عدد فراغات مناسب للصغار. */
    fun kidsAttempt(variant: Variant, random: Random): Puzzle? { // المحاولة
        val grid = variant.grid // الشبكة
        val sol = BacktrackSolver(grid).randomFill(random) ?: return null // الحل
        val targetEmpty = if (variant == Variant.KIDS4) random.nextInt(7, 10) else random.nextInt(16, 21) // عدد الفراغات
        val givens = sol.toMutableList() // المعطى
        var empty = 0 // الفراغات الحالية
        for (c in (0 until grid.cellCount).shuffled(random)) { // كل خلية
            if (empty >= targetEmpty) break // يكفي
            val keep = givens[c]; givens[c] = 0 // الإزالة
            if (Rater.rate(grid, emptyList(), givens, 2).solved) empty++ else givens[c] = keep // نقبل إن بقي سهلًا
        }
        return Puzzle("", variant, Level.EASY, givens.toList(), sol) // اللغز
    }

    /**
     * مستوى Killer حسب التقنيات: سهل = تركيبات الأقفاص والمفردات فقط؛ متوسط = يحتاج تقنيات الدرجة 3
     * دون قاعدة الـ45؛ صعب = يحتاج قاعدة الـ45 (الداخليات/الخارجيات) أو تقنيات الخبير فما فوق.
     */
    fun killerLevel(r: com.mmlab.sudofun.domain.logic.Rating): Level = when { // التصنيف
        r.maxTier <= 2 -> Level.EASY // سهل
        r.maxTier >= 4 || (r.counts[com.mmlab.sudofun.domain.logic.Technique.INNIES_OUTIES] ?: 0) > 0 -> Level.HARD // صعب
        else -> Level.MEDIUM // متوسط
    }

    /** محاولة Killer: أقفاص عشوائية، ثم أقل عدد ممكن من الأرقام المعطاة حتى يُحل منطقيًا بالمستوى المطلوب. */
    fun killerAttempt(level: Level, random: Random): Puzzle? { // المحاولة
        val grid = Variant.KILLER.grid // الشبكة
        val range = tierRange(Variant.KILLER, level) // المدى
        val sol = BacktrackSolver(grid).randomFill(random) ?: return null // الحل
        val maxSize = when (level) { Level.EASY -> 3; Level.MEDIUM -> 4; else -> 5 } // أكبر قفص
        val cages = CageMaker.make(grid, sol, maxSize, random) // الأقفاص
        val maxGivens = when (level) { Level.EASY -> 12; Level.MEDIUM -> 6; else -> 4 } // أقصى معطى
        val givens = MutableList(grid.cellCount) { 0 } // نبدأ بلا أرقام
        repeat(maxGivens + 1) { // نضيف أرقامًا عند التعثّر
            val s = LogicSolver(grid, cages, givens) // المحلّل
            while (true) { val st = s.nextStep(range.last) ?: break; s.apply(st) } // نحل قدر الإمكان
            if (s.solved && !s.broken) { // حُل
                for (c in givens.indices.filter { givens[it] != 0 }.shuffled(random)) { // نحاول تقليل المعطى
                    val keep = givens[c]; givens[c] = 0 // الإزالة
                    if (!Rater.rate(grid, cages, givens, range.last).solved) givens[c] = keep // نعيده إن لزم
                }
                val r = Rater.rate(grid, cages, givens) // التقييم النهائي
                return if (r.solved && killerLevel(r) == level) Puzzle("", Variant.KILLER, level, givens.toList(), sol, cages) else null // النتيجة
            }
            val stuck = (0 until grid.cellCount).filter { s.values[it] == 0 }.maxByOrNull { Bits.count(s.cand[it]) * 100 + random.nextInt(100) } ?: return null // أكثر خلية غموضًا
            givens[stuck] = sol[stuck] // نكشفها
        }
        return null // فشلت المحاولة
    }
}

/** صانع الأقفاص: يقسم الشبكة إلى أقفاص متصلة لا يتكرر فيها رقم من الحل. */
object CageMaker {
    /** يقسم الشبكة إلى أقفاص بأحجام بين 2 و[maxSize] (والقليل بحجم 1 عند الضرورة). */
    fun make(grid: com.mmlab.sudofun.domain.model.Grid, sol: List<Int>, maxSize: Int, random: Random): List<Cage> { // التقسيم
        val owner = IntArray(grid.cellCount) { -1 } // قفص كل خلية
        val cages = mutableListOf<MutableList<Int>>() // الأقفاص
        fun neighbors(c: Int): List<Int> { // الجيران المتعامدون
            val r = grid.row(c); val col = grid.col(c); val out = ArrayList<Int>(4) // الإحداثيات
            if (r > 0) out += c - grid.size; if (r < grid.size - 1) out += c + grid.size // فوق وتحت
            if (col > 0) out += c - 1; if (col < grid.size - 1) out += c + 1 // يسار ويمين
            return out // النتيجة
        }
        for (start in (0 until grid.cellCount).shuffled(random)) { // بداية كل قفص
            if (owner[start] >= 0) continue // مأخوذة
            val target = random.nextInt(2, maxSize + 1) // الحجم المطلوب
            val cage = mutableListOf(start); owner[start] = cages.size // القفص الجديد
            while (cage.size < target) { // النمو
                val used = cage.map { sol[it] }.toSet() // الأرقام المستخدمة
                val options = cage.flatMap { neighbors(it) }.distinct().filter { owner[it] < 0 && sol[it] !in used } // المرشحون
                if (options.isEmpty()) break // لا نمو
                val next = options[random.nextInt(options.size)]; cage += next; owner[next] = cages.size // الإضافة
            }
            cages += cage // الحفظ
        }
        // دمج الأقفاص الأحادية مع جار ممكن (لتقليل الأقفاص ذات الخلية الواحدة)
        for (i in cages.indices) { // كل قفص
            if (cages[i].size != 1) continue // ليس أحاديًا
            val c = cages[i][0] // الخلية
            val target = neighbors(c).map { owner[it] }.distinct().firstOrNull { j -> j != i && cages[j].size in 1 until maxSize + 1 && cages[j].none { sol[it] == sol[c] } } ?: continue // قفص مجاور مناسب
            cages[target] += c; owner[c] = target; cages[i].clear() // الدمج
        }
        return cages.filter { it.isNotEmpty() }.map { cells -> Cage(cells.sorted(), cells.sumOf { sol[it] }) } // النتيجة
    }
}
