// ملف البناء الجذري: نعلن الإضافات هنا دون تطبيقها، وتطبّقها كل وحدة حسب حاجتها
plugins {
    alias(libs.plugins.android.application) apply false // إضافة تطبيق Android
    alias(libs.plugins.android.library) apply false // إضافة مكتبة Android
    alias(libs.plugins.android.test) apply false // إضافة وحدة اختبار Android
    alias(libs.plugins.kotlin.jvm) apply false // Kotlin لوحدة JVM خالصة
    alias(libs.plugins.kotlin.compose) apply false // مُترجم Compose
    alias(libs.plugins.kotlin.serialization) apply false // تحويل JSON
    alias(libs.plugins.baselineprofile) apply false // Baseline Profile
    alias(libs.plugins.kover) apply false // قياس تغطية الاختبارات
    alias(libs.plugins.roborazzi) apply false // لقطات الشاشة في الاختبارات
}
