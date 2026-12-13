package com.mmlab.sudofun.domain.solver // حزمة المحلّل

import com.mmlab.sudofun.domain.model.Cage // القفص
import com.mmlab.sudofun.domain.model.Grid // الشبكة
import kotlin.random.Random // العشوائية

/**
 * محلّل بالتراجع (backtracking) بأقنعة البتات واختيار الخلية الأقل مرشحين أولًا (MRV).
 * يدعم القطرين (عبر بيوت الشبكة) وأقفاص Killer (لا تكرار + المجموع، مع تقليم حدود المجموع).
 * يُستخدم لفحص تفرّد الحل، ولملء شبكة كاملة عشوائية عند التوليد.
 */
class BacktrackSolver(private val grid: Grid, private val cages: List<Cage> = emptyList()) {
    private val n = grid.cellCount // عدد الخلايا
    private val all = grid.allMask // كل الأرقام
    /** كل وحدات عدم التكرار: البيوت ثم الأقفاص. */
    private val units: List<IntArray> = grid.houses + cages.map { it.cells.toIntArray() } // الوحدات
    /** وحدات كل خلية. */
    private val cellUnits: Array<IntArray> = Array(n) { c -> units.indices.filter { c in units[it] }.toIntArray() } // لكل خلية
    /** قفص كل خلية (-1 إن لم تكن في قفص). */
    private val cellCage = IntArray(n) { -1 }.also { arr -> cages.forEachIndexed { i, cage -> cage.cells.forEach { arr[it] = i } } } // الربط

    // حالة البحث
    private val values = IntArray(n) // القيم الحالية
    private val used = IntArray(units.size) // الأرقام المستخدمة في كل وحدة
    private val cageRemain = IntArray(cages.size) // المجموع المتبقي لكل قفص
    private val cageEmpty = IntArray(cages.size) // الخلايا الفارغة في كل قفص
    private var found = 0 // الحلول المعثور عليها
    private var limit = 2 // حد التوقف
    private var rnd: Random? = null // ترتيب عشوائي اختياري
    private var firstSolution: IntArray? = null // أول حل
    private var nodes = 0L // عدد العقد (حماية من البحث الطويل جدًا)
    private var nodeLimit = Long.MAX_VALUE // حد العقد

    /**
     * يعدّ الحلول حتى [limit].
     * @return عدد الحلول (0 إن كان المعطى متناقضًا)، أو -1 إن تجاوز حد العقد.
     */
    fun countSolutions(start: List<Int>, limit: Int = 2, maxNodes: Long = Long.MAX_VALUE): Int { // العد
        if (!load(start)) return 0 // تناقض في المعطى
        this.limit = limit; found = 0; rnd = null; firstSolution = null; nodes = 0; nodeLimit = maxNodes // التهيئة
        search() // البحث
        return if (nodes >= nodeLimit && found < limit) -1 else found // -1 إن توقفنا عند حد العقد قبل الحسم
    }

    /** هل للغز حل وحيد؟ */
    fun isUnique(start: List<Int>): Boolean = countSolutions(start, 2) == 1 // الفحص

    /** يحل اللغز ويعيد أول حل، أو null. */
    fun solve(start: List<Int>): List<Int>? { // الحل
        if (!load(start)) return null // تناقض
        limit = 1; found = 0; rnd = null; firstSolution = null; nodes = 0; nodeLimit = Long.MAX_VALUE // التهيئة
        search() // البحث
        return firstSolution?.toList() // النتيجة
    }

    /** يملأ شبكة كاملة صالحة بترتيب أرقام عشوائي (أساس التوليد). */
    fun randomFill(random: Random, start: List<Int> = List(n) { 0 }): List<Int>? { // الملء
        if (!load(start)) return null // تناقض
        limit = 1; found = 0; rnd = random; firstSolution = null; nodes = 0; nodeLimit = 200_000 // التهيئة مع حد أمان
        search() // البحث
        return firstSolution?.toList() // الشبكة الكاملة
    }

    /** يحمّل المعطى ويتحقق من عدم وجود تكرار. */
    private fun load(start: List<Int>): Boolean { // التحميل
        require(start.size == n) // الحجم
        used.fill(0); values.fill(0) // تصفير
        cages.forEachIndexed { i, c -> cageRemain[i] = c.sum; cageEmpty[i] = c.cells.size } // الأقفاص
        for (c in 0 until n) { // كل خلية
            val d = start[c]; if (d == 0) continue // الفارغة
            val b = Bits.bit(d) // القناع
            if (cellUnits[c].any { used[it] and b != 0 }) return false // تكرار
            place(c, d) // الوضع
        }
        return cages.indices.all { cageEmpty[it] > 0 || cageRemain[it] == 0 } && cages.indices.all { cageRemain[it] >= 0 } // مجاميع الأقفاص الممتلئة صحيحة
    }

    /** يضع رقمًا ويحدّث الأقنعة. */
    private fun place(c: Int, d: Int) { // الوضع
        values[c] = d; val b = Bits.bit(d) // القيمة
        for (u in cellUnits[c]) used[u] = used[u] or b // الوحدات
        val k = cellCage[c]; if (k >= 0) { cageRemain[k] -= d; cageEmpty[k]-- } // القفص
    }

    /** يزيل الرقم (عند التراجع). */
    private fun unplace(c: Int) { // الإزالة
        val d = values[c]; val b = Bits.bit(d); values[c] = 0 // القيمة
        for (u in cellUnits[c]) used[u] = used[u] and b.inv() // الوحدات
        val k = cellCage[c]; if (k >= 0) { cageRemain[k] += d; cageEmpty[k]++ } // القفص
    }

    /** مرشحو الخلية مع تقليم مجموع القفص. */
    private fun candidates(c: Int): Int { // الحساب
        var m = all // كل الأرقام
        for (u in cellUnits[c]) m = m and used[u].inv() // حذف المستخدم
        val k = cellCage[c]; if (k < 0 || m == 0) return m // لا قفص
        val rem = cageRemain[k]; val empty = cageEmpty[k] // المتبقي
        if (empty == 1) return if (rem in 1..grid.size && m and Bits.bit(rem) != 0) Bits.bit(rem) else 0 // الخلية الأخيرة: الرقم محدد
        val cageUnit = grid.houses.size + k // وحدة القفص
        val free = all and used[cageUnit].inv() // الأرقام غير المستخدمة في القفص
        var out = 0 // النتيجة
        for (d in Bits.digits(m)) { // لكل مرشح
            val rest = rem - d; val others = Bits.digits(free and Bits.bit(d).inv()) // ما يبقى للخلايا الأخرى
            if (others.size < empty - 1) continue // لا يكفي
            val lo = others.take(empty - 1).sum(); val hi = others.takeLast(empty - 1).sum() // أصغر وأكبر مجموع ممكن
            if (rest in lo..hi) out = out or Bits.bit(d) // ممكن
        }
        return out // المرشحون
    }

    /** البحث العودي. @return true إن وجب التوقف (بلغنا الحد). */
    private fun search(): Boolean { // البحث
        if (++nodes >= nodeLimit) return true // حد الأمان
        var best = -1; var bestMask = 0; var bestCount = 99 // أفضل خلية
        for (c in 0 until n) { // كل الخلايا
            if (values[c] != 0) continue // الممتلئة
            val m = candidates(c); val cnt = Bits.count(m) // المرشحون
            if (cnt == 0) return false // طريق مسدود
            if (cnt < bestCount) { best = c; bestMask = m; bestCount = cnt; if (cnt == 1) break } // الأقل
        }
        if (best < 0) { // اكتملت الشبكة
            found++ // حل جديد
            if (firstSolution == null) firstSolution = values.copyOf() // حفظ الأول
            return found >= limit // التوقف عند الحد
        }
        val ds = Bits.digits(bestMask).let { l -> rnd?.let { l.shuffled(it) } ?: l } // الترتيب
        for (d in ds) { // لكل رقم
            place(best, d) // الوضع
            val stop = search() // التعمق
            unplace(best) // التراجع
            if (stop) return true // توقف
        }
        return false // استمر
    }
}
