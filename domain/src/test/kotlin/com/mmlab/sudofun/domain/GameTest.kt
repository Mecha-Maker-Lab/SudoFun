package com.mmlab.sudofun.domain // اختبارات المجال

import com.google.common.truth.Truth.assertThat // التأكيدات
import com.mmlab.sudofun.domain.game.GameEngine // المحرك
import com.mmlab.sudofun.domain.game.GameState // الحالة
import com.mmlab.sudofun.domain.game.HintResult // التلميح
import com.mmlab.sudofun.domain.game.Limits // الحدود
import com.mmlab.sudofun.domain.game.MoveEvent // الأحداث
import com.mmlab.sudofun.domain.game.Rules // القواعد
import com.mmlab.sudofun.domain.game.Scoring // النقاط
import com.mmlab.sudofun.domain.game.Status // الحالة
import com.mmlab.sudofun.domain.gen.Generator // المولّد
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.model.parseDigits // التحويل
import com.mmlab.sudofun.domain.solver.Bits // البتات
import kotlinx.serialization.json.Json // JSON
import org.junit.Test // الاختبار
import kotlin.random.Random // العشوائية

/** اختبارات محرك اللعب والنقاط. */
class GameTest {
    private val puzzle = Puzzle("t", Variant.CLASSIC, Level.EASY, // لغز معروف
        parseDigits("530070000600195000098000060800060003400803001700020006060000280000419005000080079"),
        parseDigits("534678912672195348198342567859761423426853791713924856961537284287419635345286179"))
    private val fresh = GameState(puzzle) // حالة جديدة
    private val empty = puzzle.givens.indexOfFirst { it == 0 } // أول خلية فارغة (2)

    @Test fun placeCorrectAndRemoveNotes() { // الوضع
        var s = GameEngine.toggleNote(fresh, 3, 4) // ملاحظة 4 في خلية جارة (الصف نفسه)
        assertThat(Bits.has(s.notes[3], 4)).isTrue() // موجودة
        val r = GameEngine.place(s, empty, 4) // الرقم الصحيح للخلية 2
        assertThat(r.event).isEqualTo(MoveEvent.PLACED); s = r.state // وُضع
        assertThat(s.values[empty]).isEqualTo(4) // القيمة
        assertThat(Bits.has(s.notes[3], 4)).isFalse() // حُذفت الملاحظة تلقائيًا
        assertThat(s.started).isTrue() // بدأ اللعب
        assertThat(s.remaining(4)).isEqualTo(9 - s.placedCount(4)) // العداد
        assertThat(GameEngine.place(s, 0, 1).event).isEqualTo(MoveEvent.NONE) // الخلية المعطاة لا تتغير
        assertThat(GameEngine.place(s, empty, 4).state.values[empty]).isEqualTo(0) // الرقم نفسه = محو
    }

    @Test fun mistakesAndSecondChance() { // الأخطاء
        var s = fresh // البداية
        repeat(2) { s = GameEngine.place(s, empty, if (it == 0) 1 else 2).state } // خطآن
        assertThat(s.mistakes).isEqualTo(2); assertThat(s.isWrong(empty)).isTrue() // العد
        val r = GameEngine.place(s, empty, 6) // الخطأ الثالث
        assertThat(r.event).isEqualTo(MoveEvent.FAILED); assertThat(r.state.status).isEqualTo(Status.FAILED) // انتهت
        assertThat(GameEngine.place(r.state, empty, 4).event).isEqualTo(MoveEvent.NONE) // لا لعب بعد الانتهاء
        val sc = GameEngine.secondChance(r.state) // الفرصة الثانية
        assertThat(sc.status).isEqualTo(Status.PLAYING); assertThat(sc.mistakes).isEqualTo(Limits.MAX_MISTAKES - 1); assertThat(sc.values[empty]).isEqualTo(0) // استؤنفت
        assertThat(GameEngine.secondChance(sc.copy(status = Status.FAILED)).status).isEqualTo(Status.FAILED) // مرة واحدة فقط
        assertThat(GameEngine.restart(sc).values).isEqualTo(puzzle.givens) // إعادة البدء
    }

    @Test fun noLimitAndNoInstantCheck() { // الإعدادات
        var s = fresh.copy(rules = Rules(mistakeLimit = false, instantCheck = true)) // بلا حد
        repeat(5) { s = GameEngine.place(s, empty, listOf(1, 2, 6, 7, 8)[it]).state } // خمسة أخطاء
        assertThat(s.status).isEqualTo(Status.PLAYING); assertThat(s.mistakes).isEqualTo(5) // مستمر
        val quiet = GameEngine.place(fresh.copy(rules = Rules(instantCheck = false)), empty, 1) // بلا فحص فوري
        assertThat(quiet.event).isEqualTo(MoveEvent.PLACED); assertThat(quiet.state.mistakes).isEqualTo(0) // لا عدّ
        assertThat(GameEngine.withRules(fresh, Rules(false, false)).rules.mistakeLimit).isFalse() // تحديث القواعد
    }

    @Test fun winAndFullWithErrors() { // الفوز
        var s = fresh // البداية
        val empties = puzzle.givens.indices.filter { puzzle.givens[it] == 0 } // الفارغة
        empties.dropLast(1).forEach { s = GameEngine.place(s, it, puzzle.solution[it]).state } // كل شيء إلا الأخيرة
        val last = empties.last() // الأخيرة
        val wrong = GameEngine.place(s.copy(rules = Rules(instantCheck = false)), last, puzzle.solution[last] % 9 + 1) // خاطئة
        assertThat(wrong.event).isEqualTo(MoveEvent.FULL_WITH_ERRORS) // ممتلئة بخطأ
        assertThat(wrong.state.conflicts()).isNotEmpty() // تعارض ظاهر
        val win = GameEngine.place(s, last, puzzle.solution[last]) // صحيحة
        assertThat(win.event).isEqualTo(MoveEvent.WON); assertThat(win.state.status).isEqualTo(Status.WON) // فوز
        assertThat(GameEngine.tick(win.state, 1000).elapsedMs).isEqualTo(win.state.elapsedMs) // المؤقت يتوقف بعد الفوز
    }

    @Test fun undoRedoAndErase() { // التراجع
        val s1 = GameEngine.place(fresh, empty, 4).state // وضع
        val u = GameEngine.undo(s1) // تراجع
        assertThat(u.values[empty]).isEqualTo(0); assertThat(u.redo).hasSize(1) // رجع
        val r = GameEngine.redo(u) // إعادة
        assertThat(r.values[empty]).isEqualTo(4) // عاد
        assertThat(GameEngine.erase(r, empty).values[empty]).isEqualTo(0) // المحو
        assertThat(GameEngine.erase(r, 0)).isEqualTo(r) // لا محو للمعطى
        assertThat(GameEngine.undo(fresh)).isEqualTo(fresh); assertThat(GameEngine.redo(fresh)).isEqualTo(fresh) // لا شيء
        assertThat(GameEngine.toggleNote(r, empty, 3)).isEqualTo(r) // لا ملاحظات في خلية ممتلئة
    }

    @Test fun autoNotesAndHints() { // الملاحظات والتلميحات
        val a = GameEngine.autoNotes(fresh) // ملاحظات تلقائية
        assertThat(Bits.has(a.notes[empty], puzzle.solution[empty])).isTrue() // الحل بين المرشحين
        assertThat(a.notes[0]).isEqualTo(0) // لا ملاحظات للمعطى
        val hint = GameEngine.findHint(fresh) // تلميح
        assertThat(hint).isInstanceOf(HintResult.Logical::class.java) // خطوة منطقية
        val after = GameEngine.revealHint(fresh, hint).state // الكشف
        assertThat(after.hintsUsed).isEqualTo(1) // عُدّ
        val wrong = GameEngine.place(fresh, empty, 1).state // خطأ
        val wh = GameEngine.findHint(wrong) // يشير إلى الخطأ أولًا
        assertThat(wh).isEqualTo(HintResult.WrongCell(empty)) // الخلية الخاطئة
        assertThat(GameEngine.revealHint(wrong, wh).state.values[empty]).isEqualTo(0) // تُمحى
        assertThat(GameEngine.revealHint(fresh, HintResult.Reveal(empty, 4)).state.values[empty]).isEqualTo(4) // كشف مباشر
    }

    @Test fun hintLimitsAndExtraHint() { // حدود التلميح
        var s = fresh // البداية
        repeat(Limits.FREE_HINTS) { s = GameEngine.revealHint(s, GameEngine.findHint(s)).state } // ثلاثة تلميحات
        assertThat(GameEngine.canHint(s)).isFalse() // نفدت
        assertThat(GameEngine.revealHint(s, GameEngine.findHint(s)).state).isEqualTo(s) // لا شيء
        assertThat(GameEngine.canUnlockExtraHint(s)).isTrue() // يمكن فتح الإضافي
        s = GameEngine.unlockExtraHint(s); assertThat(GameEngine.canHint(s)).isTrue() // فُتح
        s = GameEngine.revealHint(s, GameEngine.findHint(s)).state // الرابع
        assertThat(GameEngine.canHint(s)).isFalse(); assertThat(GameEngine.canUnlockExtraHint(s)).isFalse() // مرة واحدة فقط
        assertThat(GameEngine.unlockExtraHint(s)).isEqualTo(s) // لا شيء
    }

    @Test fun eliminationHintUpdatesNotes() { // تلميح الحذف
        val p = Generator.generate(Variant.CLASSIC, Level.HARD, Random(5), "h") // لغز صعب
        var s = GameState(p) // الحالة
        var guard = 0 // حماية
        while (guard++ < 200) { // نحل بالتلميحات حتى خطوة حذف
            val h = GameEngine.findHint(s) as HintResult.Logical // التلميح
            if (h.step.placements.isEmpty()) { // خطوة حذف
                val next = GameEngine.revealHint(s.copy(hintsUsed = 0), h).state // الكشف
                assertThat(next.removed).containsAtLeastElementsIn(h.step.eliminations) // سُجّل الحذف
                h.step.eliminations.forEach { assertThat(Bits.has(next.notes[it.cell], it.digit)).isFalse() } // الملاحظات محدّثة
                assertThat(GameEngine.candidates(next).let { c -> h.step.eliminations.none { Bits.has(c[it.cell], it.digit) } }).isTrue() // المرشحون يحترمون الحذف
                return // نجح
            }
            s = GameEngine.place(s, h.step.placements[0].cell, h.step.placements[0].digit).state // نتقدم
        }
        error("no elimination step found") // لم نجد
    }

    @Test fun killerConflicts() { // تعارض الأقفاص
        val p = Generator.generate(Variant.KILLER, Level.EASY, Random(1), "k") // Killer
        val cage = p.cages.first { it.cells.size >= 2 && it.cells.all { c -> p.givens[c] == 0 } } // قفص فارغ
        var s = GameState(p, rules = Rules(instantCheck = false)) // بلا فحص
        s = GameEngine.place(s, cage.cells[0], 1).state; s = GameEngine.place(s, cage.cells[1], 1).state // تكرار داخل القفص
        assertThat(s.conflicts()).containsAtLeast(cage.cells[0], cage.cells[1]) // ظاهر
    }

    @Test fun scoringFormula() { // النقاط
        assertThat(Scoring.score(Variant.CLASSIC, Level.EASY, 0, 0, 0)).isEqualTo(1000 + 480 * 2) // أقصى مكافأة
        assertThat(Scoring.score(Variant.CLASSIC, Level.EASY, 10_000_000, 0, 0)).isEqualTo(1000) // بلا مكافأة وقت
        assertThat(Scoring.score(Variant.CLASSIC, Level.EASY, 10_000_000, 9, 9)).isEqualTo(100) // الحد الأدنى
        Variant.entries.forEach { v -> v.levels.forEach { l -> assertThat(Scoring.base(v, l)).isGreaterThan(0); assertThat(Scoring.parSeconds(v, l)).isGreaterThan(0) } } // كل الأنماط
    }

    @Test fun stateSerializes() { // الحفظ
        val s = GameEngine.place(GameEngine.toggleNote(fresh, 2, 3), 3, 6).state // حالة فيها حركات
        val json = Json { ignoreUnknownKeys = true } // المحوّل
        val back = json.decodeFromString(GameState.serializer(), json.encodeToString(GameState.serializer(), s)) // ذهاب وإياب
        assertThat(back).isEqualTo(s) // متطابقة
    }
}
