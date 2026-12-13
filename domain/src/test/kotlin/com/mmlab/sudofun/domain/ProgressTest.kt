package com.mmlab.sudofun.domain // اختبارات المجال

import com.google.common.truth.Truth.assertThat // التأكيدات
import com.mmlab.sudofun.domain.lesson.LessonFinder // الدروس
import com.mmlab.sudofun.domain.logic.Technique // التقنيات
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Achievement // الإنجازات
import com.mmlab.sudofun.domain.progress.AchievementRules // القواعد
import com.mmlab.sudofun.domain.progress.Daily // اليومي
import com.mmlab.sudofun.domain.progress.ProgressContext // السياق
import com.mmlab.sudofun.domain.progress.StatsBook // الإحصاءات
import com.mmlab.sudofun.domain.progress.WinEvent // الفوز
import org.junit.Test // الاختبار
import java.time.LocalDate // التاريخ
import java.time.YearMonth // الشهر
import kotlin.random.Random // العشوائية

/** اختبارات الإحصاءات واليومي والإنجازات والدروس. */
class ProgressTest {
    @Test fun statsAndStreaks() { // الإحصاءات
        var b = StatsBook() // فارغ
        b = b.started(Variant.CLASSIC, Level.HARD).won(Variant.CLASSIC, Level.HARD, 5000, 2000) // فوز
        b = b.started(Variant.CLASSIC, Level.HARD).won(Variant.CLASSIC, Level.HARD, 3000, 1500) // فوز أسرع
        b = b.started(Variant.CLASSIC, Level.HARD).lost(Variant.CLASSIC, Level.HARD) // خسارة
        val s = b[Variant.CLASSIC, Level.HARD] // القراءة
        assertThat(s.played).isEqualTo(3); assertThat(s.wins).isEqualTo(2); assertThat(s.winRate).isEqualTo(67) // العدد والنسبة
        assertThat(s.bestTimeMs).isEqualTo(3000); assertThat(s.bestScore).isEqualTo(2000) // الأفضل
        assertThat(s.currentStreak).isEqualTo(0); assertThat(s.longestStreak).isEqualTo(2) // السلسلة
        assertThat(b[Variant.KILLER, Level.EASY].winRate).isEqualTo(0) // فارغ
        assertThat(b.totalWins(Variant.CLASSIC)).isEqualTo(2) // المجموع
        assertThat(StatsBook.key(Variant.KIDS4, Level.EASY)).isEqualTo("KIDS4_EASY") // المفتاح
    }

    @Test fun dailyIsDeterministicAndScheduled() { // اليومي
        val d = LocalDate.of(2026, 12, 14) // اثنين
        assertThat(Daily.levelFor(d)).isEqualTo(Level.EASY) // سهل
        assertThat(Daily.levelFor(d.plusDays(5))).isEqualTo(Level.EXPERT) // السبت
        assertThat(Daily.puzzle(d).givens).isEqualTo(Daily.puzzle(d).givens) // نفس اللغز دائمًا
        assertThat(Daily.puzzle(d).givens).isNotEqualTo(Daily.puzzle(d.plusDays(1)).givens) // يتغير يوميًا
        assertThat(Daily.puzzle(d).source).isEqualTo(Source.DAILY); assertThat(Daily.id(d)).isEqualTo("daily-2026-12-14") // المصدر والمعرّف
    }

    @Test fun dailyStreakAndMonths() { // السلاسل والأشهر
        val today = LocalDate.of(2026, 2, 28) // اليوم
        val feb = (1..28).map { LocalDate.of(2026, 2, it) }.toSet() // فبراير كامل
        assertThat(Daily.monthComplete(YearMonth.of(2026, 2), feb)).isTrue() // مكتمل
        assertThat(Daily.monthComplete(YearMonth.of(2026, 2), feb - LocalDate.of(2026, 2, 3))).isFalse() // ناقص
        assertThat(Daily.streak(feb, today)).isEqualTo(28) // السلسلة
        assertThat(Daily.streak(feb - today, today)).isEqualTo(27) // من الأمس
        assertThat(Daily.streak(emptySet(), today)).isEqualTo(0) // لا شيء
        assertThat(Daily.completedMonths(feb)).containsExactly(YearMonth.of(2026, 2)) // الكؤوس
    }

    @Test fun achievements() { // الإنجازات
        val e = WinEvent(Variant.CLASSIC, Level.MASTER, Source.ENDLESS, 0, 0) // فوز مثالي
        val got = AchievementRules.evaluate(e, ProgressContext(10, 7, 1), emptySet()) // التقييم
        assertThat(got).containsAtLeast(Achievement.FIRST_WIN, Achievement.FLAWLESS, Achievement.NO_HINTS, Achievement.MASTER_DONE, Achievement.ARCHIVE_10, Achievement.DAILY_STREAK_7, Achievement.MONTH_TROPHY) // الكل
        val k = AchievementRules.evaluate(WinEvent(Variant.KILLER, Level.EASY, Source.ENDLESS, 1, 1), ProgressContext(0, 0, 0), setOf(Achievement.FIRST_WIN)) // Killer
        assertThat(k).containsExactly(Achievement.KILLER_WIN) // فقط الجديد
        assertThat(AchievementRules.evaluate(WinEvent(Variant.KIDS6, Level.EASY, Source.ENDLESS, 1, 1), ProgressContext(0, 0, 0), emptySet())).contains(Achievement.KIDS_WIN) // الأطفال
        assertThat(AchievementRules.evaluate(WinEvent(Variant.DIAGONAL, Level.EASY, Source.ENDLESS, 1, 1), ProgressContext(0, 0, 0), emptySet())).contains(Achievement.DIAGONAL_WIN) // القطري
    }

    @Test fun lessonsAreFound() { // الدروس
        for (t in listOf(Technique.HIDDEN_SINGLE, Technique.NAKED_PAIR, Technique.CAGE_COMBINATION)) { // عيّنة
            val l = LessonFinder.find(t, Random(1), attempts = 60) // البحث
            assertThat(l).isNotNull() // وُجد
            assertThat(l!!.step.technique).isEqualTo(t) // التقنية
            assertThat(l.values[l.target.cell]).isEqualTo(0) // الهدف فارغ
        }
    }
}
