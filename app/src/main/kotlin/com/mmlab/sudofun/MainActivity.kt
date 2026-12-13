package com.mmlab.sudofun // الحزمة الرئيسية

import android.os.Bundle // الحالة
import androidx.activity.compose.setContent // واجهة Compose
import androidx.activity.enableEdgeToEdge // من الحافة للحافة
import androidx.activity.viewModels // ViewModel
import androidx.appcompat.app.AppCompatActivity // يدعم تغيير اللغة داخل التطبيق
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen // شاشة البداية الرسمية
import androidx.lifecycle.viewmodel.initializer // مُنشئ
import androidx.lifecycle.viewmodel.viewModelFactory // المصنع
import com.google.android.play.core.appupdate.AppUpdateManagerFactory // التحديثات داخل التطبيق
import com.google.android.play.core.appupdate.AppUpdateOptions // خيارات التحديث
import com.google.android.play.core.install.InstallStateUpdatedListener // حالة التثبيت
import com.google.android.play.core.install.model.AppUpdateType // نوع التحديث
import com.google.android.play.core.install.model.InstallStatus // حالة التنزيل
import com.google.android.play.core.install.model.UpdateAvailability // التوفر
import com.mmlab.sudofun.ui.MainViewModel // ViewModel الرئيسي
import com.mmlab.sudofun.ui.SudoRoot // جذر الواجهة

/** النشاط الوحيد في التطبيق. */
class MainActivity : AppCompatActivity() {
    /** الحاوية المشتركة. */
    private val container get() = (application as SudoFunApp).container // الحاوية
    /** ViewModel الرئيسي. */
    private val vm: MainViewModel by viewModels { viewModelFactory { initializer { MainViewModel(container) } } } // المصنع
    /** مدير التحديثات. */
    private val updates by lazy { AppUpdateManagerFactory.create(this) } // إنشاء كسول
    /** مستمع اكتمال تنزيل التحديث المرن. */
    private val installListener = InstallStateUpdatedListener { s -> if (s.installStatus() == InstallStatus.DOWNLOADED) vm.updateReady { updates.completeUpdate() } } // عرض "إعادة التشغيل"

    override fun onCreate(savedInstanceState: Bundle?) { // الإنشاء
        installSplashScreen() // شاشة البداية الرسمية (نفس الخلفية، ثم الافتتاحية المتحركة)
        enableEdgeToEdge() // من الحافة للحافة
        super.onCreate(savedInstanceState) // الأصل
        container.ads.gatherConsent(this) // موافقة UMP ثم تهيئة الإعلانات
        checkUpdate() // التحديثات المرنة
        setContent { SudoRoot(vm, showSplash = savedInstanceState == null) } // الواجهة
    }

    /** يفحص وجود تحديث ويبدأ التحديث المرن. */
    private fun checkUpdate() { // الفحص
        updates.registerListener(installListener) // المستمع
        updates.appUpdateInfo.addOnSuccessListener { info -> // المعلومات
            if (info.installStatus() == InstallStatus.DOWNLOADED) vm.updateReady { updates.completeUpdate() } // نُزّل سابقًا
            else if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) runCatching { updates.startUpdateFlow(info, this, AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE)) } // مرن
        }
    }

    override fun onDestroy() { updates.unregisterListener(installListener); super.onDestroy() } // إزالة المستمع
}
