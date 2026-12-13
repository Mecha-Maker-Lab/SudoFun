package com.mmlab.sudofun.audio // حزمة الصوت

import android.os.Build // الإصدار
import android.view.HapticFeedbackConstants // ثوابت الاهتزاز
import android.view.View // العرض (الاهتزاز عبره لا يحتاج إذن VIBRATE)
import com.mmlab.sudofun.data.Settings // الإعدادات

/** يجمع الصوت والاهتزاز حسب تبديلي الإعدادات المنفصلين. */
class Feedback(private val sound: SoundEngine) {
    /** يشغّل الصوت ويهتز عند الحاجة. */
    fun on(sfx: Sfx, settings: Settings, view: View?) { // التشغيل
        if (settings.sound) sound.play(sfx, settings.theme) // الصوت
        if (!settings.haptics || view == null) return // الاهتزاز معطّل
        val c = when (sfx) { // نوع الاهتزاز
            Sfx.ERROR, Sfx.FAIL -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS // خطأ
            Sfx.WIN -> if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS // فوز
            else -> return // لا اهتزاز للنقرات العادية
        }
        view.performHapticFeedback(c) // التنفيذ
    }
}
