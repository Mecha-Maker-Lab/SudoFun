package com.mmlab.sudofun // الحزمة الجذر

import android.app.Application // فئة التطبيق
import android.os.StrictMode // كشف العمليات البطيئة في نسخة التطوير
import androidx.lifecycle.DefaultLifecycleObserver // مراقب دورة الحياة
import androidx.lifecycle.LifecycleOwner // المالك
import androidx.lifecycle.ProcessLifecycleOwner // دورة حياة العملية كاملة
import com.mmlab.sudofun.core.AppContainer // حاوية الاعتماديات
import com.mmlab.sudofun.core.LocaleManager // اللغة
import kotlinx.coroutines.launch // تشغيل روتين

/** نقطة بداية العملية: تنشئ الحاوية وتعدّ الجلسات المكتملة (لا إعلانات ولا طلب تقييم في الأولى). */
class SudoFunApp : Application() {
    /** حاوية الاعتماديات الوحيدة. */
    lateinit var container: AppContainer // تُنشأ في onCreate
        private set // للقراءة فقط من الخارج

    override fun onCreate() { // عند بدء العملية
        super.onCreate() // الأساس
        if (BuildConfig.DEBUG) enableStrictMode() // StrictMode في التطوير فقط
        LocaleManager.ensureDefault(this) // العربية افتراضيًا عند أول تشغيل
        container = AppContainer(this) // إنشاء الحاوية
        container.start() // المخزون ولغز اليوم والشراء
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver { // مراقبة الخلفية
            override fun onStop(owner: LifecycleOwner) { container.scope.launch { container.settings.markSessionEnded() } } // انتهت جلسة كاملة
        })
    }

    /** يفعّل StrictMode لكشف القراءة من القرص على الخيط الرئيسي والتسربات. */
    private fun enableStrictMode() { // التفعيل
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build()) // الخيط الرئيسي
        StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectLeakedClosableObjects().detectActivityLeaks().penaltyLog().build()) // الآلة الافتراضية
    }

    /** تغيّر إعدادات النظام يعيد موارد التطبيق للغة الهاتف، فنعيد تطبيق لغة التطبيق. */
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) { // التغيّر
        super.onConfigurationChanged(newConfig) // الأساس
        LocaleManager.applyToApp(this) // إعادة التطبيق (قبل Android 13 فقط)
    }
}
