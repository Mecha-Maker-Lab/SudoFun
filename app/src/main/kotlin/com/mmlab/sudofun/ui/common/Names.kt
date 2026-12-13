package com.mmlab.sudofun.ui.common // مكوّنات الواجهة المشتركة

import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.data.ThemeId // السمة
import com.mmlab.sudofun.designsystem.theme.SudoTheme // سمة نظام التصميم
import com.mmlab.sudofun.domain.logic.Technique // التقنية
import com.mmlab.sudofun.domain.model.Level // المستوى
import com.mmlab.sudofun.domain.model.Variant // النمط
import com.mmlab.sudofun.domain.progress.Achievement // الإنجاز

/** تحويل معرّفات المجال إلى نصوص الموارد (مكان واحد لكل الأسماء). */
object Names {
    /** اسم المستوى. */
    fun level(l: Level): Int = when (l) { Level.EASY -> R.string.level_easy; Level.MEDIUM -> R.string.level_medium; Level.HARD -> R.string.level_hard; Level.EXPERT -> R.string.level_expert; Level.MASTER -> R.string.level_master; Level.EXTREME -> R.string.level_extreme } // الأسماء الستة
    /** اسم النمط. */
    fun variant(v: Variant): Int = when (v) { Variant.CLASSIC -> R.string.variant_classic; Variant.KIDS4 -> R.string.variant_kids4; Variant.KIDS6 -> R.string.variant_kids6; Variant.DIAGONAL -> R.string.variant_diagonal; Variant.KILLER -> R.string.variant_killer } // الأنماط
    /** اسم السمة. */
    fun theme(t: ThemeId): Int = when (t) { ThemeId.TRADITIONAL -> R.string.theme_traditional; ThemeId.JAPANESE -> R.string.theme_japanese; ThemeId.CHINESE -> R.string.theme_chinese; ThemeId.ARABIC -> R.string.theme_arabic } // السمات
    /** وصف السمة. */
    fun themeDesc(t: ThemeId): Int = when (t) { ThemeId.TRADITIONAL -> R.string.theme_traditional_desc; ThemeId.JAPANESE -> R.string.theme_japanese_desc; ThemeId.CHINESE -> R.string.theme_chinese_desc; ThemeId.ARABIC -> R.string.theme_arabic_desc } // الأوصاف
    /** سمة نظام التصميم المقابلة. */
    fun sudo(t: ThemeId): SudoTheme = SudoTheme.valueOf(t.name) // الأسماء متطابقة
    /** اسم التقنية. */
    fun technique(t: Technique): Int = when (t) { // الأسماء
        Technique.FULL_HOUSE -> R.string.tech_full_house; Technique.HIDDEN_SINGLE -> R.string.tech_hidden_single; Technique.CAGE_COMBINATION -> R.string.tech_cage_combination // الدرجة 1
        Technique.NAKED_SINGLE -> R.string.tech_naked_single; Technique.POINTING -> R.string.tech_pointing; Technique.CLAIMING -> R.string.tech_claiming // 2 و3
        Technique.NAKED_PAIR -> R.string.tech_naked_pair; Technique.HIDDEN_PAIR -> R.string.tech_hidden_pair; Technique.INNIES_OUTIES -> R.string.tech_innies_outies // 3
        Technique.NAKED_TRIPLE -> R.string.tech_naked_triple; Technique.HIDDEN_TRIPLE -> R.string.tech_hidden_triple; Technique.X_WING -> R.string.tech_x_wing; Technique.TURBOT_FISH -> R.string.tech_turbot_fish // 4
        Technique.SWORDFISH -> R.string.tech_swordfish; Technique.XY_WING -> R.string.tech_xy_wing; Technique.XYZ_WING -> R.string.tech_xyz_wing; Technique.NAKED_QUAD -> R.string.tech_naked_quad; Technique.HIDDEN_QUAD -> R.string.tech_hidden_quad // 5
        Technique.JELLYFISH -> R.string.tech_jellyfish; Technique.SIMPLE_COLORING -> R.string.tech_simple_coloring; Technique.XY_CHAIN -> R.string.tech_xy_chain // 6
    }
    /** شرح التقنية. */
    fun techniqueDesc(t: Technique): Int = when (t) { // الشروح
        Technique.FULL_HOUSE -> R.string.techd_full_house; Technique.HIDDEN_SINGLE -> R.string.techd_hidden_single; Technique.CAGE_COMBINATION -> R.string.techd_cage_combination // 1
        Technique.NAKED_SINGLE -> R.string.techd_naked_single; Technique.POINTING -> R.string.techd_pointing; Technique.CLAIMING -> R.string.techd_claiming // 2 و3
        Technique.NAKED_PAIR -> R.string.techd_naked_pair; Technique.HIDDEN_PAIR -> R.string.techd_hidden_pair; Technique.INNIES_OUTIES -> R.string.techd_innies_outies // 3
        Technique.NAKED_TRIPLE -> R.string.techd_naked_triple; Technique.HIDDEN_TRIPLE -> R.string.techd_hidden_triple; Technique.X_WING -> R.string.techd_x_wing; Technique.TURBOT_FISH -> R.string.techd_turbot_fish // 4
        Technique.SWORDFISH -> R.string.techd_swordfish; Technique.XY_WING -> R.string.techd_xy_wing; Technique.XYZ_WING -> R.string.techd_xyz_wing; Technique.NAKED_QUAD -> R.string.techd_naked_quad; Technique.HIDDEN_QUAD -> R.string.techd_hidden_quad // 5
        Technique.JELLYFISH -> R.string.techd_jellyfish; Technique.SIMPLE_COLORING -> R.string.techd_simple_coloring; Technique.XY_CHAIN -> R.string.techd_xy_chain // 6
    }
    /** عنوان الإنجاز ووصفه. */
    fun achievement(a: Achievement): Pair<Int, Int> = when (a) { // الأسماء
        Achievement.FIRST_WIN -> R.string.ach_first_win to R.string.ach_first_win_desc // أول فوز
        Achievement.FLAWLESS -> R.string.ach_flawless to R.string.ach_flawless_desc // بلا أخطاء
        Achievement.NO_HINTS -> R.string.ach_no_hints to R.string.ach_no_hints_desc // بلا تلميحات
        Achievement.DAILY_STREAK_7 -> R.string.ach_daily_streak_7 to R.string.ach_daily_streak_7_desc // أسبوع
        Achievement.EASY_DONE -> R.string.ach_easy_done to R.string.ach_level_desc // سهل
        Achievement.MEDIUM_DONE -> R.string.ach_medium_done to R.string.ach_level_desc // متوسط
        Achievement.HARD_DONE -> R.string.ach_hard_done to R.string.ach_level_desc // صعب
        Achievement.EXPERT_DONE -> R.string.ach_expert_done to R.string.ach_level_desc // خبير
        Achievement.MASTER_DONE -> R.string.ach_master_done to R.string.ach_level_desc // محترف
        Achievement.EXTREME_DONE -> R.string.ach_extreme_done to R.string.ach_level_desc // أقصى
        Achievement.KIDS_WIN -> R.string.ach_kids_win to R.string.ach_kids_win_desc // الأطفال
        Achievement.DIAGONAL_WIN -> R.string.ach_diagonal_win to R.string.ach_diagonal_win_desc // القطري
        Achievement.KILLER_WIN -> R.string.ach_killer_win to R.string.ach_killer_win_desc // Killer
        Achievement.ARCHIVE_10 -> R.string.ach_archive_10 to R.string.ach_archive_10_desc // الأرشيف
        Achievement.MONTH_TROPHY -> R.string.ach_month_trophy to R.string.ach_month_trophy_desc // الشهر
    }
    /** اسم صورة الأطفال (للوصف الصوتي). */
    fun kidsPicture(d: Int): Int = listOf(R.string.kids_picture_1, R.string.kids_picture_2, R.string.kids_picture_3, R.string.kids_picture_4, R.string.kids_picture_5, R.string.kids_picture_6)[(d - 1).coerceIn(0, 5)] // الأسماء
}
