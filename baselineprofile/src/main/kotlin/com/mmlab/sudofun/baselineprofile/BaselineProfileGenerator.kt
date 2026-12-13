package com.mmlab.sudofun.baselineprofile // الحزمة

import androidx.benchmark.macro.StartupMode // نمط الإقلاع
import androidx.benchmark.macro.StartupTimingMetric // مقياس الإقلاع
import androidx.benchmark.macro.junit4.BaselineProfileRule // قاعدة التوليد
import androidx.benchmark.macro.junit4.MacrobenchmarkRule // قاعدة القياس
import androidx.test.ext.junit.runners.AndroidJUnit4 // المشغّل
import androidx.test.uiautomator.By // البحث في الواجهة
import androidx.test.uiautomator.Until // الانتظار
import org.junit.Rule // القاعدة
import org.junit.Test // الاختبار
import org.junit.runner.RunWith // المشغّل

/**
 * يولّد Baseline Profile لمسار الإقلاع وفتح لعبة جديدة.
 * التشغيل: ./gradlew :app:generateReleaseBaselineProfile (يحتاج جهازًا أو محاكيًا موصولًا).
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule val rule = BaselineProfileRule() // القاعدة

    @Test fun generate() = rule.collect(packageName = "com.mmlab.sudofun") { // التوليد
        pressHome(); startActivityAndWait() // الإقلاع
        device.wait(Until.hasObject(By.res("play_classic")), 5_000) // انتظار الشاشة الرئيسية
        device.findObject(By.res("play_classic"))?.click() // بدء لعبة كلاسيكية
        device.wait(Until.hasObject(By.res("board")), 10_000) // انتظار اللوحة
    }
}

/** يقيس زمن الإقلاع البارد مع الملف. */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule val rule = MacrobenchmarkRule() // القاعدة

    @Test fun coldStartup() = rule.measureRepeated(packageName = "com.mmlab.sudofun", metrics = listOf(StartupTimingMetric()), iterations = 5, startupMode = StartupMode.COLD) { // القياس
        pressHome(); startActivityAndWait() // الإقلاع
    }
}
