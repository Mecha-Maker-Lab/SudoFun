// وحدة المجال: Kotlin خالص بلا أي اعتماد على Android (المحلّل، المولّد، مقيّم الصعوبة، قواعد اللعب)
plugins {
    alias(libs.plugins.kotlin.jvm) // Kotlin لـ JVM
    alias(libs.plugins.kotlin.serialization) // لتحويل الحالة المحفوظة إلى JSON
    alias(libs.plugins.kover) // قياس التغطية
}
kotlin {
    jvmToolchain(21) // نستخدم Java 21 للبناء
}
dependencies {
    implementation(libs.kotlinx.serialization.json) // JSON
    testImplementation(libs.junit) // اختبارات الوحدة
    testImplementation(libs.truth) // تأكيدات مقروءة
}
kover {
    reports {
        filters {
            excludes {
                classes("com.mmlab.sudofun.domain.tools.*") // أدوات توليد الأرشيف تعمل وقت التطوير فقط
            }
        }
        verify {
            rule {
                // يفشل البناء إذا قلّت تغطية منطق المجال عن 80%
                minBound(80)
            }
        }
    }
}
// مهمة توليد الأرشيف والدروس (تُشغَّل يدويًا وقت التطوير، والنتيجة ملفات مضمّنة في التطبيق)
tasks.register<JavaExec>("generateAssets") {
    group = "sudofun" // مجموعة المهام
    description = "يولّد أرشيف 600 لغز والدروس ومخزون الألغاز الصعبة" // الوصف
    classpath = sourceSets["main"].runtimeClasspath // مسار الصفوف
    mainClass.set("com.mmlab.sudofun.domain.tools.AssetGeneratorKt") // الدالة الرئيسية
    args(rootProject.file("data/src/main/assets").absolutePath) // مجلد الإخراج
    maxHeapSize = "2g" // ذاكرة كافية
}
// قياس سرعة التوليد (وقت التطوير فقط)
tasks.register<JavaExec>("bench") {
    classpath = sourceSets["main"].runtimeClasspath // مسار الصفوف
    mainClass.set("com.mmlab.sudofun.domain.tools.BenchKt") // الدالة
}
// إكمال الدروس الناقصة من ألغاز الأرشيف (وقت التطوير فقط)
tasks.register<JavaExec>("completeLessons") {
    group = "sudofun" // مجموعة المهام
    classpath = sourceSets["main"].runtimeClasspath // مسار الصفوف
    mainClass.set("com.mmlab.sudofun.domain.tools.LessonToolKt") // الدالة
    args(rootProject.file("data/src/main/assets").absolutePath) // مجلد الأصول
    maxHeapSize = "2g" // ذاكرة كافية
}
