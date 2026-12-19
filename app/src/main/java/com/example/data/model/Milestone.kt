package com.example.data.model

import android.graphics.Color as AndroidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.School
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.data.local.MilestoneEntity

enum class MilestoneCategory(
    val labelVi: String,
    val icon: ImageVector
) {
    EVENT("Sự kiện", Icons.Rounded.Event),
    BIRTHDAY("Sinh nhật", Icons.Rounded.Cake),
    TRAVEL("Du lịch", Icons.Rounded.Flight),
    STUDY("Thi cử", Icons.Rounded.School),
    ANNIVERSARY("Kỷ niệm", Icons.Rounded.Favorite),
    HOLIDAY("Lễ Tết", Icons.Rounded.Celebration),
    PERSONAL("Mục tiêu", Icons.Rounded.Flag);

    companion object {
        fun fromName(name: String): MilestoneCategory =
            entries.firstOrNull { it.name == name } ?: EVENT
    }
}

enum class MilestonePalette(
    val labelVi: String,
    val accentColor: Color,
    val softContainerColor: Color,
    val darkAccentColor: Color,
    val darkContainerColor: Color,
    val widgetBackgroundRes: Int,
    val widgetWideBackgroundRes: Int,
    val widgetAccentHex: Int
) {
    TERRACOTTA(
        labelVi = "Cam đất",
        accentColor = Color(0xFFD95338),
        softContainerColor = Color(0xFFFDECE7),
        darkAccentColor = Color(0xFFFF8870),
        darkContainerColor = Color(0xFF472119),
        widgetBackgroundRes = R.drawable.bg_widget_terracotta,
        widgetWideBackgroundRes = R.drawable.bg_widget_terracotta_wide,
        widgetAccentHex = 0xFFD95338.toInt()
    ),
    SAGE(
        labelVi = "Xanh lá",
        accentColor = Color(0xFF2E6F5E),
        softContainerColor = Color(0xFFE5F2ED),
        darkAccentColor = Color(0xFF72C9B0),
        darkContainerColor = Color(0xFF1A352E),
        widgetBackgroundRes = R.drawable.bg_widget_sage,
        widgetWideBackgroundRes = R.drawable.bg_widget_sage_wide,
        widgetAccentHex = 0xFF2E6F5E.toInt()
    ),
    COBALT(
        labelVi = "Xanh biển",
        accentColor = Color(0xFF2B5B84),
        softContainerColor = Color(0xFFE5EFF8),
        darkAccentColor = Color(0xFF81B9E8),
        darkContainerColor = Color(0xFF192D3F),
        widgetBackgroundRes = R.drawable.bg_widget_cobalt,
        widgetWideBackgroundRes = R.drawable.bg_widget_cobalt_wide,
        widgetAccentHex = 0xFF2B5B84.toInt()
    ),
    AMBER(
        labelVi = "Hổ phách",
        accentColor = Color(0xFFC27B16),
        softContainerColor = Color(0xFFFDF2DA),
        darkAccentColor = Color(0xFFF2BE63),
        darkContainerColor = Color(0xFF3E2B10),
        widgetBackgroundRes = R.drawable.bg_widget_amber,
        widgetWideBackgroundRes = R.drawable.bg_widget_amber_wide,
        widgetAccentHex = 0xFFC27B16.toInt()
    ),
    PLUM(
        labelVi = "Tím mận",
        accentColor = Color(0xFF7D3E63),
        softContainerColor = Color(0xFFF5E7F0),
        darkAccentColor = Color(0xFFDC9AC0),
        darkContainerColor = Color(0xFF3A1D2F),
        widgetBackgroundRes = R.drawable.bg_widget_plum,
        widgetWideBackgroundRes = R.drawable.bg_widget_plum_wide,
        widgetAccentHex = 0xFF7D3E63.toInt()
    ),
    SLATE(
        labelVi = "Xám than",
        accentColor = Color(0xFF3D4752),
        softContainerColor = Color(0xFFEBEEF1),
        darkAccentColor = Color(0xFFA9B6C4),
        darkContainerColor = Color(0xFF22282F),
        widgetBackgroundRes = R.drawable.bg_widget_slate,
        widgetWideBackgroundRes = R.drawable.bg_widget_slate_wide,
        widgetAccentHex = 0xFF3D4752.toInt()
    );

    companion object {
        fun fromName(name: String): MilestonePalette =
            entries.firstOrNull { it.name == name } ?: TERRACOTTA
    }
}

object WidgetColorUtils {
    /** Relative luminance (0f = black, 1f = white). */
    fun luminance(argb: Int): Float {
        val r = AndroidColor.red(argb) / 255f
        val g = AndroidColor.green(argb) / 255f
        val b = AndroidColor.blue(argb) / 255f
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }

    /** True if the solid color is bright enough that dark ink is more legible than white ink. */
    fun isLightColor(argb: Int): Boolean = luminance(argb) > 0.64f

    /** Derives a rich slightly darker end color for smooth diagonal gradients on custom 16M colors. */
    fun deriveGradientEnd(argb: Int): Int {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(argb, hsv)
        hsv[2] = (hsv[2] * 0.78f).coerceIn(0f, 1f)
        hsv[1] = (hsv[1] * 1.12f).coerceIn(0f, 1f)
        return AndroidColor.HSVToColor(hsv)
    }

    /** Ensures accent tint used against white or dark UI surfaces stays readable. */
    fun readableAccentOnSurface(argb: Int, darkSurface: Boolean): Color {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(argb, hsv)
        if (darkSurface && hsv[2] < 0.72f) {
            hsv[2] = 0.80f
            hsv[1] = (hsv[1] * 0.85f).coerceIn(0f, 1f)
        } else if (!darkSurface && hsv[2] > 0.78f && hsv[1] < 0.35f) {
            // Very pale/white custom color -> deepen slightly for text legibility on ivory cards
            hsv[2] = 0.45f
        } else if (!darkSurface && luminance(argb) > 0.72f) {
            hsv[2] = (hsv[2] * 0.68f).coerceIn(0f, 1f)
        }
        return Color(AndroidColor.HSVToColor(hsv))
    }

    fun formatHexRgb(argb: Int): String {
        return String.format("#%06X", argb and 0xFFFFFF)
    }

    fun parseHexRgb(input: String): Int? {
        val clean = input.trim().removePrefix("#")
        if (clean.length != 6) return null
        return runCatching {
            val rgb = clean.toLong(16).toInt()
            rgb or (0xFF shl 24)
        }.getOrNull()
    }
}

data class Milestone(
    val id: Long = 0L,
    val title: String,
    val targetEpochDay: Long,
    val startEpochDay: Long,
    val category: MilestoneCategory = MilestoneCategory.EVENT,
    val palette: MilestonePalette = MilestonePalette.TERRACOTTA,
    val note: String = "",
    val repeatYearly: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val customColorArgb: Int? = null,
    val backgroundImagePath: String? = null
) {
    /** True when user picked a custom photo background that currently exists or is set. */
    val hasCustomPhoto: Boolean
        get() = !backgroundImagePath.isNullOrBlank()

    /** Base ARGB color representing the milestone's theme (custom 16M color or preset palette accent). */
    val baseAccentArgb: Int
        get() = customColorArgb ?: palette.widgetAccentHex

    /** True when the widget card background uses dark text instead of white text. */
    val usesDarkWidgetText: Boolean
        get() = !hasCustomPhoto && customColorArgb != null && WidgetColorUtils.isLightColor(customColorArgb)

    fun accentColor(darkTheme: Boolean): Color {
        val custom = customColorArgb
        return if (custom != null) {
            WidgetColorUtils.readableAccentOnSurface(custom, darkTheme)
        } else {
            if (darkTheme) palette.darkAccentColor else palette.accentColor
        }
    }

    fun softContainerColor(darkTheme: Boolean): Color {
        val custom = customColorArgb
        return if (custom != null) {
            Color(custom).copy(alpha = if (darkTheme) 0.24f else 0.14f)
        } else {
            if (darkTheme) palette.darkContainerColor else palette.softContainerColor
        }
    }

    fun widgetGradientColors(): List<Color> {
        val custom = customColorArgb
        return if (custom != null) {
            listOf(Color(custom), Color(WidgetColorUtils.deriveGradientEnd(custom)))
        } else {
            when (palette) {
                MilestonePalette.TERRACOTTA -> listOf(Color(0xFFE46447), Color(0xFFBC3F24))
                MilestonePalette.SAGE -> listOf(Color(0xFF3A8773), Color(0xFF215547))
                MilestonePalette.COBALT -> listOf(Color(0xFF3A71A1), Color(0xFF1F4568))
                MilestonePalette.AMBER -> listOf(Color(0xFFD89124), Color(0xFFA6650A))
                MilestonePalette.PLUM -> listOf(Color(0xFF954F78), Color(0xFF5F2B4A))
                MilestonePalette.SLATE -> listOf(Color(0xFF4E5B69), Color(0xFF29313A))
            }
        }
    }

    /** Effective next target date (advances yearly if repeatYearly is true and date has passed). */
    fun effectiveTargetEpochDay(todayEpochDay: Long = DateUtils.todayEpochDay()): Long {
        return if (repeatYearly) {
            DateUtils.nextYearlyOccurrence(targetEpochDay, todayEpochDay)
        } else {
            targetEpochDay
        }
    }

    /** Positive = upcoming days left, 0 = today, negative = days passed. */
    fun daysRemaining(todayEpochDay: Long = DateUtils.todayEpochDay()): Long {
        return effectiveTargetEpochDay(todayEpochDay) - todayEpochDay
    }

    /** Normalized progress from start date to effective target date (0f..1f). */
    fun progress(todayEpochDay: Long = DateUtils.todayEpochDay()): Float {
        val target = effectiveTargetEpochDay(todayEpochDay)
        if (todayEpochDay >= target) return 1f
        val effectiveStart = if (repeatYearly && target != targetEpochDay) {
            DateUtils.shiftYear(target, -1)
        } else {
            startEpochDay
        }
        val total = (target - effectiveStart).coerceAtLeast(1L)
        val elapsed = (todayEpochDay - effectiveStart).coerceIn(0L, total)
        return (elapsed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    }

    fun toEntity(): MilestoneEntity = MilestoneEntity(
        id = id,
        title = title,
        targetEpochDay = targetEpochDay,
        startEpochDay = startEpochDay,
        categoryName = category.name,
        paletteName = palette.name,
        note = note,
        repeatYearly = repeatYearly,
        createdAtMillis = createdAtMillis,
        customColorArgb = customColorArgb,
        backgroundImagePath = backgroundImagePath
    )

    companion object {
        fun fromEntity(entity: MilestoneEntity): Milestone = Milestone(
            id = entity.id,
            title = entity.title,
            targetEpochDay = entity.targetEpochDay,
            startEpochDay = entity.startEpochDay,
            category = MilestoneCategory.fromName(entity.categoryName),
            palette = MilestonePalette.fromName(entity.paletteName),
            note = entity.note,
            repeatYearly = entity.repeatYearly,
            createdAtMillis = entity.createdAtMillis,
            customColorArgb = entity.customColorArgb,
            backgroundImagePath = entity.backgroundImagePath
        )
    }
}

data class QuickSuggestion(
    val title: String,
    val category: MilestoneCategory,
    val palette: MilestonePalette,
    val repeatYearly: Boolean,
    val defaultDaysAhead: Int
)

val DefaultQuickSuggestions = listOf(
    QuickSuggestion(
        title = "Tết Nguyên Đán",
        category = MilestoneCategory.HOLIDAY,
        palette = MilestonePalette.TERRACOTTA,
        repeatYearly = true,
        defaultDaysAhead = 45
    ),
    QuickSuggestion(
        title = "Sinh nhật",
        category = MilestoneCategory.BIRTHDAY,
        palette = MilestonePalette.AMBER,
        repeatYearly = true,
        defaultDaysAhead = 30
    ),
    QuickSuggestion(
        title = "Chuyến du lịch",
        category = MilestoneCategory.TRAVEL,
        palette = MilestonePalette.COBALT,
        repeatYearly = false,
        defaultDaysAhead = 21
    ),
    QuickSuggestion(
        title = "Kỳ thi quan trọng",
        category = MilestoneCategory.STUDY,
        palette = MilestonePalette.SAGE,
        repeatYearly = false,
        defaultDaysAhead = 14
    ),
    QuickSuggestion(
        title = "Ngày kỷ niệm",
        category = MilestoneCategory.ANNIVERSARY,
        palette = MilestonePalette.PLUM,
        repeatYearly = true,
        defaultDaysAhead = 60
    )
)
