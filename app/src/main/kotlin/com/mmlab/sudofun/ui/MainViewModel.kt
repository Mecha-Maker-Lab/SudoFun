package com.mmlab.sudofun.ui // حزمة الواجهة

import android.app.Activity // النشاط
import androidx.lifecycle.ViewModel // ViewModel
import androidx.lifecycle.viewModelScope // نطاق ViewModel
import com.mmlab.sudofun.core.AppContainer // الحاوية
import com.mmlab.sudofun.data.Appearance // المظهر
import com.mmlab.sudofun.data.Settings // الإعدادات
import com.mmlab.sudofun.data.ThemeId // السمة
import kotlinx.coroutines.flow.MutableStateFlow // حالة
import kotlinx.coroutines.flow.SharingStarted // المشاركة
import kotlinx.coroutines.flow.StateFlow // حالة للقراءة
import kotlinx.coroutines.flow.combine // دمج التدفقات
import kotlinx.coroutines.flow.stateIn // تحويل إلى حالة
import kotlinx.coroutines.launch // تشغيل

/** كيف تُمنح مكافأة الإعلان: مجانًا (شراء أو الجلسة الأولى)، أو بإعلان، أو غير متاحة دون اتصال. */
enum class RewardMode { FREE, AD, OFFLINE } // الأوضاع

/** حالة الإعلانات للواجهة. */
data class AdState(val banner: Boolean = false, val reward: RewardMode = RewardMode.FREE, val adFree: Boolean = false) // الحالة

/** رسالة عابرة مع إجراء اختياري. */
data class UiMessage(val text: Int, val action: Int? = null, val onAction: (() -> Unit)? = null) // الرسالة

/** ViewModel الجذر: الإعدادات والإعلانات والشراء والرسائل المشتركة بين الشاشات. */
class MainViewModel(val c: AppContainer) : ViewModel() {
    /** الإعدادات (null حتى أول قراءة). */
    val settings: StateFlow<Settings?> = c.settings.settings.stateIn(viewModelScope, SharingStarted.Eagerly, null) // الحالة
    /** حالة الإعلانات: لا بانر في الجلسة الأولى، ولا بعد الشراء، ولا دون اتصال (ينطوي). */
    val ads: StateFlow<AdState> = combine(c.settings.settings, c.billing.state, c.network.online) { s, b, online -> // الدمج
        val adFree = s.adsRemoved || b.owned // اشترى إزالة الإعلانات
        val reward = when { adFree || !s.firstSessionDone -> RewardMode.FREE; online -> RewardMode.AD; else -> RewardMode.OFFLINE } // طريقة المكافأة
        AdState(banner = !adFree && s.firstSessionDone && online, reward = reward, adFree = adFree) // الحالة
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AdState()) // الحالة
    /** حالة الشراء. */
    val billing = c.billing.state // الشراء
    private val _message = MutableStateFlow<UiMessage?>(null) // الرسالة الحالية
    /** الرسالة الحالية للعرض. */
    val message: StateFlow<UiMessage?> = _message // للقراءة

    /** يعرض رسالة. */
    fun message(m: UiMessage) { _message.value = m } // العرض
    /** عُرضت الرسالة. */
    fun messageShown() { _message.value = null } // المسح
    /** تحديث جاهز للتثبيت. */
    fun updateReady(restart: () -> Unit) = message(UiMessage(com.mmlab.sudofun.R.string.update_ready, com.mmlab.sudofun.R.string.update_restart, restart)) // الرسالة

    /** المظهر. */
    fun setAppearance(v: Appearance) = viewModelScope.launch { c.settings.setAppearance(v) } // الحفظ
    /** السمة. */
    fun setTheme(v: ThemeId) = viewModelScope.launch { c.settings.setTheme(v) } // الحفظ
    /** تعديل إعداد منطقي. */
    fun toggle(block: suspend () -> Unit) = viewModelScope.launch { block() } // الحفظ
    /** أول ترحيب رُئي. */
    fun introSeen() = viewModelScope.launch { c.settings.setIntroSeen() } // الحفظ

    /**
     * يمنح مكافأة: فورًا إن كانت مجانية، أو بعد مشاهدة إعلان كامل.
     * @param onFail يُستدعى إن لم يكن الإعلان جاهزًا.
     */
    fun reward(activity: Activity?, onFail: (Int) -> Unit, onGranted: () -> Unit) { // المنح
        when (ads.value.reward) { // حسب الوضع
            RewardMode.FREE -> onGranted() // مجانًا ضمن الحدود نفسها
            RewardMode.OFFLINE -> onFail(com.mmlab.sudofun.R.string.ad_offline) // دون اتصال
            RewardMode.AD -> c.ads.loadRewarded { ok -> // تحميل الإعلان
                if (!ok || activity == null || !c.ads.showRewarded(activity) { onGranted() }) onFail(com.mmlab.sudofun.R.string.ad_not_ready) // لم يجهز
            }
        }
    }

    /** شراء إزالة الإعلانات. */
    fun buy(activity: Activity) { if (!c.billing.buy(activity)) message(UiMessage(com.mmlab.sudofun.R.string.settings_billing_error)) } // الشراء

    /** استعادة الشراء. */
    fun restore() = viewModelScope.launch { // الاستعادة
        val ok = c.billing.restore() // القراءة من Play
        message(UiMessage(if (ok) com.mmlab.sudofun.R.string.settings_restore_done else if (c.billing.state.value.error) com.mmlab.sudofun.R.string.settings_billing_error else com.mmlab.sudofun.R.string.settings_restore_none)) // النتيجة
    }

    /** مسح كل البيانات المحلية (الإحصاءات والألعاب واليومي والشارات). */
    fun clearData() = viewModelScope.launch { c.progress.clear(); c.games.clear(); c.settings.clearProgressFlags(); message(UiMessage(com.mmlab.sudofun.R.string.settings_cleared)) } // المسح

}
