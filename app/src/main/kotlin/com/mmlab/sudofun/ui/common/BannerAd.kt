package com.mmlab.sudofun.ui.common // مكوّنات الواجهة المشتركة

import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.layout.fillMaxWidth // عرض كامل
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.remember // التذكر
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.platform.LocalDensity // الكثافة
import androidx.compose.ui.platform.LocalWindowInfo // حجم النافذة
import androidx.compose.ui.platform.LocalContext // السياق
import androidx.compose.ui.semantics.contentDescription // وصف
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.viewinterop.AndroidView // عرض Android داخل Compose
import com.google.android.gms.ads.AdListener // مستمع الإعلان
import com.google.android.gms.ads.AdSize // حجم الإعلان
import com.google.android.gms.ads.AdView // عرض البانر
import com.google.android.gms.ads.LoadAdError // خطأ التحميل
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.ads.AdsManager // الإعلانات
import com.mmlab.sudofun.core.AppConfig // المعرّفات
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات

/**
 * بانر متكيّف في أسفل شاشات القوائم مع مسافة أمان فوقه.
 * ينطوي تمامًا عند الفشل أو انقطاع الاتصال فلا يترك فراغًا.
 */
@Composable
fun BannerAd(visible: Boolean, ads: AdsManager, modifier: Modifier = Modifier) { // البانر
    var loaded by remember { mutableStateOf(false) } // هل حُمّل إعلان؟
    val ctx = LocalContext.current // السياق
    val widthDp = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp().value.toInt() } // عرض النافذة
    val label = stringResource(R.string.ad_label) // "إعلان"
    if (!visible) return // لا بانر
    Column(modifier.fillMaxWidth().semantics { contentDescription = label }) { // العمود
    if (loaded) Spacer(Modifier.height(Spacing.bannerGap)) // مسافة أمان فوق الإعلان بعد ظهوره فقط
    AndroidView( // عرض البانر
        modifier = Modifier.fillMaxWidth(), // العرض
        factory = { // الإنشاء مرة واحدة
            AdView(ctx).apply { // البانر
                adUnitId = AppConfig.Ads.BANNER_UNIT_ID // المعرّف
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, widthDp)) // حجم متكيّف
                adListener = object : AdListener() { // المستمع
                    override fun onAdLoaded() { loaded = true } // نجح
                    override fun onAdFailedToLoad(error: LoadAdError) { loaded = false } // فشل: ينطوي
                }
                loadAd(ads.request()) // طلب غير مخصص
            }
        },
        onRelease = { it.destroy() }, // التنظيف
    )
    }
}
