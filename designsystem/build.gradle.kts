// وحدة نظام التصميم: رموز الألوان والخطوط والمسافات والحركة ومكوّنات عائلة MMLab
plugins {
    alias(libs.plugins.android.library) // مكتبة Android
    alias(libs.plugins.kotlin.compose) // مُترجم Compose
}
android {
    namespace = "com.mmlab.sudofun.designsystem" // حزمة الموارد
    compileSdk {
        version = release(37) { minorApiLevel = 2 } // أحدث واجهة مستقرة (37.2)
    }
    defaultConfig {
        minSdk = 24 // أقدم إصدار مدعوم
    }
    buildFeatures {
        compose = true // تفعيل Compose
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17 // توافق Java
        targetCompatibility = JavaVersion.VERSION_17 // توافق Java
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true // للوصول إلى الموارد في الاختبار
    }
}
dependencies {
    api(platform(libs.compose.bom)) // قائمة إصدارات Compose الموحّدة
    api(libs.compose.ui) // أساس Compose
    api(libs.compose.foundation) // المكوّنات الأساسية
    api(libs.compose.animation) // الحركة
    api(libs.compose.material3) // Material 3
    api(libs.compose.ui.tooling.preview) // المعاينات
    debugImplementation(libs.compose.ui.tooling) // أدوات المعاينة في نسخة التطوير
    testImplementation(libs.junit) // اختبارات
    testImplementation(libs.truth) // تأكيدات
    testImplementation(libs.robolectric) // بيئة Android على JVM
    testImplementation(libs.compose.ui.test.junit4) // اختبارات واجهة Compose
    debugImplementation(libs.compose.ui.test.manifest) // ملف manifest للاختبار
}
