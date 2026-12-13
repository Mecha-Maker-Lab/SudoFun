// وحدة توليد Baseline Profile وقياس زمن الإقلاع (تعمل على جهاز أو محاكٍ فقط)
plugins {
    alias(libs.plugins.android.test) // وحدة اختبار Android
    alias(libs.plugins.baselineprofile) // إضافة التوليد
}
android {
    namespace = "com.mmlab.sudofun.baselineprofile" // الحزمة
    compileSdk {
        version = release(37) { minorApiLevel = 2 } // أحدث واجهة مستقرة
    }
    defaultConfig {
        minSdk = 28 // التوليد يحتاج Android 9 فأحدث
        targetSdk = 36 // الهدف
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" // المشغّل
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17 // توافق Java
        targetCompatibility = JavaVersion.VERSION_17 // توافق Java
    }
    targetProjectPath = ":app" // التطبيق المستهدف
}
baselineProfile {
    useConnectedDevices = true // نستخدم الجهاز أو المحاكي الموصول
}
dependencies {
    implementation(libs.androidx.junit) // JUnit
    implementation(libs.uiautomator) // التحكم بالواجهة
    implementation(libs.benchmark.macro) // Macrobenchmark
}
