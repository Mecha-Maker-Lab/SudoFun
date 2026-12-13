package com.mmlab.sudofun.billing // حزمة الشراء

import android.app.Activity // النشاط (لنافذة الشراء)
import android.content.Context // السياق
import com.android.billingclient.api.AcknowledgePurchaseParams // إقرار الشراء
import com.android.billingclient.api.BillingClient // عميل الشراء
import com.android.billingclient.api.BillingClientStateListener // حالة الاتصال
import com.android.billingclient.api.BillingFlowParams // معاملات نافذة الشراء
import com.android.billingclient.api.BillingResult // نتيجة العملية
import com.android.billingclient.api.PendingPurchasesParams // دعم المشتريات المعلّقة
import com.android.billingclient.api.ProductDetails // تفاصيل المنتج (السعر من Play)
import com.android.billingclient.api.Purchase // الشراء
import com.android.billingclient.api.QueryProductDetailsParams // طلب التفاصيل
import com.android.billingclient.api.QueryPurchasesParams // طلب المشتريات
import com.android.billingclient.api.acknowledgePurchase // نسخة suspend
import com.android.billingclient.api.queryProductDetails // نسخة suspend
import com.android.billingclient.api.queryPurchasesAsync // نسخة suspend
import com.mmlab.sudofun.core.AppConfig // معرّف المنتج
import com.mmlab.sudofun.data.SettingsRepository // الإعدادات (آخر حالة شراء معروفة)
import kotlinx.coroutines.CoroutineScope // النطاق
import kotlinx.coroutines.flow.MutableStateFlow // حالة
import kotlinx.coroutines.flow.StateFlow // حالة للقراءة
import kotlinx.coroutines.launch // تشغيل روتين
import kotlin.coroutines.resume // استئناف
import kotlin.coroutines.suspendCoroutine // تحويل النداء إلى suspend

/** حالة الشراء للواجهة: الاتصال والسعر من Play وهل أُزيلت الإعلانات. */
data class BillingUiState(val connected: Boolean = false, val price: String? = null, val owned: Boolean = false, val pending: Boolean = false, val error: Boolean = false) // الحالة

/**
 * Play Billing لمنتج واحد غير قابل للاستهلاك: "إزالة الإعلانات" مع الاستعادة.
 * بلا خادم: نقرأ المشتريات من Play ونقرّ الجديد منها، ونخزّن آخر حالة للعمل دون اتصال.
 */
class BillingManager(context: Context, private val settings: SettingsRepository, private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(BillingUiState()) // الحالة الداخلية
    /** الحالة للواجهة. */
    val state: StateFlow<BillingUiState> = _state // للقراءة
    private var details: ProductDetails? = null // تفاصيل المنتج

    private val client = BillingClient.newBuilder(context.applicationContext) // العميل
        .setListener { result, _ -> if (result.responseCode == BillingClient.BillingResponseCode.OK) scope.launch { refresh() } } // بعد الشراء: إعادة القراءة
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()) // دعم الدفع المعلّق
        .enableAutoServiceReconnection() // إعادة الاتصال تلقائيًا
        .build() // البناء

    /** الاتصال ثم المزامنة وجلب السعر. */
    suspend fun connect() { // الاتصال
        if (!client.isReady) { // غير متصل
            val ok = suspendCoroutine { cont -> // انتظار النتيجة
                client.startConnection(object : BillingClientStateListener { // المستمع
                    override fun onBillingSetupFinished(result: BillingResult) { runCatching { cont.resume(result.responseCode == BillingClient.BillingResponseCode.OK) } } // انتهى الإعداد
                    override fun onBillingServiceDisconnected() { _state.value = _state.value.copy(connected = false) } // انقطع
                })
            }
            _state.value = _state.value.copy(connected = ok, error = !ok) // حفظ الحالة
            if (!ok) { applyCached(); return } // بلا اتصال: آخر حالة معروفة
        }
        refresh() // المزامنة
        loadPrice() // السعر
    }

    /** دون اتصال بـ Play نعتمد آخر حالة محفوظة. */
    private suspend fun applyCached() { _state.value = _state.value.copy(owned = settings.current().adsRemoved) } // من الذاكرة

    /** يقرأ المشتريات ويقرّ الجديد ويحدّث الحالة. */
    suspend fun refresh() { // المزامنة
        if (!client.isReady) { applyCached(); return } // غير متصل
        val r = client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) // المشتريات لمرة
        if (r.billingResult.responseCode != BillingClient.BillingResponseCode.OK) { applyCached(); return } // خطأ: الحالة المخزنة
        val mine = r.purchasesList.filter { AppConfig.PRODUCT_REMOVE_ADS in it.products } // شراؤنا فقط
        val owned = mine.any { it.purchaseState == Purchase.PurchaseState.PURCHASED } // مملوك
        val pending = mine.any { it.purchaseState == Purchase.PurchaseState.PENDING } // معلّق (لا يمنح الميزة بعد)
        mine.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }.forEach { p -> // غير المُقرّة
            client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) // الإقرار (وإلا تُسترد بعد 3 أيام)
        }
        settings.setAdsRemoved(owned) // تخزين للعمل دون اتصال
        _state.value = _state.value.copy(owned = owned, pending = pending) // التحديث
    }

    /** يجلب السعر المحلي من Play. */
    private suspend fun loadPrice() { // الجلب
        val q = QueryProductDetailsParams.newBuilder().setProductList(listOf(QueryProductDetailsParams.Product.newBuilder().setProductId(AppConfig.PRODUCT_REMOVE_ADS).setProductType(BillingClient.ProductType.INAPP).build())).build() // الطلب
        details = client.queryProductDetails(q).productDetailsList.orEmpty().firstOrNull() // التفاصيل
        _state.value = _state.value.copy(price = details?.oneTimePurchaseOfferDetails?.formattedPrice) // السعر
    }

    /** يفتح نافذة الشراء؛ يعيد false إن لم يكن المنتج متاحًا. */
    fun buy(activity: Activity): Boolean { // الشراء
        val d = details ?: return false // لا تفاصيل
        val p = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).build() // المنتج
        return client.launchBillingFlow(activity, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(p)).build()).responseCode == BillingClient.BillingResponseCode.OK // التشغيل
    }

    /** استعادة الشراء (إعادة القراءة من Play)، وتعيد هل هو مملوك. */
    suspend fun restore(): Boolean { connect(); return _state.value.owned } // الاستعادة
}
