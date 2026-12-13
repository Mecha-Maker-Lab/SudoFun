package com.mmlab.sudofun.ui.common // مكوّنات الواجهة المشتركة

import android.content.Intent // النية
import androidx.compose.runtime.staticCompositionLocalOf // قيمة سياقية
import com.mmlab.sudofun.core.Formats // التنسيق

/** التنسيق المحلي الحالي. */
val LocalFormats = staticCompositionLocalOf<Formats> { error("Formats not provided") } // بلا قيمة افتراضية

/** يمر كل إجراء خارجي أو شراء عبر بوابة الوالدين. */
fun interface ParentalGate { fun guard(action: () -> Unit) } // البوابة

/** البوابة الحالية. */
val LocalGate = staticCompositionLocalOf { ParentalGate { it() } } // افتراضيًا بلا بوابة (للمعاينات فقط)

/** يفتح نية خارجية بعد البوابة. */
fun interface ExternalLauncher { fun open(intent: Intent) } // الفاتح

/** الفاتح الحالي. */
val LocalExternal = staticCompositionLocalOf { ExternalLauncher { } } // افتراضيًا لا شيء
