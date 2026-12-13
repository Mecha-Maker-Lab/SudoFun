package com.mmlab.sudofun.domain.game // حزمة اللعب

import com.mmlab.sudofun.domain.logic.CellDigit // خلية ورقم
import com.mmlab.sudofun.domain.logic.LogicSolver // المحلّل المنطقي
import com.mmlab.sudofun.domain.logic.Step // خطوة
import com.mmlab.sudofun.domain.solver.Bits // البتات

/** ما حدث بعد الحركة (لتشغيل الصوت والاهتزاز والانتقال). */
enum class MoveEvent { NONE, PLACED, MISTAKE, FAILED, WON, FULL_WITH_ERRORS } // الأحداث

/** نتيجة الحركة: الحالة الجديدة والحدث. */
data class MoveResult(val state: GameState, val event: MoveEvent) // النتيجة

/** نتيجة طلب التلميح. */
sealed interface HintResult {
    /** خلية بها رقم خاطئ: نشير إليها أولًا. */
    data class WrongCell(val cell: Int) : HintResult // خطأ
    /** خطوة منطقية مع شرحها. */
    data class Logical(val step: Step) : HintResult // خطوة
    /** لا توجد خطوة منطقية (احتياط): نكشف خلية. */
    data class Reveal(val cell: Int, val digit: Int) : HintResult // كشف
}

/** حد التلميحات والأخطاء. */
object Limits {
    /** التلميحات المجانية لكل لغز. */
    const val FREE_HINTS = 3 // ثلاثة
    /** حد الأخطاء. */
    const val MAX_MISTAKES = 3 // ثلاثة
}

/** محرك اللعب: دوال خالصة تأخذ الحالة وتعيد حالة جديدة (سهلة الاختبار). */
object GameEngine {

    /** لقطة خلية. */
    private fun snap(s: GameState, c: Int) = CellSnap(c, s.values[c], s.notes[c]) // اللقطة

    /** يطبق تغييرات على الخلايا ويسجل الحركة. */
    private fun commit(s: GameState, changes: Map<Int, Pair<Int, Int>>): GameState { // التسجيل
        if (changes.isEmpty()) return s // لا تغيير
        val before = changes.keys.map { snap(s, it) } // قبل
        val values = s.values.toMutableList(); val notes = s.notes.toMutableList() // نسخ
        changes.forEach { (c, vn) -> values[c] = vn.first; notes[c] = vn.second } // التطبيق
        val after = changes.map { (c, vn) -> CellSnap(c, vn.first, vn.second) } // بعد
        if (before == after) return s // لا فرق فعلي
        return s.copy(values = values, notes = notes, history = s.history + Move(before, after), redo = emptyList(), started = true) // الحالة الجديدة
    }

    /** يضع رقمًا (أو يمحوه إن كان نفسه موضوعًا). */
    fun place(s: GameState, cell: Int, digit: Int): MoveResult { // الوضع
        if (s.status != Status.PLAYING || s.isGiven(cell)) return MoveResult(s, MoveEvent.NONE) // ممنوع
        if (s.values[cell] == digit) return MoveResult(erase(s, cell), MoveEvent.NONE) // نفس الرقم = محو
        val changes = LinkedHashMap<Int, Pair<Int, Int>>() // التغييرات
        changes[cell] = digit to 0 // الرقم بلا ملاحظات
        val nb = Bits.bit(digit).inv() // قناع الحذف
        val g = s.puzzle.grid // الشبكة
        val peers = g.peers[cell].toMutableSet().apply { s.puzzle.cages.firstOrNull { cell in it.cells }?.cells?.let { addAll(it - cell) } } // الجيران والقفص
        for (p in peers) if (s.values[p] == 0 && Bits.has(s.notes[p], digit)) changes[p] = 0 to (s.notes[p] and nb) // حذف الملاحظة تلقائيًا من الجيران
        var next = commit(s, changes) // الحركة
        val wrong = digit != s.puzzle.solution[cell] // خطأ؟
        if (wrong && s.rules.instantCheck) { // خطأ مع الفحص الفوري
            next = next.copy(mistakes = next.mistakes + 1) // عدّ الخطأ
            if (s.rules.mistakeLimit && next.mistakes >= Limits.MAX_MISTAKES) return MoveResult(next.copy(status = Status.FAILED), MoveEvent.FAILED) // انتهت الأخطاء
            return MoveResult(next, MoveEvent.MISTAKE) // خطأ عادي
        }
        return finish(next) // فحص الفوز
    }

    /** يفحص الاكتمال بعد الحركة. */
    private fun finish(s: GameState): MoveResult = when { // الفحص
        s.full && s.solvedCorrectly -> MoveResult(s.copy(status = Status.WON), MoveEvent.WON) // فوز
        s.full -> MoveResult(s, MoveEvent.FULL_WITH_ERRORS) // ممتلئة بأخطاء
        else -> MoveResult(s, MoveEvent.PLACED) // وُضع
    }

    /** يبدّل ملاحظة في خلية فارغة. */
    fun toggleNote(s: GameState, cell: Int, digit: Int): GameState { // التبديل
        if (s.status != Status.PLAYING || s.values[cell] != 0) return s // ممنوع
        return commit(s, mapOf(cell to (0 to (s.notes[cell] xor Bits.bit(digit))))) // التبديل
    }

    /** يمحو رقم الخلية أو ملاحظاتها. */
    fun erase(s: GameState, cell: Int): GameState { // المحو
        if (s.status != Status.PLAYING || s.isGiven(cell)) return s // ممنوع
        return commit(s, mapOf(cell to (0 to 0))) // المحو
    }

    /** تراجع. */
    fun undo(s: GameState): GameState { // التراجع
        if (s.status != Status.PLAYING || s.history.isEmpty()) return s // لا شيء
        val m = s.history.last() // آخر حركة
        return restore(s, m.before).copy(history = s.history.dropLast(1), redo = s.redo + m) // الاستعادة
    }

    /** إعادة. */
    fun redo(s: GameState): GameState { // الإعادة
        if (s.status != Status.PLAYING || s.redo.isEmpty()) return s // لا شيء
        val m = s.redo.last() // آخر تراجع
        val next = restore(s, m.after).copy(history = s.history + m, redo = s.redo.dropLast(1)) // الإعادة
        return if (next.full && next.solvedCorrectly) next.copy(status = Status.WON) else next // قد تكمل الحل
    }

    /** يطبّق لقطات. */
    private fun restore(s: GameState, snaps: List<CellSnap>): GameState { // الاستعادة
        val v = s.values.toMutableList(); val n = s.notes.toMutableList() // نسخ
        snaps.forEach { v[it.cell] = it.value; n[it.cell] = it.notes } // التطبيق
        return s.copy(values = v, notes = n) // الحالة
    }

    /** مرشحو كل خلية فارغة حسب القيم الحالية (للملاحظات التلقائية). */
    fun candidates(s: GameState): IntArray { // الحساب
        val correctOnly = s.values.mapIndexed { i, v -> if (s.isWrong(i) && s.rules.instantCheck) 0 else v } // نتجاهل الأخطاء المعروفة
        return LogicSolver(s.puzzle.grid, s.puzzle.cages, correctOnly, s.removed).cand // المرشحون
    }

    /** ملاحظات تلقائية: يملأ كل الخلايا الفارغة بمرشحيها (حركة واحدة قابلة للتراجع). */
    fun autoNotes(s: GameState): GameState { // التعبئة
        if (s.status != Status.PLAYING) return s // ممنوع
        val cand = candidates(s) // المرشحون
        val changes = s.values.indices.filter { s.values[it] == 0 }.associateWith { 0 to cand[it] } // كل الفارغة
        return commit(s, changes) // الحركة
    }

    /** هل يمكن طلب تلميح الآن؟ */
    fun canHint(s: GameState): Boolean = s.status == Status.PLAYING && s.hintsUsed < Limits.FREE_HINTS + (if (s.extraHintUnlocked) 1 else 0) // الحد
    /** هل يمكن فتح التلميح الإضافي (مرة لكل لغز)؟ */
    fun canUnlockExtraHint(s: GameState): Boolean = s.status == Status.PLAYING && s.hintsUsed >= Limits.FREE_HINTS && !s.extraHintUnlocked // الشرط
    /** فتح التلميح الإضافي. */
    fun unlockExtraHint(s: GameState): GameState = if (canUnlockExtraHint(s)) s.copy(extraHintUnlocked = true) else s // الفتح

    /** يبحث عن التلميح التالي دون تغيير الحالة. */
    fun findHint(s: GameState): HintResult { // البحث
        s.values.indices.firstOrNull { s.isWrong(it) }?.let { return HintResult.WrongCell(it) } // خطأ أولًا
        val solver = LogicSolver(s.puzzle.grid, s.puzzle.cages, s.values, s.removed) // المحلّل
        solver.nextStep()?.let { return HintResult.Logical(it) } // خطوة منطقية
        val c = s.values.indices.first { s.values[it] == 0 } // أول خلية فارغة
        return HintResult.Reveal(c, s.puzzle.solution[c]) // كشف احتياطي
    }

    /** يكشف التلميح (يُحسب تلميحًا واحدًا). */
    fun revealHint(s: GameState, hint: HintResult): MoveResult { // الكشف
        if (!canHint(s)) return MoveResult(s, MoveEvent.NONE) // نفد
        return applyHint(consumeHint(s), hint) // العد ثم التطبيق
    }

    /** يحسب تلميحًا واحدًا عند فتحه (الشرح نفسه مساعدة، فيُحسب قبل الكشف). */
    fun consumeHint(s: GameState): GameState = if (canHint(s)) s.copy(hintsUsed = s.hintsUsed + 1) else s // العد

    /** يطبّق تلميحًا محسوبًا مسبقًا (بلا عدّ إضافي). */
    fun applyHint(counted: GameState, hint: HintResult): MoveResult { // التطبيق
        if (counted.status != Status.PLAYING) return MoveResult(counted, MoveEvent.NONE) // انتهت الجولة
        return when (hint) { // حسب النوع
            is HintResult.WrongCell -> MoveResult(erase(counted, hint.cell), MoveEvent.NONE) // محو الخطأ
            is HintResult.Reveal -> placeCorrect(counted, hint.cell, hint.digit) // وضع
            is HintResult.Logical -> { // خطوة منطقية
                val step = hint.step // الخطوة
                if (step.placements.isNotEmpty()) placeCorrect(counted, step.placements[0].cell, step.placements[0].digit) // وضع الرقم
                else { // حذف مرشحين
                    val cand = candidates(counted) // المرشحون الحاليون
                    val elimMask = HashMap<Int, Int>() // المحذوف لكل خلية
                    step.eliminations.forEach { e -> elimMask[e.cell] = (elimMask[e.cell] ?: 0) or Bits.bit(e.digit) } // التجميع
                    val touched = (step.pattern + elimMask.keys).filter { counted.values[it] == 0 }.distinct() // الخلايا المعروضة
                    val changes = touched.associateWith { c -> val base = if (counted.notes[c] == 0) cand[c] else counted.notes[c]; 0 to (base and (elimMask[c] ?: 0).inv()) } // الملاحظات بعد الحذف
                    MoveResult(commit(counted, changes).copy(removed = counted.removed + step.eliminations), MoveEvent.PLACED) // الحالة
                }
            }
        }
    }

    /** يضع الرقم الصحيح من تلميح (لا يُحسب خطأ). */
    private fun placeCorrect(s: GameState, cell: Int, digit: Int): MoveResult { // الوضع
        val r = place(s.copy(rules = s.rules.copy(instantCheck = false)), cell, digit) // الرقم صحيح دائمًا
        return r.copy(state = r.state.copy(rules = s.rules)) // إعادة القواعد
    }

    /** الفرصة الثانية بعد الخطأ الثالث (مرة لكل لغز): نعود إلى خطأين ونمحو الرقم الخاطئ الأخير. */
    fun secondChance(s: GameState): GameState { // الفرصة
        if (s.status != Status.FAILED || s.secondChanceUsed) return s // غير متاح
        val lastWrong = s.values.indices.lastOrNull { s.isWrong(it) } // آخر خطأ (للمحو)
        val v = s.values.toMutableList(); if (lastWrong != null) v[lastWrong] = 0 // المحو
        return s.copy(values = v, status = Status.PLAYING, mistakes = Limits.MAX_MISTAKES - 1, secondChanceUsed = true) // الاستئناف
    }

    /** إعادة اللغز من البداية. */
    fun restart(s: GameState): GameState = GameState(puzzle = s.puzzle, rules = s.rules) // حالة جديدة

    /** يضيف الوقت المنقضي (فقط أثناء اللعب). */
    fun tick(s: GameState, ms: Long): GameState = if (s.status == Status.PLAYING) s.copy(elapsedMs = s.elapsedMs + ms) else s // الوقت

    /** تحديث القواعد من الإعدادات (مثلًا عند تغيير الإعداد أثناء اللعب). */
    fun withRules(s: GameState, rules: Rules): GameState = s.copy(rules = rules) // التحديث
}
