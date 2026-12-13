package com.mmlab.sudofun.core // حزمة البنية الأساسية

/**
 * ثوابت قابلة للاستبدال في مكان واحد.
 * القيم التي تبدأ بـ PLACEHOLDER يجب استبدالها قبل النشر (انظر store/release_guide.md).
 */
object AppConfig {
    /** بريد التواصل (يُستبدل ببريدك الحقيقي). */
    const val CONTACT_EMAIL = "PLACEHOLDER_CONTACT_EMAIL@example.com" // عنصر نائب
    /** صفحة المطوّر Mecha Maker Lab على Google Play (يُستبدل بالمعرّف الحقيقي). */
    const val DEVELOPER_PAGE_URL = "https://play.google.com/store/apps/dev?id=PLACEHOLDER_DEVELOPER_ID" // عنصر نائب
    /** رابط سياسة الخصوصية على GitHub Pages. */
    const val PRIVACY_POLICY_URL = "https://mecha-maker-lab.github.io/privacy/sudofun/" // صفحة السياسة
    /** رابط التطبيق في المتجر (للمشاركة). */
    const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.mmlab.sudofun" // رابط المتجر
    /** معرّف منتج "إزالة الإعلانات" (شراء لمرة واحدة غير قابل للاستهلاك) في Play Console. */
    const val PRODUCT_REMOVE_ADS = "remove_ads" // المعرّف

    /**
     * معرّفات AdMob. أثناء التطوير: معرّفات Google التجريبية الرسمية.
     * قبل النشر: ضع معرّفاتك الحقيقية هنا وفي strings.xml (admob_app_id).
     */
    object Ads {
        const val BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741" // بانر متكيّف تجريبي
        const val REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917" // إعلان بمكافأة تجريبي
    }
}
