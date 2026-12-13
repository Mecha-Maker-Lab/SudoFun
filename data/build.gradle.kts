// وحدة البيانات: الإعدادات والتقدم والألعاب المحفوظة (DataStore) والأرشيف المضمّن
plugins {
    alias(libs.plugins.android.library) // مكتبة Android
    alias(libs.plugins.kotlin.serialization) // JSON
}
android {
    namespace = "com.mmlab.sudofun.data" // حزمة الموارد لهذه الوحدة
    compileSdk {
        version = release(37) { minorApiLevel = 2 } // نترجم على أحدث واجهة Android مستقرة (37.2)
    }
    defaultConfig {
        minSdk = 24 // أقدم إصدار مدعوم: Android 7.0
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17 // توافق مصدر Java
        targetCompatibility = JavaVersion.VERSION_17 // توافق ناتج Java
        isCoreLibraryDesugaringEnabled = true // لاستخدام java.time على Android 7
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true // ليعمل Robolectric مع الموارد والأصول
    }
}
dependencies {
    coreLibraryDesugaring(libs.desugar) // مكتبة java.time للإصدارات القديمة
    api(project(":domain")) // نماذج المجال متاحة لمن يعتمد على البيانات
    implementation(libs.kotlinx.coroutines.android) // الروتينات على Android
    implementation(libs.kotlinx.serialization.json) // JSON
    api(libs.datastore.preferences) // الإعدادات
    api(libs.datastore.core) // ملفات JSON المكتوبة النوع (التقدم والألعاب)
    testImplementation(libs.junit) // اختبارات الوحدة
    testImplementation(libs.truth) // تأكيدات
    testImplementation(libs.robolectric) // بيئة Android على JVM
    testImplementation(libs.androidx.junit) // أدوات اختبار AndroidX
    testImplementation(libs.kotlinx.coroutines.test) // اختبار الروتينات
}
