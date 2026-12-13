// وحدة التطبيق: النشاط الوحيد والشاشات والتكامل مع النظام (الإعلانات والشراء والصوت)
plugins {
    alias(libs.plugins.android.application) // تطبيق Android
    alias(libs.plugins.kotlin.compose) // مُترجم Compose
    alias(libs.plugins.kotlin.serialization) // لمسارات التنقل الآمنة النوع
    alias(libs.plugins.roborazzi) // لقطات الشاشة في الاختبارات
    alias(libs.plugins.kover) // التغطية
    alias(libs.plugins.baselineprofile) // استهلاك Baseline Profile
}

android {
    namespace = "com.mmlab.sudofun" // حزمة الموارد
    compileSdk {
        version = release(37) { minorApiLevel = 2 } // نترجم على أحدث واجهة مستقرة (37.2)
    }

    defaultConfig {
        applicationId = "com.mmlab.sudofun" // معرّف التطبيق في المتجر (لا يتغير أبدًا)
        minSdk = 24 // Android 7.0
        targetSdk = 36 // متطلب Google Play الحالي
        versionCode = 1 // رقم الإصدار الداخلي
        versionName = "1.0.0" // رقم الإصدار الظاهر
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner" // مشغّل الاختبارات
    }

    // التوقيع: القيم من متغيرات البيئة فقط (تُحمَّل من ملف .env غير المرفوع)
    signingConfigs {
        create("release") {
            val path = System.getenv("SUDOFUN_KEYSTORE_PATH") // مسار ملف المفاتيح
            if (path != null) { // فقط إن وُجدت القيم
                storeFile = file(path) // الملف
                storePassword = System.getenv("SUDOFUN_KEYSTORE_PASSWORD") // كلمة مرور الملف
                keyAlias = System.getenv("SUDOFUN_KEY_ALIAS") ?: "upload" // اسم المفتاح
                keyPassword = System.getenv("SUDOFUN_KEY_PASSWORD") ?: System.getenv("SUDOFUN_KEYSTORE_PASSWORD") // كلمة مرور المفتاح
                storeType = "PKCS12" // نوع الملف
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true // تصغير الشيفرة بـ R8
            isShrinkResources = true // حذف الموارد غير المستخدمة
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") // قواعد R8
            if (System.getenv("SUDOFUN_KEYSTORE_PATH") != null) signingConfig = signingConfigs.getByName("release") // التوقيع عند توفر المفتاح
        }
        debug {
            applicationIdSuffix = ".debug" // تثبيت نسخة التطوير بجانب الإصدار
            versionNameSuffix = "-debug" // لاحقة الاسم
        }
    }

    buildFeatures {
        compose = true // Compose
        buildConfig = true // لقراءة رقم الإصدار في الإعدادات
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17 // توافق Java
        targetCompatibility = JavaVersion.VERSION_17 // توافق Java
        isCoreLibraryDesugaringEnabled = true // java.time على Android 7
    }

    // الحزمة: لا تقسيم حسب اللغة حتى يتوفر العربي والإنجليزي دائمًا لمبدّل اللغة
    androidResources {
        localeFilters += listOf("ar", "en") // التطبيق بلغتين فقط: نحذف ترجمات المكتبات الأخرى
    }

    bundle {
        language { enableSplit = false } // كل اللغات في كل جهاز
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true // Robolectric مع الموارد
        unitTests.all { it.maxHeapSize = "3g" } // ذاكرة كافية للقطات الشاشة
    }

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/LICENSE*") // ملفات ترخيص مكررة
        jniLibs.useLegacyPackaging = false // مكتبات أصلية غير مضغوطة ومحاذاة 16KB
    }

    lint {
        abortOnError = true // أي خطأ يوقف البناء
        warningsAsErrors = false // التحذيرات تُراجع ولا توقف
        checkReleaseBuilds = true // فحص نسخة الإصدار
    }
}

dependencies {
    implementation(project(":domain")) // المجال
    implementation(project(":data")) // البيانات
    implementation(project(":designsystem")) // نظام التصميم
    coreLibraryDesugaring(libs.desugar) // java.time
    implementation(platform(libs.compose.bom)) // إصدارات Compose الموحّدة
    testImplementation(platform(libs.compose.bom)) // للاختبارات
    androidTestImplementation(platform(libs.compose.bom)) // لاختبارات الجهاز
    implementation(libs.core.ktx) // أدوات Android الأساسية
    implementation(libs.appcompat) // لمبدّل اللغة داخل التطبيق
    implementation(libs.activity.compose) // النشاط مع Compose
    implementation(libs.lifecycle.runtime.compose) // جمع التدفقات بأمان
    implementation(libs.lifecycle.viewmodel.compose) // ViewModel في Compose
    implementation(libs.lifecycle.viewmodel.savedstate) // SavedStateHandle
    implementation(libs.lifecycle.process) // معرفة بداية ونهاية الجلسة
    implementation(libs.navigation.compose) // التنقل
    implementation(libs.kotlinx.serialization.json) // JSON
    implementation(libs.kotlinx.coroutines.android) // الروتينات
    implementation(libs.compose.material3.adaptive) // تخطيط متكيّف للشاشات الكبيرة
    implementation(libs.compose.material3.window) // فئات حجم النافذة
    implementation(libs.splashscreen) // واجهة شاشة البداية الرسمية
    implementation(libs.play.ads) // AdMob
    implementation(libs.ump) // موافقة المستخدم
    implementation(libs.billing) // Play Billing
    implementation(libs.play.review) // تقييم داخل التطبيق
    implementation(libs.play.appupdate) // تحديثات داخل التطبيق
    implementation(libs.profileinstaller) // تثبيت Baseline Profile
    baselineProfile(project(":baselineprofile")) // وحدة توليد الملف
    debugImplementation(libs.leakcanary) // كشف تسرب الذاكرة (نسخة التطوير فقط)
    debugImplementation(libs.compose.ui.tooling) // أدوات المعاينة
    debugImplementation(libs.compose.ui.test.manifest) // للاختبارات
    testImplementation(libs.junit) // اختبارات
    testImplementation(libs.truth) // تأكيدات
    testImplementation(libs.robolectric) // بيئة Android على JVM
    testImplementation(libs.roborazzi) // لقطات الشاشة
    testImplementation(libs.roborazzi.compose) // لقطات Compose
    testImplementation(libs.roborazzi.junit) // قاعدة JUnit للقطات
    testImplementation(libs.roborazzi.atf) // فحوص الوصول الآلية مع اللقطات
    testImplementation(libs.atf) // إطار فحص الوصول
    testImplementation(libs.compose.ui.test.junit4) // اختبارات Compose
    testImplementation(libs.androidx.junit) // AndroidX JUnit
    testImplementation(libs.kotlinx.coroutines.test) // الروتينات
    androidTestImplementation(libs.androidx.junit) // اختبارات الجهاز
    androidTestImplementation(libs.espresso.core) // Espresso
    androidTestImplementation(libs.compose.ui.test.junit4) // Compose على الجهاز
}
