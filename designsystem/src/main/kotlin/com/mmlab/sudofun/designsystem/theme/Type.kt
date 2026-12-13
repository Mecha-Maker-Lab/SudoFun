package com.mmlab.sudofun.designsystem.theme // حزمة رموز التصميم

import androidx.compose.material3.Typography // مقياس الخطوط في Material 3
import androidx.compose.ui.text.TextStyle // نمط النص
import androidx.compose.ui.text.font.Font // خط
import androidx.compose.ui.text.font.FontFamily // عائلة خطوط
import androidx.compose.ui.text.font.FontWeight // الوزن
import androidx.compose.ui.unit.em // وحدة نسبية
import androidx.compose.ui.unit.sp // وحدة الخط
import com.mmlab.sudofun.designsystem.R // موارد الوحدة

/** IBM Plex Sans Arabic لكل اللغتين (رخصة OFL). */
val PlexArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal), // 400 للنص
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium), // 500
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold), // 600 للأزرار
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold), // 700 للعناوين
)

/** يبني نمطًا بارتفاع سطر أطول قليلًا يناسب العربية. */
private fun style(size: Int, weight: FontWeight, line: Float = 1.45f) = TextStyle( // بناء النمط
    fontFamily = PlexArabic, fontWeight = weight, fontSize = size.sp, lineHeight = (size * line).sp, letterSpacing = 0.em, // الخط والحجم والارتفاع
)

/** مقياس Material 3: عناوين 700، أزرار 600، نص 400. */
val SudoTypography = Typography(
    displayLarge = style(52, FontWeight.Bold, 1.2f), displayMedium = style(42, FontWeight.Bold, 1.2f), displaySmall = style(34, FontWeight.Bold, 1.25f), // العرض
    headlineLarge = style(30, FontWeight.Bold, 1.3f), headlineMedium = style(26, FontWeight.Bold, 1.3f), headlineSmall = style(22, FontWeight.Bold, 1.35f), // العناوين الكبيرة
    titleLarge = style(20, FontWeight.Bold, 1.4f), titleMedium = style(16, FontWeight.Bold), titleSmall = style(14, FontWeight.Bold), // العناوين
    bodyLarge = style(16, FontWeight.Normal, 1.55f), bodyMedium = style(14, FontWeight.Normal, 1.55f), bodySmall = style(12, FontWeight.Normal, 1.5f), // النص
    labelLarge = style(14, FontWeight.SemiBold), labelMedium = style(12, FontWeight.SemiBold), labelSmall = style(11, FontWeight.SemiBold), // الأزرار والتسميات
)
