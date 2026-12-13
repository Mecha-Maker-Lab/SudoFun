// إعدادات المشروع: من أين تُحمَّل الإضافات والمكتبات، وما الوحدات المضمَّنة
pluginManagement {
    // مستودعات إضافات Gradle
    repositories {
        google() // مستودع Google (AGP ومكتبات AndroidX)
        mavenCentral() // مستودع Maven المركزي
        gradlePluginPortal() // بوابة إضافات Gradle
    }
}
dependencyResolutionManagement {
    // نمنع الوحدات من تعريف مستودعات خاصة بها
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    // مستودعات المكتبات المشتركة لكل الوحدات
    repositories {
        google() // مكتبات Google وAndroidX
        mavenCentral() // بقية المكتبات
    }
}
// اسم المشروع الجذري
rootProject.name = "SudoFun"
// التطبيق نفسه
include(":app")
// منطق المجال (Kotlin خالص بلا Android): المحلّل والمولّد ومقيّم الصعوبة
include(":domain")
// طبقة البيانات (DataStore والأرشيف المضمّن)
include(":data")
// نظام التصميم لعائلة MMLab مع السمات الأربع
include(":designsystem")
// وحدة توليد Baseline Profile وقياس الأداء
include(":baselineprofile")
