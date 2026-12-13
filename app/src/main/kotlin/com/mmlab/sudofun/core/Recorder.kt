package com.mmlab.sudofun.core // حزمة البنية الأساسية

import com.mmlab.sudofun.data.GamesRepository // الألعاب
import com.mmlab.sudofun.data.ProgressRepository // التقدم
import com.mmlab.sudofun.domain.game.GameState // حالة اللعب
import com.mmlab.sudofun.domain.game.Scoring // النقاط
import com.mmlab.sudofun.domain.model.Source // المصدر
import com.mmlab.sudofun.domain.progress.Achievement // الإنجازات
import com.mmlab.sudofun.domain.progress.AchievementRules // قواعد الإنجازات
import com.mmlab.sudofun.domain.progress.Daily // اليومي
import com.mmlab.sudofun.domain.progress.ProgressContext // سياق التقدم
import com.mmlab.sudofun.domain.progress.WinEvent // حدث الفوز
import java.time.LocalDate // التاريخ

/** ملخص الفوز لشاشة النتيجة. */
data class WinSummary(val score: Int, val timeMs: Long, val mistakes: Int, val hints: Int, val bestTime: Boolean, val bestScore: Boolean, val badges: List<Achievement>, val monthComplete: Boolean) // الملخص

/** يسجل بداية الجولات ونتائجها في الإحصاءات والتقدم والإنجازات. */
class Recorder(private val progress: ProgressRepository, private val games: GamesRepository) {
    /** جولة جديدة بدأت (تُحسب ملعوبة). */
    suspend fun started(s: GameState) { progress.stats { it.started(s.puzzle.variant, s.puzzle.level) } } // العد

    /** انتهت الأخطاء (تنقطع سلسلة الفوز). */
    suspend fun lost(s: GameState) { progress.stats { it.lost(s.puzzle.variant, s.puzzle.level) } } // الانقطاع

    /** فوز: النقاط، أفضل الأرقام، علامات الأرشيف واليومي، والشارات الجديدة. */
    suspend fun won(s: GameState, today: LocalDate = LocalDate.now()): WinSummary { // التسجيل
        val p = s.puzzle // اللغز
        val score = Scoring.score(p.variant, p.level, s.elapsedMs, s.mistakes, s.hintsUsed) // النقاط
        val before = progress.current().stats[p.variant, p.level] // الإحصاءات السابقة
        var newBadges: Set<Achievement> = emptySet(); var monthDone = false // الناتج
        progress.update { d -> // تحديث واحد ذري
            val archive = if (p.source == Source.ARCHIVE) d.archiveSolved + p.id else d.archiveSolved // الأرشيف
            val dailyDate = if (p.source == Source.DAILY) p.id.removePrefix("daily-") else null // تاريخ اليومي
            val daily = if (dailyDate != null) d.dailyDone + dailyDate else d.dailyDone // علامات اليومي
            val dates = daily.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet() // التواريخ
            monthDone = dailyDate != null && Daily.monthComplete(java.time.YearMonth.from(LocalDate.parse(dailyDate)), dates) // اكتمل الشهر؟
            val ctx = ProgressContext(archive.size, Daily.streak(dates, today), Daily.completedMonths(dates).size) // السياق
            newBadges = AchievementRules.evaluate(WinEvent(p.variant, p.level, p.source, s.mistakes, s.hintsUsed), ctx, d.achievements) // الجديد
            d.copy(stats = d.stats.won(p.variant, p.level, s.elapsedMs, score), archiveSolved = archive, dailyDone = daily, achievements = d.achievements + newBadges) // الحفظ
        }
        games.remove(GamesRepository.slotOf(p)) // لا حاجة لحفظ جولة منتهية
        val bestTime = before.bestTimeMs == null || s.elapsedMs < before.bestTimeMs!! // رقم قياسي في الوقت
        val bestScore = score > before.bestScore // رقم قياسي في النقاط
        return WinSummary(score, s.elapsedMs, s.mistakes, s.hintsUsed, bestTime, bestScore, newBadges.sortedBy { it.ordinal }, monthDone) // الملخص
    }
}
