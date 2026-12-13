package com.mmlab.sudofun.domain.game // حزمة اللعب

import com.mmlab.sudofun.domain.logic.CellDigit // خلية ورقم
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import kotlinx.serialization.Serializable // JSON

/** حالة الجولة. */
@Serializable
enum class Status { PLAYING, WON, FAILED } // جارية، فوز، انتهت الأخطاء

/** لقطة خلية قبل الحركة أو بعدها (للتراجع والإعادة). */
@Serializable
data class CellSnap(val cell: Int, val value: Int, val notes: Int) // الخلية والقيمة والملاحظات

/** حركة: لقطات الخلايا المتأثرة قبلها وبعدها. */
@Serializable
data class Move(val before: List<CellSnap>, val after: List<CellSnap>) // قبل وبعد

/** قواعد الجولة من الإعدادات. */
@Serializable
data class Rules(val mistakeLimit: Boolean = true, val instantCheck: Boolean = true) // حد الأخطاء والفحص الفوري

/**
 * حالة اللعبة كاملة (تُحفظ بعد كل حركة وتُستأنف كما هي).
 * @param notes ملاحظات القلم لكل خلية كقناع بتات. @param removed مرشحون حذفتهم تلميحات مكشوفة.
 */
@Serializable
data class GameState(
    val puzzle: Puzzle, // اللغز
    val values: List<Int> = puzzle.givens, // القيم الحالية
    val notes: List<Int> = List(puzzle.givens.size) { 0 }, // الملاحظات
    val mistakes: Int = 0, // الأخطاء
    val hintsUsed: Int = 0, // التلميحات المستخدمة
    val extraHintUnlocked: Boolean = false, // فُتح التلميح الإضافي؟
    val secondChanceUsed: Boolean = false, // استُخدمت الفرصة الثانية؟
    val elapsedMs: Long = 0, // الوقت المنقضي
    val history: List<Move> = emptyList(), // سجل الحركات
    val redo: List<Move> = emptyList(), // حركات الإعادة
    val removed: List<CellDigit> = emptyList(), // المحذوف بالتلميحات
    val status: Status = Status.PLAYING, // الحالة
    val started: Boolean = false, // هل بدأ اللعب فعلًا (أول حركة)؟
    val rules: Rules = Rules(), // القواعد
) {
    /** هل الخلية معطاة؟ */
    fun isGiven(cell: Int): Boolean = puzzle.givens[cell] != 0 // الفحص
    /** هل القيمة خاطئة (تُعرض فقط إن كان الفحص الفوري مفعّلًا)؟ */
    fun isWrong(cell: Int): Boolean = values[cell] != 0 && !isGiven(cell) && values[cell] != puzzle.solution[cell] // الفحص
    /** عدد مرات وضع كل رقم (لعدّاد الأرقام المتبقية). */
    fun placedCount(d: Int): Int = values.count { it == d } // العد
    /** المتبقي من الرقم. */
    fun remaining(d: Int): Int = (puzzle.grid.size - placedCount(d)).coerceAtLeast(0) // الباقي
    /** هل امتلأت الشبكة؟ */
    val full: Boolean get() = values.none { it == 0 } // الفحص
    /** هل الشبكة محلولة بشكل صحيح؟ */
    val solvedCorrectly: Boolean get() = values == puzzle.solution // المطابقة
    /** خلايا متعارضة (الرقم نفسه مكرر في بيت) لإظهارها حتى دون الفحص الفوري. */
    fun conflicts(): Set<Int> { // البحث
        val out = HashSet<Int>() // النتيجة
        val g = puzzle.grid // الشبكة
        for (h in g.houses) { // كل بيت
            val seen = HashMap<Int, Int>() // الرقم ← الخلية
            for (c in h) { val v = values[c]; if (v == 0) continue; val o = seen[v]; if (o != null) { out += o; out += c } else seen[v] = c } // التكرار
        }
        for (cage in puzzle.cages) { // الأقفاص
            val vs = cage.cells.filter { values[it] != 0 } // الممتلئة
            vs.groupBy { values[it] }.values.filter { it.size > 1 }.forEach { out += it } // التكرار في القفص
            if (vs.size == cage.cells.size && vs.sumOf { values[it] } != cage.sum) out += vs // مجموع خاطئ
        }
        return out // النتيجة
    }
}
