package com.example.data.model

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

data class Milestone(
    val id: Long = 0L,
    val title: String,
    val targetEpochDay: Long,
    val startEpochDay: Long,
    val category: MilestoneCategory = MilestoneCategory.EVENT,
    val palette: MilestonePalette = MilestonePalette.TERRACOTTA,
    val note: String = "",
    val repeatYearly: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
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
        createdAtMillis = createdAtMillis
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
            createdAtMillis = entity.createdAtMillis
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
