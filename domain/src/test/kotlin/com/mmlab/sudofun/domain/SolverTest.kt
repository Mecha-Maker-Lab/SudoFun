package com.mmlab.sudofun.domain // اختبارات المجال

import com.google.common.truth.Truth.assertThat // التأكيدات
import com.mmlab.sudofun.domain.gen.CageMaker // الأقفاص
import com.mmlab.sudofun.domain.gen.Generator // المولّد
import com.mmlab.sudofun.domain.logic.LogicSolver // المحلّل المنطقي
import com.mmlab.sudofun.domain.logic.Rater // المقيّم
import com.mmlab.sudofun.domain.logic.Technique // التقنيات
import com.mmlab.sudofun.domain.model.Grid // الشبكة
import com.mmlab.sudofun.domain.model.HouseKind // نوع البيت
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.model.parseDigits // التحويل
import com.mmlab.sudofun.domain.model.toDigitString // التحويل
import com.mmlab.sudofun.domain.solver.BacktrackSolver // محلّل التراجع
import com.mmlab.sudofun.domain.solver.Bits // البتات
import org.junit.Test // الاختبار
import kotlin.random.Random // العشوائية

/** اختبارات الشبكة والمحلّلين والمولّد. */
class SolverTest {
    /** لغز معروف بحل وحيد. */
    private val known = parseDigits("530070000600195000098000060800060003400803001700020006060000280000419005000080079") // اللغز
    private val knownSolution = "534678912672195348198342567859761423426853791713924856961537284287419635345286179" // الحل

    @Test fun gridGeometry() { // الهندسة
        val g = Grid.CLASSIC // الكلاسيكية
        assertThat(g.houses).hasSize(27) // 27 بيتًا
        assertThat(g.peers[0].size).isEqualTo(20) // 20 جارًا
        assertThat(Grid.DIAGONAL.houses).hasSize(29) // مع القطرين
        assertThat(Grid.DIAGONAL.peers[40].size).isEqualTo(20 + 12) // المركز على القطرين
        val k6 = Grid.KIDS6 // 6×6
        assertThat(k6.box(0)).isEqualTo(0); assertThat(k6.box(3)).isEqualTo(1); assertThat(k6.box(12)).isEqualTo(2) // المربعات 2×3
        assertThat(k6.houses[12]).isEqualTo(intArrayOf(0, 1, 2, 6, 7, 8)) // أول مربع
        assertThat(Grid.KIDS4.allMask).isEqualTo(0b1111) // القناع
        assertThat(g.lineHouses(HouseKind.ROW)).hasSize(9) // الصفوف
        assertThat(g.arePeers(0, 80)).isFalse(); assertThat(g.arePeers(0, 8)).isTrue() // الجيرة
    }

    @Test fun bits() { // البتات
        assertThat(Bits.digits(Bits.of(listOf(1, 5, 9)))).containsExactly(1, 5, 9).inOrder() // التحويل
        assertThat(Bits.single(Bits.bit(7))).isEqualTo(7) // الرقم الوحيد
        assertThat(Bits.count(0b1011)).isEqualTo(3); assertThat(Bits.has(0b10, 2)).isTrue() // العد والفحص
    }

    @Test fun backtrackSolvesKnown() { // الحل
        val bt = BacktrackSolver(Grid.CLASSIC) // المحلّل
        assertThat(bt.solve(known)!!.toDigitString()).isEqualTo(knownSolution) // الحل الصحيح
        assertThat(bt.isUnique(known)).isTrue() // وحيد
        assertThat(bt.countSolutions(List(81) { 0 }, 2)).isEqualTo(2) // الفارغة لها حلول كثيرة
        val bad = known.toMutableList().apply { this[2] = 5 } // تكرار في الصف
        assertThat(bt.countSolutions(bad)).isEqualTo(0); assertThat(bt.solve(bad)).isNull() // متناقض
        assertThat(bt.countSolutions(List(81) { 0 }, 50, maxNodes = 10)).isEqualTo(-1) // حد العقد
    }

    @Test fun logicRatesKnownAsEasy() { // التقييم
        val r = Rater.rate(Grid.CLASSIC, emptyList(), known) // التقييم
        assertThat(r.solved).isTrue(); assertThat(r.maxTier).isAtMost(2) // سهل
    }

    @Test fun generatedPuzzlesMatchLevelAndAreUnique() { // التوليد
        val rnd = Random(42) // البذرة
        for (level in Level.entries) { // كل مستوى
            val p = Generator.generate(Variant.CLASSIC, level, rnd, "t") // اللغز
            assertThat(BacktrackSolver(p.grid).countSolutions(p.givens)).isEqualTo(1) // وحيد
            val r = Rater.rate(p.grid, emptyList(), p.givens) // التقييم
            assertThat(r.solved).isTrue(); assertThat(r.maxTier).isEqualTo(level.tier) // المستوى بالتقنيات
            assertThat(BacktrackSolver(p.grid).solve(p.givens)).isEqualTo(p.solution) // الحل المخزن صحيح
        }
    }

    @Test fun generatorIsDeterministic() { // الحتمية
        val a = Generator.generate(Variant.CLASSIC, Level.HARD, Random(7), "a") // الأول
        val b = Generator.generate(Variant.CLASSIC, Level.HARD, Random(7), "b") // الثاني
        assertThat(a.givens).isEqualTo(b.givens) // متطابقان
    }

    @Test fun otherVariantsGenerate() { // الأنماط الأخرى
        val rnd = Random(3) // البذرة
        for (v in listOf(Variant.DIAGONAL, Variant.KIDS4, Variant.KIDS6)) for (l in v.levels) { // كل نمط
            val p = Generator.generate(v, l, rnd, "t") // اللغز
            assertThat(BacktrackSolver(p.grid).countSolutions(p.givens)).isEqualTo(1) // وحيد
            assertThat(Rater.rate(p.grid, emptyList(), p.givens).maxTier).isIn(Generator.tierRange(v, l)) // المستوى
        }
        val diag = Generator.generate(Variant.DIAGONAL, Level.EASY, rnd, "d") // قطري
        assertThat((0 until 9).map { diag.solution[it * 10] }.toSet()).hasSize(9) // القطر الرئيسي كامل
    }

    @Test fun killerGeneratesWithValidCages() { // Killer
        val rnd = Random(11) // البذرة
        for (l in Variant.KILLER.levels) { // كل مستوى
            val p = Generator.generate(Variant.KILLER, l, rnd, "k") // اللغز
            assertThat(p.cages.flatMap { it.cells }.sorted()).isEqualTo((0 until 81).toList()) // الأقفاص تغطي الشبكة مرة واحدة
            p.cages.forEach { c -> assertThat(c.cells.map { p.solution[it] }.toSet()).hasSize(c.cells.size); assertThat(c.cells.sumOf { p.solution[it] }).isEqualTo(c.sum) } // لا تكرار والمجموع صحيح
            assertThat(BacktrackSolver(p.grid, p.cages).countSolutions(p.givens)).isEqualTo(1) // وحيد
            assertThat(Generator.killerLevel(Rater.rate(p.grid, p.cages, p.givens))).isEqualTo(l) // المستوى
        }
    }

    @Test fun cageMakerPartitions() { // صانع الأقفاص
        val sol = BacktrackSolver(Grid.CLASSIC).randomFill(Random(5))!! // حل
        val cages = CageMaker.make(Grid.CLASSIC, sol, 4, Random(5)) // الأقفاص
        assertThat(cages.sumOf { it.cells.size }).isEqualTo(81) // التغطية
        assertThat(cages.all { it.cells.size <= 5 }).isTrue() // الحجم (مع الدمج)
    }

    /**
     * اختبار السلامة: في ألغاز من كل المستويات، كل خطوة منطقية تضع الرقم الصحيح فقط
     * ولا تحذف أبدًا رقم الحل. هذا يضمن صحة التلميحات وكل التقنيات.
     */
    @Test fun everyStepIsSound() { // السلامة
        val rnd = Random(2026) // البذرة
        val seen = HashSet<Technique>() // التقنيات التي ظهرت
        val puzzles = Level.entries.flatMap { l -> List(if (l.tier >= 5) 6 else 3) { Generator.generate(Variant.CLASSIC, l, rnd, "s") } } + // كلاسيكي
            Variant.KILLER.levels.flatMap { l -> List(3) { Generator.generate(Variant.KILLER, l, rnd, "k") } } + // Killer
            Variant.DIAGONAL.levels.map { Generator.generate(Variant.DIAGONAL, it, rnd, "d") } // قطري
        for (p in puzzles) { // كل لغز
            val s = LogicSolver(p.grid, p.cages, p.givens) // المحلّل
            while (true) { // خطوة خطوة
                val step = s.nextStep() ?: break // الخطوة
                seen += step.technique // التسجيل
                step.placements.forEach { assertThat(it.digit).isEqualTo(p.solution[it.cell]) } // الوضع صحيح
                step.eliminations.forEach { assertThat(it.digit).isNotEqualTo(p.solution[it.cell]) } // الحذف لا يمس الحل
                assertThat(step.placements.size + step.eliminations.size).isGreaterThan(0) // خطوة مفيدة
                s.apply(step) // التطبيق
            }
            assertThat(s.solved).isTrue() // اكتمل
        }
        assertThat(seen).containsAtLeast(Technique.HIDDEN_SINGLE, Technique.NAKED_SINGLE, Technique.CAGE_COMBINATION, Technique.INNIES_OUTIES, Technique.POINTING, Technique.NAKED_PAIR) // تنوع
        assertThat(seen.count { it.tier >= 5 }).isAtLeast(2) // تقنيات متقدمة
    }

    @Test fun brokenStateDetected() { // التناقض
        val g = Grid.KIDS4 // 4×4
        val vals = listOf(1, 2, 0, 0, 3, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0) // قيم
        val s = LogicSolver(g, emptyList(), vals) // المحلّل
        assertThat(s.broken).isFalse(); assertThat(s.solved).isFalse() // سليم
        val bad = LogicSolver(g, emptyList(), listOf(1, 2, 0, 3, 0, 0, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0)) // الخلية 2 بلا مرشحين
        assertThat(bad.broken).isTrue(); assertThat(bad.nextStep()).isNull() // متناقض
    }
}
