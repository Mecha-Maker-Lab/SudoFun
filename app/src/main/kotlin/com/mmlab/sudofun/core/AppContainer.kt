package com.mmlab.sudofun.core // حزمة البنية الأساسية

import android.content.Context // السياق
import com.mmlab.sudofun.ads.AdsManager // الإعلانات
import com.mmlab.sudofun.audio.Feedback // الصوت والاهتزاز
import com.mmlab.sudofun.audio.SoundEngine // الصوت
import com.mmlab.sudofun.billing.BillingManager // الشراء
import com.mmlab.sudofun.data.ArchiveRepository // الأرشيف
import com.mmlab.sudofun.data.GamesRepository // الألعاب المحفوظة
import com.mmlab.sudofun.data.LessonRepository // الدروس
import com.mmlab.sudofun.data.PoolRepository // المخزون
import com.mmlab.sudofun.data.ProgressRepository // التقدم
import com.mmlab.sudofun.data.SettingsRepository // الإعدادات
import kotlinx.coroutines.CoroutineScope // النطاق
import kotlinx.coroutines.Dispatchers // الخيوط
import kotlinx.coroutines.SupervisorJob // مهمة مشرفة
import kotlinx.coroutines.launch // تشغيل

/** حاوية الاعتماديات الوحيدة (حقن يدوي بسيط بلا مكتبات). */
class AppContainer(context: Context) {
    private val app = context.applicationContext // سياق التطبيق
    /** نطاق التطبيق للعمليات الطويلة (الحفظ والتوليد). */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO) // لا يُلغى بفشل عملية واحدة
    val settings = SettingsRepository(app) // الإعدادات
    val progress = ProgressRepository(app) // التقدم
    val games = GamesRepository(app) // الألعاب
    val archive = ArchiveRepository(app) // الأرشيف
    val lessons = LessonRepository(app) // الدروس
    val pool = PoolRepository(app) // المخزون
    val puzzles = PuzzleFactory(pool, scope) // مصنع الألغاز
    val recorder = Recorder(progress, games) // تسجيل النتائج
    val network = NetworkMonitor(app) // الاتصال
    val ads = AdsManager(app) // الإعلانات
    val billing = BillingManager(app, settings, scope) // الشراء
    val sound = SoundEngine() // الصوت
    val feedback = Feedback(sound) // الصوت والاهتزاز

    /** بدء الأعمال الخلفية الخفيفة. */
    fun start() { // البدء
        puzzles.refill() // ملء مخزون المستويات البطيئة
        puzzles.prefetchToday() // تجهيز لغز اليوم
        scope.launch { billing.connect() } // مزامنة الشراء
    }
}
