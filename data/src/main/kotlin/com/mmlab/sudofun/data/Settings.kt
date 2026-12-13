package com.mmlab.sudofun.data // حزمة البيانات

import android.content.Context // السياق
import androidx.datastore.core.DataStore // المخزن
import androidx.datastore.preferences.core.Preferences // التفضيلات
import androidx.datastore.preferences.core.booleanPreferencesKey // مفتاح منطقي
import androidx.datastore.preferences.core.edit // التحرير
import androidx.datastore.preferences.core.intPreferencesKey // مفتاح رقمي
import androidx.datastore.preferences.core.stringPreferencesKey // مفتاح نصي
import androidx.datastore.preferences.preferencesDataStore // إنشاء المخزن
import com.mmlab.sudofun.domain.game.Rules // قواعد اللعب
import kotlinx.coroutines.flow.Flow // تدفق
import kotlinx.coroutines.flow.first // أول قيمة
import kotlinx.coroutines.flow.map // التحويل

/** المظهر: يتبع النظام أو فاتح أو داكن. */
enum class Appearance { SYSTEM, LIGHT, DARK } // الخيارات

/** السمات البصرية الأربع (كلها مجانية). */
enum class ThemeId { TRADITIONAL, JAPANESE, CHINESE, ARABIC } // تقليدي، ياباني، صيني، عربي

/** كل الإعدادات في كائن واحد. */
data class Settings(
    val appearance: Appearance = Appearance.SYSTEM, // المظهر
    val theme: ThemeId = ThemeId.TRADITIONAL, // السمة
    val numberFirst: Boolean = false, // الإدخال: الرقم أولًا
    val mistakeLimit: Boolean = true, // حد الأخطاء الثلاثة
    val instantCheck: Boolean = true, // الفحص الفوري
    val showTimer: Boolean = true, // إظهار المؤقت
    val sound: Boolean = true, // الصوت
    val haptics: Boolean = true, // الاهتزاز
    val kidsPictures: Boolean = true, // صور بدل الأرقام للأطفال
    val sessions: Int = 0, // عدد الجلسات المكتملة (لا إعلانات ولا طلب تقييم في الأولى)
    val adsRemoved: Boolean = false, // آخر حالة معروفة لشراء إزالة الإعلانات
    val introSeen: Boolean = false, // هل رأى ترحيب الروبوت أول مرة؟
) {
    /** قواعد اللعب من الإعدادات. */
    val rules: Rules get() = Rules(mistakeLimit, instantCheck) // التحويل
    /** هل انتهت الجلسة الأولى الكاملة؟ */
    val firstSessionDone: Boolean get() = sessions >= 1 // الفحص
}

/** امتداد المخزن على السياق (نسخة واحدة لكل عملية). */
private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore("settings") // المخزن

/** مستودع الإعدادات. */
class SettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsStore // المخزن
    private object K { // المفاتيح
        val appearance = stringPreferencesKey("appearance"); val theme = stringPreferencesKey("theme") // المظهر والسمة
        val numberFirst = booleanPreferencesKey("number_first"); val mistakeLimit = booleanPreferencesKey("mistake_limit") // الإدخال والأخطاء
        val instantCheck = booleanPreferencesKey("instant_check"); val showTimer = booleanPreferencesKey("show_timer") // الفحص والمؤقت
        val sound = booleanPreferencesKey("sound"); val haptics = booleanPreferencesKey("haptics") // الصوت والاهتزاز
        val kidsPictures = booleanPreferencesKey("kids_pictures"); val sessions = intPreferencesKey("sessions") // الصور والجلسات
        val adsRemoved = booleanPreferencesKey("ads_removed"); val introSeen = booleanPreferencesKey("intro_seen") // الإعلانات والترحيب
    }

    /** تدفق الإعدادات. */
    val settings: Flow<Settings> = store.data.map { p -> // التحويل
        Settings(
            appearance = p[K.appearance]?.let { runCatching { Appearance.valueOf(it) }.getOrNull() } ?: Appearance.SYSTEM, // المظهر
            theme = p[K.theme]?.let { runCatching { ThemeId.valueOf(it) }.getOrNull() } ?: ThemeId.TRADITIONAL, // السمة
            numberFirst = p[K.numberFirst] ?: false, mistakeLimit = p[K.mistakeLimit] ?: true, // الإدخال والأخطاء
            instantCheck = p[K.instantCheck] ?: true, showTimer = p[K.showTimer] ?: true, // الفحص والمؤقت
            sound = p[K.sound] ?: true, haptics = p[K.haptics] ?: true, kidsPictures = p[K.kidsPictures] ?: true, // الصوت والاهتزاز والصور
            sessions = p[K.sessions] ?: 0, adsRemoved = p[K.adsRemoved] ?: false, introSeen = p[K.introSeen] ?: false, // البقية
        )
    }

    /** القيمة الحالية. */
    suspend fun current(): Settings = settings.first() // أول قيمة

    suspend fun setAppearance(v: Appearance) = store.edit { it[K.appearance] = v.name } // المظهر
    suspend fun setTheme(v: ThemeId) = store.edit { it[K.theme] = v.name } // السمة
    suspend fun setNumberFirst(v: Boolean) = store.edit { it[K.numberFirst] = v } // الإدخال
    suspend fun setMistakeLimit(v: Boolean) = store.edit { it[K.mistakeLimit] = v } // حد الأخطاء
    suspend fun setInstantCheck(v: Boolean) = store.edit { it[K.instantCheck] = v } // الفحص
    suspend fun setShowTimer(v: Boolean) = store.edit { it[K.showTimer] = v } // المؤقت
    suspend fun setSound(v: Boolean) = store.edit { it[K.sound] = v } // الصوت
    suspend fun setHaptics(v: Boolean) = store.edit { it[K.haptics] = v } // الاهتزاز
    suspend fun setKidsPictures(v: Boolean) = store.edit { it[K.kidsPictures] = v } // الصور
    suspend fun setAdsRemoved(v: Boolean) = store.edit { it[K.adsRemoved] = v } // حالة الشراء
    suspend fun setIntroSeen() = store.edit { it[K.introSeen] = true } // الترحيب
    /** تُستدعى عند ذهاب التطبيق للخلفية: انتهت جلسة. */
    suspend fun markSessionEnded() = store.edit { it[K.sessions] = (it[K.sessions] ?: 0) + 1 } // العد

    /** يمسح بيانات التقدم المحفوظة في الإعدادات دون حالة الشراء واللغة والتفضيلات. */
    suspend fun clearProgressFlags() = store.edit { it.remove(K.introSeen) } // إعادة الترحيب
}
