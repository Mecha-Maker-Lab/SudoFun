package com.mmlab.sudofun.ads // حزمة الإعلانات

import android.app.Activity // النشاط
import android.content.Context // السياق
import androidx.core.os.bundleOf // حزمة القيم
import com.google.ads.mediation.admob.AdMobAdapter // لإضافة npa
import com.google.android.gms.ads.AdRequest // طلب الإعلان
import com.google.android.gms.ads.LoadAdError // خطأ التحميل
import com.google.android.gms.ads.MobileAds // تهيئة الإعلانات
import com.google.android.gms.ads.RequestConfiguration // إعدادات الطلب
import com.google.android.gms.ads.rewarded.RewardedAd // الإعلان بمكافأة
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback // نداء التحميل
import com.google.android.ump.ConsentDebugSettings // إعدادات تصحيح الموافقة
import com.google.android.ump.ConsentInformation // معلومات الموافقة
import com.google.android.ump.ConsentRequestParameters // معاملات الطلب
import com.google.android.ump.UserMessagingPlatform // منصة الموافقة
import com.mmlab.sudofun.core.AppConfig // المعرّفات
import kotlinx.coroutines.flow.MutableStateFlow // حالة
import kotlinx.coroutines.flow.StateFlow // حالة للقراءة
import java.util.concurrent.atomic.AtomicBoolean // علم آمن للخيوط

/**
 * AdMob بإعدادات العائلة: موجّه للأطفال (TFCD) وتحت سن الموافقة (TFUA)، أقصى تصنيف G، غير مخصص.
 * تُطلب الموافقة عبر UMP أولًا، ولا يُهيأ SDK إلا إن سمحت الموافقة.
 */
class AdsManager(private val context: Context) {
    private val initialized = AtomicBoolean(false) // هل هُيئ SDK؟
    private val _ready = MutableStateFlow(false) // هل يمكن طلب الإعلانات؟
    /** جاهزية الإعلانات. */
    val ready: StateFlow<Boolean> = _ready // للقراءة
    private var rewarded: RewardedAd? = null // إعلان المكافأة المحمّل
    private val _privacyRequired = MutableStateFlow(false) // هل يلزم زر خيارات الخصوصية (حسب منطقة المستخدم)
    val privacyRequired: StateFlow<Boolean> = _privacyRequired // للقراءة في الإعدادات

    /** طلب إعلان غير مخصص. */
    fun request(): AdRequest = AdRequest.Builder().addNetworkExtrasBundle(AdMobAdapter::class.java, bundleOf("npa" to "1")).build() // npa=1

    /** يجمع الموافقة ثم يهيئ SDK (يُستدعى من النشاط الرئيسي). */
    fun gatherConsent(activity: Activity) { // الموافقة
        val info: ConsentInformation = UserMessagingPlatform.getConsentInformation(activity) // المعلومات
        val params = ConsentRequestParameters.Builder().setTagForUnderAgeOfConsent(true) // تحت سن الموافقة
            .apply { if (com.mmlab.sudofun.BuildConfig.DEBUG) setConsentDebugSettings(ConsentDebugSettings.Builder(activity).build()) } // بلا جغرافيا مصطنعة
            .build() // البناء
        info.requestConsentInfoUpdate(activity, params, { // تحديث المعلومات
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { // النموذج عند الحاجة
                _privacyRequired.value = info.privacyOptionsRequirementStatus == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED // إظهار زر التغيير لاحقًا
                if (info.canRequestAds()) init() // التهيئة
            }
        }, { if (info.canRequestAds()) init() }) // عند الخطأ: نستخدم الحالة السابقة
        if (info.canRequestAds()) init() // موافقة سابقة
    }

    /** يعرض نموذج خيارات الخصوصية لتغيير الموافقة لاحقًا. */
    fun showPrivacyOptions(activity: Activity) = UserMessagingPlatform.showPrivacyOptionsForm(activity) { } // النموذج

    /** تهيئة SDK مرة واحدة بإعدادات العائلة. */
    private fun init() { // التهيئة
        if (!initialized.compareAndSet(false, true)) return // مرة واحدة
        MobileAds.setRequestConfiguration( // إعدادات كل الطلبات
            RequestConfiguration.Builder() // المنشئ
                .setTagForChildDirectedTreatment(RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE) // موجّه للأطفال
                .setTagForUnderAgeOfConsent(RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE) // تحت سن الموافقة
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G) // تصنيف G فقط
                .build(), // البناء
        )
        Thread { MobileAds.initialize(context) { _ready.value = true } }.start() // التهيئة خارج الخيط الرئيسي
    }

    /** يحمّل إعلانًا بمكافأة مسبقًا. */
    fun loadRewarded(onResult: (Boolean) -> Unit) { // التحميل
        if (!_ready.value) { onResult(false); return } // غير جاهز
        RewardedAd.load(context, AppConfig.Ads.REWARDED_UNIT_ID, request(), object : RewardedAdLoadCallback() { // التحميل
            override fun onAdLoaded(ad: RewardedAd) { rewarded = ad; onResult(true) } // نجح
            override fun onAdFailedToLoad(error: LoadAdError) { rewarded = null; onResult(false) } // فشل
        })
    }

    /** يعرض الإعلان بمكافأة؛ onReward يُستدعى فقط إن أكمل المستخدم المشاهدة. */
    fun showRewarded(activity: Activity, onReward: () -> Unit): Boolean { // العرض
        val ad = rewarded ?: return false // غير محمّل
        rewarded = null // يُستخدم مرة واحدة
        ad.show(activity) { onReward() } // العرض
        return true // عُرض
    }
}
