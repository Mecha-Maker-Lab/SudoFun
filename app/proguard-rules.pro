# قواعد R8 لـ SudoFun

# حذف كل استدعاءات android.util.Log من نسخة الإصدار
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
}

# مسارات التنقل وكائنات JSON (kotlinx.serialization)
-keepattributes *Annotation*, InnerClasses
-keepclassmembers @kotlinx.serialization.Serializable class com.mmlab.sudofun.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.mmlab.sudofun.**$$serializer { *; }


# قاعدة WorkManager (تجلبه مكتبة الإعلانات) تنشئ WorkDatabase_Impl بالانعكاس؛ قاعدة Room 2.2.5 القديمة لا تحفظ المُنشئ فينهار التطبيق عند الإقلاع
-keep class * extends androidx.room.RoomDatabase { <init>(); }
