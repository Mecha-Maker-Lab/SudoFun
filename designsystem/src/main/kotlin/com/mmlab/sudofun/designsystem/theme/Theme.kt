package com.mmlab.sudofun.designsystem.theme // حزمة رموز التصميم

import android.provider.Settings // إعدادات النظام
import androidx.compose.foundation.isSystemInDarkTheme // سمة النظام
import androidx.compose.material3.MaterialTheme // سمة Material
import androidx.compose.material3.darkColorScheme // مخطط داكن
import androidx.compose.material3.lightColorScheme // مخطط فاتح
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // توفير القيم للشجرة
import androidx.compose.runtime.remember // التذكر
import androidx.compose.ui.platform.LocalContext // السياق

/** يقرأ إعداد "إزالة الحركة" من النظام (مقياس مدة الحركة = 0). */
@Composable
fun systemReducedMotion(): Boolean { // القراءة
    val ctx = LocalContext.current // السياق
    return remember { Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f } // صفر = بلا حركة
}

/**
 * سمة SudoFun: ألوان ثابتة للعلامة (بلا Material You)، وبلا ظلال (الارتفاع صفر في كل المكوّنات).
 * @param theme السمة البصرية. @param darkTheme داكنة أم فاتحة. @param reducedMotion هل الحركة متوقفة.
 */
@Composable
fun SudoFunTheme(theme: SudoTheme = SudoTheme.TRADITIONAL, darkTheme: Boolean = isSystemInDarkTheme(), reducedMotion: Boolean = systemReducedMotion(), content: @Composable () -> Unit) { // السمة
    val c = sudoColors(theme, darkTheme) // الألوان
    val base = if (darkTheme) darkColorScheme() else lightColorScheme() // الأساس
    val scheme = base.copy( // مخطط Material من ألوان العلامة
        primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft, onPrimaryContainer = c.ink, // الأساسي
        secondary = c.accent, onSecondary = c.onAccent, secondaryContainer = c.accentSoft, onSecondaryContainer = c.ink, // الثانوي
        tertiary = c.info, onTertiary = c.background, background = c.background, onBackground = c.ink, // الخلفية
        surface = c.background, onSurface = c.ink, surfaceVariant = c.surface, onSurfaceVariant = c.inkMuted, // الأسطح
        surfaceContainerLowest = c.surface, surfaceContainerLow = c.surface, surfaceContainer = c.surface, surfaceContainerHigh = c.surface, surfaceContainerHighest = c.surface, // حاويات بلا تدرج ظلي
        surfaceTint = c.background, outline = c.border, outlineVariant = c.border, error = c.error, onError = c.background, inverseSurface = c.ink, inverseOnSurface = c.background, inversePrimary = c.accent, // البقية
    )
    CompositionLocalProvider(LocalSudoColors provides c, LocalReducedMotion provides reducedMotion) { // توفير الألوان وحالة الحركة
        MaterialTheme(colorScheme = scheme, typography = SudoTypography, shapes = SudoShapes, content = content) // سمة Material
    }
}

/** اختصار للوصول إلى ألوان SudoFun. */
object Sudo {
    val colors: SudoColors @Composable get() = LocalSudoColors.current // الألوان الحالية
    val reducedMotion: Boolean @Composable get() = LocalReducedMotion.current // حالة الحركة
}
