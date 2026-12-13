package com.mmlab.sudofun.domain.logic // حزمة الحل المنطقي

import com.mmlab.sudofun.domain.model.Cage // القفص
import com.mmlab.sudofun.domain.model.Grid // الشبكة
import com.mmlab.sudofun.domain.model.HouseKind // نوع البيت
import com.mmlab.sudofun.domain.solver.Bits // أقنعة البتات

/**
 * محلّل منطقي يحل كما يحل الإنسان: يبحث في كل مرة عن أسهل تقنية تتقدّم بالحل.
 * يُستخدم لتقييم الصعوبة (أصعب تقنية لزمت) وللتلميحات التعليمية (الخطوة التالية مع شرحها).
 * كل الاستنتاجات سليمة منطقيًا، لذا إن حلّ اللغز كاملًا فحلّه وحيد حتمًا.
 *
 * @param values القيم الحالية (0 = فارغة). @param removed مرشحون حُذفوا سابقًا (من تلميحات مكشوفة).
 */
class LogicSolver(private val grid: Grid, private val cages: List<Cage>, values: List<Int>, removed: Collection<CellDigit> = emptyList()) {
    private val n = grid.cellCount // عدد الخلايا
    private val size = grid.size // أكبر رقم
    /** القيم الحالية. */
    val values = values.toIntArray() // نسخة قابلة للتعديل
    /** المرشحون لكل خلية فارغة (0 للممتلئة). */
    val cand = IntArray(n) // الأقنعة
    private val cellCage = IntArray(n) { -1 }.also { arr -> cages.forEachIndexed { i, c -> c.cells.forEach { arr[it] = i } } } // قفص كل خلية

    init {
        for (c in 0 until n) if (this.values[c] == 0) { // الفارغة
            var m = grid.allMask // كل الأرقام
            for (p in grid.peers[c]) if (this.values[p] != 0) m = m and Bits.bit(this.values[p]).inv() // حذف أرقام الجيران
            val k = cellCage[c]; if (k >= 0) for (p in cages[k].cells) if (p != c && this.values[p] != 0) m = m and Bits.bit(this.values[p]).inv() // ولا تكرار في القفص
            cand[c] = m // الحفظ
        }
        for (r in removed) if (this.values[r.cell] == 0) cand[r.cell] = cand[r.cell] and Bits.bit(r.digit).inv() // الحذف السابق
    }

    /** هل اكتمل الحل؟ */
    val solved: Boolean get() = values.none { it == 0 } // لا فراغ
    /** هل وصل الحل إلى تناقض (خلية بلا مرشحين)؟ */
    val broken: Boolean get() = (0 until n).any { values[it] == 0 && cand[it] == 0 } // الفحص

    /** يطبّق خطوة على الحالة. */
    fun apply(step: Step) { // التطبيق
        for (p in step.placements) place(p.cell, p.digit) // الوضع
        for (e in step.eliminations) if (values[e.cell] == 0) cand[e.cell] = cand[e.cell] and Bits.bit(e.digit).inv() // الحذف
    }

    /** يضع رقمًا ويحذفه من مرشحي الجيران والقفص. */
    private fun place(c: Int, d: Int) { // الوضع
        values[c] = d; cand[c] = 0; val nb = Bits.bit(d).inv() // القيمة
        for (p in grid.peers[c]) cand[p] = cand[p] and nb // الجيران
        val k = cellCage[c]; if (k >= 0) for (p in cages[k].cells) cand[p] = cand[p] and nb // القفص
    }

    /** الخطوة التالية بأسهل تقنية ممكنة لا تتجاوز [maxTier]، أو null إن تعذّر التقدم. */
    fun nextStep(maxTier: Int = 6): Step? { // البحث
        if (solved || broken) return null // لا شيء
        val finders: List<Pair<Int, () -> Step?>> = listOf( // الباحثون بالترتيب
            1 to ::fullHouse, 1 to ::hiddenSingle, 1 to ::cageCombination, 2 to ::nakedSingle, // السهلة
            3 to ::locked, 3 to { nakedSubset(2) }, 3 to { hiddenSubset(2) }, 3 to ::innies, // الصعبة
            4 to { nakedSubset(3) }, 4 to { hiddenSubset(3) }, 4 to { fish(2) }, 4 to ::turbot, // الخبير
            5 to { fish(3) }, 5 to ::xyWing, 5 to ::xyzWing, 5 to { nakedSubset(4) }, 5 to { hiddenSubset(4) }, // المحترف
            6 to { fish(4) }, 6 to ::coloring, 6 to ::xyChain, // الأقصى
        )
        for ((tier, f) in finders) { if (tier > maxTier) break; f()?.let { return it } } // أول خطوة ممكنة
        return null // لا تقدم
    }

    // ===== أدوات مساعدة =====

    /** الخلايا الفارغة في البيت التي تحمل الرقم. */
    private fun positions(h: Int, d: Int): List<Int> = grid.houses[h].filter { values[it] == 0 && Bits.has(cand[it], d) } // البحث
    /** هل الرقم موضوع في البيت؟ */
    private fun placedIn(h: Int, d: Int): Boolean = grid.houses[h].any { values[it] == d } // الفحص
    /** ترتيب البيوت للعرض: المربعات أولًا ثم الصفوف ثم الأعمدة ثم الأقطار (أسهل شرحًا). */
    private val houseOrder: List<Int> = grid.houses.indices.sortedBy { listOf(HouseKind.BOX, HouseKind.ROW, HouseKind.COL, HouseKind.DIAG).indexOf(grid.houseKinds[it]) } // الترتيب
    /** هل الخلية ترى كل الخلايا المعطاة؟ */
    private fun seesAll(c: Int, others: Collection<Int>): Boolean = others.all { grid.arePeers(c, it) } // الفحص
    /** كل التوافيق بحجم k. */
    private fun <T> combos(items: List<T>, k: Int): Sequence<List<T>> = sequence { // التوليد
        if (k == 0) { yield(emptyList()); return@sequence } // الحالة الأساسية
        for (i in 0..items.size - k) for (rest in combos(items.subList(i + 1, items.size), k - 1)) yield(listOf(items[i]) + rest) // العودية
    }

    // ===== الدرجة 1 =====

    /** الخانة الأخيرة: بيت بقيت فيه خلية فارغة واحدة. */
    private fun fullHouse(): Step? { // البحث
        for (h in houseOrder) { // كل بيت
            val empty = grid.houses[h].filter { values[it] == 0 } // الفارغة
            if (empty.size != 1) continue // ليست الأخيرة
            val c = empty[0]; if (Bits.count(cand[c]) != 1) continue // يجب أن يكون الرقم واضحًا
            return Step(Technique.FULL_HOUSE, placements = listOf(CellDigit(c, Bits.single(cand[c]))), pattern = listOf(c), houses = listOf(h), digits = listOf(Bits.single(cand[c]))) // الخطوة
        }
        return null // لا شيء
    }

    /** المفرد المخفي: رقم له مكان واحد فقط في بيت. */
    private fun hiddenSingle(): Step? { // البحث
        for (h in houseOrder) for (d in 1..size) { // كل بيت ورقم
            if (placedIn(h, d)) continue // موضوع مسبقًا
            val pos = positions(h, d); if (pos.size != 1) continue // ليس وحيدًا
            return Step(Technique.HIDDEN_SINGLE, placements = listOf(CellDigit(pos[0], d)), pattern = listOf(pos[0]), houses = listOf(h), digits = listOf(d)) // الخطوة
        }
        return null // لا شيء
    }

    /** تركيبات القفص (Killer): نحذف كل مرشح لا يظهر في أي تعبئة ممكنة للقفص. */
    private fun cageCombination(): Step? { // البحث
        cages.forEachIndexed { i, cage -> // كل قفص
            val empty = cage.cells.filter { values[it] == 0 }; if (empty.isEmpty()) return@forEachIndexed // الممتلئ
            val placedSum = cage.cells.sumOf { values[it] } // مجموع الموضوع
            val used = Bits.of(cage.cells.map { values[it] }.filter { it != 0 }) // المستخدم
            val allowed = enumerate(empty, cage.sum - placedSum, used, true) ?: return@forEachIndexed // التعبئات الممكنة
            val elims = empty.flatMap { c -> Bits.digits(cand[c] and allowed[empty.indexOf(c)].inv()).map { CellDigit(c, it) } } // ما يُحذف
            if (elims.isNotEmpty()) return Step(Technique.CAGE_COMBINATION, eliminations = elims, pattern = cage.cells, houses = listOf(i), digits = listOf(cage.sum)) // الخطوة (houses هنا = رقم القفص)
        }
        return null // لا شيء
    }

    /**
     * يعدّد كل تعبئات الخلايا بمجموع محدد ويعيد قناع الأرقام الممكنة لكل خلية.
     * @param allDistinct كل الخلايا مختلفة (قفص أو بيت)؛ وإلا فالاختلاف فقط بين الجيران.
     * @param forbidden أرقام ممنوعة على كل الخلايا (المستخدمة في القفص).
     */
    private fun enumerate(cells: List<Int>, target: Int, forbidden: Int, allDistinct: Boolean): IntArray? { // التعداد
        val out = IntArray(cells.size) // النتيجة
        val cur = IntArray(cells.size) // التعبئة الحالية
        var any = false // وُجدت تعبئة؟
        fun rec(i: Int, sum: Int) { // العودية
            if (sum > target) return // تجاوز
            if (i == cells.size) { if (sum == target) { any = true; for (j in cells.indices) out[j] = out[j] or Bits.bit(cur[j]) }; return } // اكتملت
            for (d in Bits.digits(cand[cells[i]] and forbidden.inv())) { // كل مرشح
                var ok = true // صالح؟
                for (j in 0 until i) if (cur[j] == d && (allDistinct || grid.arePeers(cells[i], cells[j]))) { ok = false; break } // لا تكرار
                if (!ok) continue // تخطٍّ
                cur[i] = d; rec(i + 1, sum + d) // التعمق
            }
        }
        rec(0, 0) // البدء
        return if (any) out else null // النتيجة
    }

    // ===== الدرجة 2 =====

    /** المفرد المكشوف: خلية لها مرشح واحد. */
    private fun nakedSingle(): Step? { // البحث
        for (c in 0 until n) if (values[c] == 0 && Bits.count(cand[c]) == 1) { // خلية بمرشح واحد
            val d = Bits.single(cand[c]) // الرقم
            return Step(Technique.NAKED_SINGLE, placements = listOf(CellDigit(c, d)), pattern = listOf(c), digits = listOf(d)) // الخطوة
        }
        return null // لا شيء
    }

    // ===== الدرجة 3 =====

    /** المرشحون المحصورون: الإشارة (مربع ← خط) والادعاء (خط ← مربع)، ويشمل الأقطار. */
    private fun locked(): Step? { // البحث
        for (h1 in houseOrder) for (h2 in grid.houses.indices) { // كل زوج بيوت
            if (h1 == h2) continue // نفس البيت
            val inter = grid.houses[h1].filter { it in grid.houses[h2] }; if (inter.size < 2) continue // تقاطع صغير
            for (d in 1..size) { // كل رقم
                val pos = positions(h1, d); if (pos.size < 2 || !pos.all { it in inter }) continue // ليس محصورًا
                val elims = positions(h2, d).filter { it !in grid.houses[h1] }.map { CellDigit(it, d) } // الحذف من بقية الخط/المربع
                if (elims.isEmpty()) continue // لا فائدة
                val tech = if (grid.houseKinds[h1] == HouseKind.BOX) Technique.POINTING else Technique.CLAIMING // النوع
                return Step(tech, eliminations = elims, pattern = pos, houses = listOf(h1, h2), digits = listOf(d)) // الخطوة
            }
        }
        return null // لا شيء
    }

    /** المجموعة المكشوفة بحجم k: k خلايا في بيت مرشحوها معًا k أرقام فقط. */
    private fun nakedSubset(k: Int): Step? { // البحث
        val tech = when (k) { 2 -> Technique.NAKED_PAIR; 3 -> Technique.NAKED_TRIPLE; else -> Technique.NAKED_QUAD } // التقنية
        for (h in houseOrder) { // كل بيت
            val empties = grid.houses[h].filter { values[it] == 0 } // الفارغة
            if (empties.size <= k) continue // لا فائدة
            val pool = empties.filter { Bits.count(cand[it]) in 2..k } // المرشحة للمجموعة
            for (set in combos(pool, k)) { // كل توفيقة
                val union = set.fold(0) { m, c -> m or cand[c] }; if (Bits.count(union) != k) continue // ليست مجموعة
                val elims = empties.filter { it !in set }.flatMap { c -> Bits.digits(cand[c] and union).map { CellDigit(c, it) } } // الحذف
                if (elims.isNotEmpty()) return Step(tech, eliminations = elims, pattern = set, houses = listOf(h), digits = Bits.digits(union)) // الخطوة
            }
        }
        return null // لا شيء
    }

    /** المجموعة المخفية بحجم k: k أرقام في بيت لا تظهر إلا في k خلايا. */
    private fun hiddenSubset(k: Int): Step? { // البحث
        val tech = when (k) { 2 -> Technique.HIDDEN_PAIR; 3 -> Technique.HIDDEN_TRIPLE; else -> Technique.HIDDEN_QUAD } // التقنية
        for (h in houseOrder) { // كل بيت
            val ds = (1..size).filter { !placedIn(h, it) && positions(h, it).size in 2..k } // الأرقام المرشحة
            if (grid.houses[h].count { values[it] == 0 } <= k) continue // لا فائدة
            for (set in combos(ds, k)) { // كل توفيقة أرقام
                val cells = set.flatMap { positions(h, it) }.distinct(); if (cells.size != k) continue // ليست مخفية
                val mask = Bits.of(set) // قناع الأرقام
                val elims = cells.flatMap { c -> Bits.digits(cand[c] and mask.inv()).map { CellDigit(c, it) } } // حذف بقية المرشحين
                if (elims.isNotEmpty()) return Step(tech, eliminations = elims, pattern = cells, houses = listOf(h), digits = set) // الخطوة
            }
        }
        return null // لا شيء
    }

    /** قاعدة الـ45 (Killer): مجموع كل بيت 45، فالخلايا الخارجة عن الأقفاص الداخلية مجموعها معروف. */
    private fun innies(): Step? { // البحث
        if (cages.isEmpty()) return null // ليس Killer
        val total = (1..size).sum() // 45
        for (h in houseOrder) { // كل بيت
            if (grid.houseKinds[h] == HouseKind.DIAG) continue // الأقطار لا تُستخدم هنا
            val house = grid.houses[h].toSet() // خلايا البيت
            val touching = cages.indices.filter { i -> cages[i].cells.any { it in house } } // الأقفاص الملامسة
            val inside = touching.filter { i -> cages[i].cells.all { it in house } } // الداخلية تمامًا
            // الداخليات: خلايا البيت خارج الأقفاص الداخلية
            val innerCells = house.filter { c -> inside.none { c in cages[it].cells } } // البقية
            if (innerCells.isNotEmpty() && innerCells.size < house.size) { // مجموعة جزئية
                val target = total - inside.sumOf { cages[it].sum } // مجموعها
                tryVirtual(innerCells, target, true, h)?.let { return it } // التجربة
            }
            // الخارجيات: خلايا الأقفاص الملامسة الواقعة خارج البيت
            val outer = touching.flatMap { i -> cages[i].cells.filter { it !in house } } // الخارجة
            if (outer.isNotEmpty() && outer.size <= 4) { // مجموعة صغيرة
                val target = touching.sumOf { cages[it].sum } - total // مجموعها
                tryVirtual(outer, target, false, h)?.let { return it } // التجربة
            }
        }
        return null // لا شيء
    }

    /** يعامل مجموعة خلايا كقفص افتراضي بمجموع معروف ويحذف المستحيل. */
    private fun tryVirtual(cells: List<Int>, target: Int, distinct: Boolean, house: Int): Step? { // التجربة
        val empty = cells.filter { values[it] == 0 }; if (empty.isEmpty() || empty.size > 4) return null // الحجم
        val rest = target - cells.sumOf { values[it] } // المتبقي
        val allowed = enumerate(empty, rest, 0, distinct) ?: return null // التعبئات
        val elims = empty.flatMap { c -> Bits.digits(cand[c] and allowed[empty.indexOf(c)].inv()).map { CellDigit(c, it) } } // الحذف
        if (elims.isEmpty()) return null // لا فائدة
        if (empty.size == 1) return Step(Technique.INNIES_OUTIES, placements = listOf(CellDigit(empty[0], Bits.single(allowed[0]))), pattern = cells, houses = listOf(house), digits = listOf(target)) // وضع مباشر
        return Step(Technique.INNIES_OUTIES, eliminations = elims, pattern = cells, houses = listOf(house), digits = listOf(target)) // الخطوة
    }

    // ===== الأسماك (X-Wing / Swordfish / Jellyfish) =====

    /** سمكة بحجم k: الرقم في k صفوف محصور في k أعمدة (أو العكس) فيُحذف من بقية تلك الأعمدة. */
    private fun fish(k: Int): Step? { // البحث
        val tech = when (k) { 2 -> Technique.X_WING; 3 -> Technique.SWORDFISH; else -> Technique.JELLYFISH } // التقنية
        for ((baseKind, coverKind) in listOf(HouseKind.ROW to HouseKind.COL, HouseKind.COL to HouseKind.ROW)) { // الاتجاهان
            val bases = grid.lineHouses(baseKind); val covers = grid.lineHouses(coverKind) // الخطوط
            fun coverIndex(c: Int) = if (coverKind == HouseKind.COL) grid.col(c) else grid.row(c) // رقم خط التغطية
            for (d in 1..size) { // كل رقم
                val candBases = bases.filter { h -> val p = positions(h, d); p.size in 2..k } // خطوط الأساس الممكنة
                for (set in combos(candBases, k)) { // كل توفيقة
                    val cells = set.flatMap { positions(it, d) } // خلايا الرقم
                    val coverIdx = cells.map { coverIndex(it) }.distinct(); if (coverIdx.size != k) continue // ليست سمكة
                    val elims = coverIdx.flatMap { ci -> positions(covers[ci], d).filter { it !in cells } }.map { CellDigit(it, d) } // الحذف
                    if (elims.isNotEmpty()) return Step(tech, eliminations = elims, pattern = cells, houses = set + coverIdx.map { covers[it] }, digits = listOf(d)) // الخطوة
                }
            }
        }
        return null // لا شيء
    }

    // ===== الروابط القوية =====

    /** الروابط القوية للرقم: بيوت فيها مكانان فقط للرقم. */
    private fun strongLinks(d: Int): List<Pair<Int, Int>> = grid.houses.indices.mapNotNull { h -> positions(h, d).takeIf { it.size == 2 }?.let { it[0] to it[1] } }.distinct() // الأزواج

    /** رابطان قويان يتصلان برابط ضعيف (ناطحة السحاب، الطائرة الورقية، Turbot). */
    private fun turbot(): Step? { // البحث
        for (d in 1..size) { // كل رقم
            val links = strongLinks(d) // الروابط
            for (i in links.indices) for (j in links.indices) { // كل زوج روابط
                if (i == j) continue // نفس الرابط
                for ((x1, x2) in listOf(links[i], links[i].second to links[i].first)) for ((y1, y2) in listOf(links[j], links[j].second to links[j].first)) { // كل اتجاه
                    if (setOf(x1, x2, y1, y2).size != 4 || !grid.arePeers(x2, y1)) continue // يجب أن يرى x2 الخلية y1
                    val elims = (0 until n).filter { c -> values[c] == 0 && Bits.has(cand[c], d) && c !in setOf(x1, x2, y1, y2) && grid.arePeers(c, x1) && grid.arePeers(c, y2) }.map { CellDigit(it, d) } // ما يرى الطرفين
                    if (elims.isNotEmpty()) return Step(Technique.TURBOT_FISH, eliminations = elims, pattern = listOf(x1, x2, y1, y2), digits = listOf(d)) // الخطوة
                }
            }
        }
        return null // لا شيء
    }

    /** XY-Wing: محور {a,b} وجناحان {a,c} و{b,c} يريانه، فيُحذف c مما يرى الجناحين. */
    private fun xyWing(): Step? { // البحث
        val bi = (0 until n).filter { values[it] == 0 && Bits.count(cand[it]) == 2 } // الخلايا ثنائية المرشحين
        for (p in bi) { // كل محور
            val (a, b) = Bits.digits(cand[p]) // رقما المحور
            val wings = bi.filter { it != p && grid.arePeers(it, p) } // الأجنحة الممكنة
            for (w1 in wings) for (w2 in wings) { // كل جناحين
                if (w1 >= w2) continue // مرة واحدة لكل زوج
                val m1 = cand[w1]; val m2 = cand[w2] // مرشحوهما
                for ((x, y) in listOf(a to b, b to a)) { // الترتيبان
                    if (!Bits.has(m1, x) || !Bits.has(m2, y) || m1 == cand[p] || m2 == cand[p]) continue // لا يطابق
                    val c1 = m1 and Bits.bit(x).inv(); val c2 = m2 and Bits.bit(y).inv() // الرقم الثالث
                    if (c1 != c2 || Bits.has(cand[p], Bits.single(c1))) continue // يجب أن يكون نفسه وليس في المحور
                    val z = Bits.single(c1) // الرقم المحذوف
                    val elims = (0 until n).filter { c -> c != w1 && c != w2 && c != p && values[c] == 0 && Bits.has(cand[c], z) && grid.arePeers(c, w1) && grid.arePeers(c, w2) }.map { CellDigit(it, z) } // الحذف
                    if (elims.isNotEmpty()) return Step(Technique.XY_WING, eliminations = elims, pattern = listOf(p, w1, w2), digits = listOf(a, b, z)) // الخطوة
                }
            }
        }
        return null // لا شيء
    }

    /** XYZ-Wing: محور {a,b,c} وجناحان {a,c} و{b,c}، فيُحذف c مما يرى الثلاثة. */
    private fun xyzWing(): Step? { // البحث
        for (p in 0 until n) { // كل محور
            if (values[p] != 0 || Bits.count(cand[p]) != 3) continue // ثلاثي المرشحين فقط
            val wings = grid.peers[p].filter { values[it] == 0 && Bits.count(cand[it]) == 2 && cand[it] and cand[p].inv() == 0 } // أجنحة جزء من المحور
            for (w1 in wings) for (w2 in wings) { // كل جناحين
                if (w1 >= w2 || cand[w1] == cand[w2]) continue // مختلفان
                val common = cand[w1] and cand[w2]; if (Bits.count(common) != 1) continue // رقم مشترك واحد
                val z = Bits.single(common) // الرقم
                val elims = (0 until n).filter { c -> c != p && c != w1 && c != w2 && values[c] == 0 && Bits.has(cand[c], z) && seesAll(c, listOf(p, w1, w2)) }.map { CellDigit(it, z) } // الحذف
                if (elims.isNotEmpty()) return Step(Technique.XYZ_WING, eliminations = elims, pattern = listOf(p, w1, w2), digits = Bits.digits(cand[p])) // الخطوة
            }
        }
        return null // لا شيء
    }

    // ===== الدرجة 6 =====

    /** التلوين البسيط: نلوّن سلاسل الروابط القوية للرقم بلونين متناوبين. */
    private fun coloring(): Step? { // البحث
        for (d in 1..size) { // كل رقم
            val links = strongLinks(d) // الروابط
            val adj = HashMap<Int, MutableList<Int>>() // الجوار
            links.forEach { (a, b) -> adj.getOrPut(a) { mutableListOf() } += b; adj.getOrPut(b) { mutableListOf() } += a } // البناء
            val color = HashMap<Int, Int>() // لون كل خلية
            for (start in adj.keys) { // كل مكوّن
                if (start in color) continue // ملوّن
                val comp = mutableListOf(start); color[start] = 0 // البداية
                var i = 0 // مؤشر الطابور
                while (i < comp.size) { val c = comp[i++]; for (nb in adj[c].orEmpty()) if (nb !in color) { color[nb] = 1 - color.getValue(c); comp += nb } } // BFS
                if (comp.size < 4) continue // سلسلة قصيرة: تقنيات أبسط تكفي
                // قاعدة "الالتفاف": لونان متماثلان في بيت واحد ⇒ ذلك اللون خاطئ
                for (col in 0..1) { // كل لون
                    val same = comp.filter { color[it] == col } // خلايا اللون
                    val clash = same.any { a -> same.any { b -> a < b && grid.arePeers(a, b) } } // تعارض
                    if (clash) return Step(Technique.SIMPLE_COLORING, eliminations = same.map { CellDigit(it, d) }, pattern = comp, digits = listOf(d)) // حذف اللون كله
                }
                // قاعدة "الفخ": خلية خارج السلسلة ترى اللونين معًا
                val elims = (0 until n).filter { c -> values[c] == 0 && Bits.has(cand[c], d) && c !in color && comp.any { color[it] == 0 && grid.arePeers(c, it) } && comp.any { color[it] == 1 && grid.arePeers(c, it) } }.map { CellDigit(it, d) } // الحذف
                if (elims.isNotEmpty()) return Step(Technique.SIMPLE_COLORING, eliminations = elims, pattern = comp, digits = listOf(d)) // الخطوة
            }
        }
        return null // لا شيء
    }

    /** سلسلة XY: خلايا ثنائية المرشحين متصلة، طرفاها يشتركان في رقم يُحذف مما يراهما. */
    private fun xyChain(): Step? { // البحث
        val bi = (0 until n).filter { values[it] == 0 && Bits.count(cand[it]) == 2 } // الخلايا الثنائية
        val biSet = bi.toHashSet() // للبحث السريع
        val path = ArrayList<Int>() // المسار
        fun other(c: Int, d: Int) = Bits.single(cand[c] and Bits.bit(d).inv()) // الرقم الآخر في الخلية
        fun dfs(cur: Int, need: Int, z: Int, start: Int): Step? { // التعمق
            if (path.size >= 8) return null // حد الطول
            for (nb in grid.peers[cur]) { // الجيران
                if (nb !in biSet || nb in path || !Bits.has(cand[nb], need)) continue // غير صالح
                val next = other(nb, need) // الرقم التالي
                path += nb // إضافة
                if (next == z && path.size >= 3) { // اكتملت السلسلة
                    val elims = (0 until n).filter { c -> values[c] == 0 && c !in path && Bits.has(cand[c], z) && grid.arePeers(c, start) && grid.arePeers(c, nb) }.map { CellDigit(it, z) } // الحذف
                    if (elims.isNotEmpty()) return Step(Technique.XY_CHAIN, eliminations = elims, pattern = path.toList(), digits = listOf(z)) // الخطوة
                }
                dfs(nb, next, z, start)?.let { return it } // التعمق
                path.removeAt(path.size - 1) // التراجع
            }
            return null // لا شيء
        }
        for (s in bi) for (z in Bits.digits(cand[s])) { path.clear(); path += s; dfs(s, other(s, z), z, s)?.let { return it } } // كل بداية
        return null // لا شيء
    }
}

/** نتيجة التقييم: هل حُلّ منطقيًا، وأصعب درجة لزمت، وعدد مرات كل تقنية. */
data class Rating(val solved: Boolean, val maxTier: Int, val counts: Map<Technique, Int>) // النتيجة

/** مقيّم الصعوبة. */
object Rater {
    /** يحل منطقيًا حتى [maxTier] ويعيد التقييم. */
    fun rate(grid: Grid, cages: List<Cage>, givens: List<Int>, maxTier: Int = 6): Rating { // التقييم
        val s = LogicSolver(grid, cages, givens) // المحلّل
        val counts = HashMap<Technique, Int>() // العدّاد
        var top = 0 // أصعب درجة
        while (true) { // حتى التوقف
            val step = s.nextStep(maxTier) ?: break // الخطوة التالية
            counts[step.technique] = (counts[step.technique] ?: 0) + 1 // العد
            top = maxOf(top, step.technique.tier) // الأصعب
            s.apply(step) // التطبيق
        }
        return Rating(s.solved && !s.broken, top, counts) // النتيجة
    }
}
