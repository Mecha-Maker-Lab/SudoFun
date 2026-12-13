package com.mmlab.sudofun.data // اختبارات البيانات

import androidx.test.core.app.ApplicationProvider // سياق الاختبار
import androidx.test.ext.junit.runners.AndroidJUnit4 // المشغّل
import com.google.common.truth.Truth.assertThat // التأكيدات
import com.mmlab.sudofun.domain.game.GameEngine // المحرك
import com.mmlab.sudofun.domain.game.GameState // الحالة
import com.mmlab.sudofun.domain.logic.Rater // المقيّم
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Achievement // الإنجاز
import com.mmlab.sudofun.domain.solver.BacktrackSolver // المحلّل
import kotlinx.coroutines.flow.first // أول قيمة
import kotlinx.coroutines.runBlocking // تشغيل متزامن
import org.junit.Test // الاختبار
import org.junit.runner.RunWith // المشغّل

/** اختبارات المستودعات والأرشيف المضمّن. */
@RunWith(AndroidJUnit4::class)
class DataTest {
    private val ctx = ApplicationProvider.getApplicationContext<android.content.Context>() // السياق

    @Test fun settingsRoundTrip() = runBlocking { // الإعدادات
        val repo = SettingsRepository(ctx) // المستودع
        assertThat(repo.current().theme).isEqualTo(ThemeId.TRADITIONAL) // الافتراضي
        assertThat(repo.current().sound).isTrue(); assertThat(repo.current().firstSessionDone).isFalse() // الصوت والجلسة
        repo.setTheme(ThemeId.ARABIC); repo.setAppearance(Appearance.DARK); repo.setNumberFirst(true); repo.setMistakeLimit(false) // التغيير
        repo.setInstantCheck(false); repo.setShowTimer(false); repo.setSound(false); repo.setHaptics(false); repo.setKidsPictures(false) // التغيير
        repo.setAdsRemoved(true); repo.setIntroSeen(); repo.markSessionEnded() // البقية
        val s = repo.current() // القراءة
        assertThat(s.theme).isEqualTo(ThemeId.ARABIC); assertThat(s.appearance).isEqualTo(Appearance.DARK); assertThat(s.numberFirst).isTrue() // التحقق
        assertThat(s.rules.mistakeLimit).isFalse(); assertThat(s.rules.instantCheck).isFalse(); assertThat(s.showTimer).isFalse() // التحقق
        assertThat(s.sound).isFalse(); assertThat(s.haptics).isFalse(); assertThat(s.kidsPictures).isFalse(); assertThat(s.adsRemoved).isTrue() // التحقق
        assertThat(s.firstSessionDone).isTrue(); assertThat(s.introSeen).isTrue() // الجلسة
        repo.clearProgressFlags(); assertThat(repo.current().introSeen).isFalse() // المسح
    }

    @Test fun archiveIsVerified() { // الأرشيف
        val arch = ArchiveRepository(ctx).byLevel // الأرشيف
        assertThat(arch.keys).containsExactlyElementsIn(Level.entries) // كل المستويات
        for ((level, list) in arch) { // كل مستوى
            assertThat(list).hasSize(100) // 100 لغز
            assertThat(list.map { it.givens }.toSet()).hasSize(100) // بلا تكرار
            for (p in list) { // كل لغز: حل وحيد ومستوى صحيح بالتقنيات
                assertThat(BacktrackSolver(p.grid).countSolutions(p.givens)).isEqualTo(1) // وحيد
                val r = Rater.rate(p.grid, emptyList(), p.givens) // التقييم
                assertThat(r.solved).isTrue(); assertThat(r.maxTier).isEqualTo(level.tier) // المستوى
            }
        }
        assertThat(ArchiveRepository(ctx).byId("archive-HARD-7")!!.level).isEqualTo(Level.HARD) // البحث بالمعرّف
    }

    @Test fun lessonsAndPool() = runBlocking { // الدروس والمخزون
        val lessons = LessonRepository(ctx).all // الدروس
        assertThat(lessons.size).isAtLeast(15) // أغلب التقنيات
        lessons.forEach { l -> assertThat(l.values[l.target.cell]).isEqualTo(0) } // الهدف فارغ
        val pool = PoolRepository(ctx) // المخزون
        pool.seedIfNeeded(); pool.seedIfNeeded() // مرة واحدة فعليًا
        assertThat(pool.count(Variant.CLASSIC, Level.EXTREME)).isEqualTo(4) // المضمّن
        val p = pool.take(Variant.CLASSIC, Level.EXTREME)!! // الأخذ
        assertThat(pool.count(Variant.CLASSIC, Level.EXTREME)).isEqualTo(3) // نقص
        pool.add(p); assertThat(pool.count(Variant.CLASSIC, Level.EXTREME)).isEqualTo(4) // الإضافة
        assertThat(pool.take(Variant.KIDS4, Level.EASY)).isNull() // فارغ
        assertThat(pool.nextSeed()).isLessThan(pool.nextSeed()) // العدّاد يزيد
    }

    @Test fun gamesAndProgress() = runBlocking { // الألعاب والتقدم
        val games = GamesRepository(ctx); games.clear() // المستودع
        val p = ArchiveRepository(ctx).byLevel.getValue(Level.EASY).first() // لغز
        val slot = GamesRepository.slotOf(p) // الخانة
        assertThat(slot).isEqualTo(p.id) // معرّف الأرشيف
        val s = GameEngine.place(GameState(p), p.givens.indexOf(0), 5).state // حركة
        games.save(slot, s); assertThat(games.get(slot)).isEqualTo(s) // الحفظ والاستعادة
        assertThat(games.data.first().last).isEqualTo(slot) // آخر خانة
        games.remove(slot); assertThat(games.get(slot)).isNull() // الحذف
        assertThat(GamesRepository.slotOf(p.copy(source = com.mmlab.sudofun.domain.model.Source.ENDLESS))).isEqualTo("endless-CLASSIC-EASY") // خانة اللانهائي
        val prog = ProgressRepository(ctx); prog.clear() // التقدم
        prog.stats { it.started(Variant.CLASSIC, Level.EASY).won(Variant.CLASSIC, Level.EASY, 1000, 900) } // إحصاءة
        prog.award(setOf(Achievement.FIRST_WIN)) // شارة
        prog.update { it.copy(dailyDone = it.dailyDone + "2026-12-13") } // يوم
        val d = prog.current() // القراءة
        assertThat(d.stats[Variant.CLASSIC, Level.EASY].wins).isEqualTo(1); assertThat(d.achievements).contains(Achievement.FIRST_WIN); assertThat(d.dailyDone).contains("2026-12-13") // التحقق
        prog.clear(); assertThat(prog.current()).isEqualTo(ProgressData()) // المسح
    }
}
