package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.model.DateUtils
import com.example.data.model.ImageStorageUtils
import com.example.data.model.Milestone
import com.example.data.model.WidgetColorUtils
import com.example.data.model.WidgetPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

enum class WidgetSizeStyle {
    SMALL_2X2,
    WIDE_4X2
}

object MilestoneWidgetUpdater {
    const val EXTRA_MILESTONE_ID = "extra_milestone_id"
    const val EXTRA_WIDGET_STYLE = "extra_widget_style"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun isPinSupported(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported
        } else {
            false
        }
    }

    /**
     * Requests the launcher to pin a new widget instance bound exclusively to [milestone].
     * Returns true if the system accepted the request dialog, false if unsupported.
     */
    fun requestPinWidget(
        context: Context,
        milestone: Milestone,
        style: WidgetSizeStyle
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false

        val providerClass = when (style) {
            WidgetSizeStyle.SMALL_2X2 -> CountdownSmallWidgetProvider::class.java
            WidgetSizeStyle.WIDE_4X2 -> CountdownWideWidgetProvider::class.java
        }
        val providerComponent = ComponentName(context, providerClass)

        val callbackIntent = Intent(context, WidgetPinSuccessReceiver::class.java).apply {
            action = WidgetPinSuccessReceiver.ACTION_PIN_SUCCESS
            putExtra(EXTRA_MILESTONE_ID, milestone.id)
            putExtra(EXTRA_WIDGET_STYLE, style.name)
        }

        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val requestCode = (milestone.id.toInt() * 31) + style.ordinal
        val successCallback = PendingIntent.getBroadcast(
            context,
            requestCode,
            callbackIntent,
            pendingFlags
        )

        val previewViews = buildRemoteViews(
            context = context,
            appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID,
            milestone = milestone,
            style = style,
            isUnbound = false
        )

        val extras = Bundle().apply {
            putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, previewViews)
        }

        return appWidgetManager.requestPinAppWidget(providerComponent, extras, successCallback)
    }

    fun updateSingleWidget(context: Context, appWidgetId: Int, style: WidgetSizeStyle) {
        scope.launch {
            val milestoneId = WidgetPreferences.getMilestoneIdForWidget(context, appWidgetId)
            val milestone = milestoneId?.let { id ->
                AppDatabase.getInstance(context).milestoneDao().getById(id)?.let(Milestone::fromEntity)
            }
            val views = buildRemoteViews(
                context = context,
                appWidgetId = appWidgetId,
                milestone = milestone,
                style = style,
                isUnbound = (milestoneId == null)
            )
            AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, views)
        }
    }

    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val smallIds = manager.getAppWidgetIds(
            ComponentName(context, CountdownSmallWidgetProvider::class.java)
        )
        val wideIds = manager.getAppWidgetIds(
            ComponentName(context, CountdownWideWidgetProvider::class.java)
        )
        if (smallIds.isEmpty() && wideIds.isEmpty()) return

        scope.launch {
            val dao = AppDatabase.getInstance(context).milestoneDao()
            val allById = dao.getAllOnce().associate { it.id to Milestone.fromEntity(it) }

            for (id in smallIds) {
                val milestoneId = WidgetPreferences.getMilestoneIdForWidget(context, id)
                val milestone = milestoneId?.let { allById[it] }
                val views = buildRemoteViews(
                    context = context,
                    appWidgetId = id,
                    milestone = milestone,
                    style = WidgetSizeStyle.SMALL_2X2,
                    isUnbound = (milestoneId == null)
                )
                manager.updateAppWidget(id, views)
            }

            for (id in wideIds) {
                val milestoneId = WidgetPreferences.getMilestoneIdForWidget(context, id)
                val milestone = milestoneId?.let { allById[it] }
                val views = buildRemoteViews(
                    context = context,
                    appWidgetId = id,
                    milestone = milestone,
                    style = WidgetSizeStyle.WIDE_4X2,
                    isUnbound = (milestoneId == null)
                )
                manager.updateAppWidget(id, views)
            }
            WidgetPreferences.notifyBindingsChanged()
        }
    }

    fun updateWidgetsForMilestone(context: Context, milestoneId: Long) {
        val manager = AppWidgetManager.getInstance(context)
        val smallIds = manager.getAppWidgetIds(
            ComponentName(context, CountdownSmallWidgetProvider::class.java)
        )
        val wideIds = manager.getAppWidgetIds(
            ComponentName(context, CountdownWideWidgetProvider::class.java)
        )

        val targetSmall = smallIds.filter {
            WidgetPreferences.getMilestoneIdForWidget(context, it) == milestoneId
        }
        val targetWide = wideIds.filter {
            WidgetPreferences.getMilestoneIdForWidget(context, it) == milestoneId
        }
        if (targetSmall.isEmpty() && targetWide.isEmpty()) {
            WidgetPreferences.notifyBindingsChanged()
            return
        }

        scope.launch {
            val milestone = AppDatabase.getInstance(context)
                .milestoneDao()
                .getById(milestoneId)
                ?.let(Milestone::fromEntity)

            for (id in targetSmall) {
                val views = buildRemoteViews(
                    context = context,
                    appWidgetId = id,
                    milestone = milestone,
                    style = WidgetSizeStyle.SMALL_2X2,
                    isUnbound = false
                )
                manager.updateAppWidget(id, views)
            }

            for (id in targetWide) {
                val views = buildRemoteViews(
                    context = context,
                    appWidgetId = id,
                    milestone = milestone,
                    style = WidgetSizeStyle.WIDE_4X2,
                    isUnbound = false
                )
                manager.updateAppWidget(id, views)
            }
            WidgetPreferences.notifyBindingsChanged()
        }
    }

    fun updateWidgetSync(
        context: Context,
        appWidgetId: Int,
        milestone: Milestone?,
        style: WidgetSizeStyle
    ) {
        val views = buildRemoteViews(
            context = context,
            appWidgetId = appWidgetId,
            milestone = milestone,
            style = style,
            isUnbound = false
        )
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, views)
    }

    private fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        milestone: Milestone?,
        style: WidgetSizeStyle,
        isUnbound: Boolean
    ): RemoteViews {
        val layoutRes = when (style) {
            WidgetSizeStyle.SMALL_2X2 -> R.layout.widget_countdown_small
            WidgetSizeStyle.WIDE_4X2 -> R.layout.widget_countdown_wide
        }
        val views = RemoteViews(context.packageName, layoutRes)

        if (milestone == null) {
            val title = context.getString(
                if (isUnbound) R.string.widget_missing_title else R.string.widget_deleted_title
            )
            val subtitle = context.getString(
                if (isUnbound) R.string.widget_missing_subtitle else R.string.widget_deleted_subtitle
            )
            views.setImageViewResource(R.id.widget_bg_image, R.drawable.bg_widget_neutral)
            views.setTextViewText(R.id.widget_title, title)
            views.setTextColor(R.id.widget_title, Color.parseColor("#1F1A17"))
            views.setTextViewText(R.id.widget_days_number, "?")
            views.setTextColor(R.id.widget_days_number, Color.parseColor("#D95338"))
            views.setTextViewText(R.id.widget_days_label, "")
            views.setTextViewText(R.id.widget_date, subtitle)
            views.setTextColor(R.id.widget_date, Color.parseColor("#6B5F55"))
            views.setInt(R.id.widget_date, "setBackgroundResource", 0)
            if (style == WidgetSizeStyle.WIDE_4X2) {
                views.setViewVisibility(R.id.widget_category, View.GONE)
                views.setViewVisibility(R.id.widget_progress, View.GONE)
            }

            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                val rebindIntent = Intent(context, WidgetConfigActivity::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val rebindPending = PendingIntent.getActivity(
                    context,
                    appWidgetId,
                    rebindIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, rebindPending)
            }
            return views
        }

        val today = DateUtils.todayEpochDay()
        val daysLeft = milestone.daysRemaining(today)
        val effectiveTarget = milestone.effectiveTargetEpochDay(today)

        val widthPx = if (style == WidgetSizeStyle.SMALL_2X2) 280 else 480
        val heightPx = if (style == WidgetSizeStyle.SMALL_2X2) 280 else 220
        val cornerPx = if (style == WidgetSizeStyle.SMALL_2X2) 44f else 40f

        var useDarkText = false
        val photoPath = milestone.backgroundImagePath
        val customArgb = milestone.customColorArgb

        when {
            !photoPath.isNullOrBlank() -> {
                val photoBitmap = ImageStorageUtils.createRoundedPhotoBitmap(
                    path = photoPath,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    cornerRadiusPx = cornerPx
                )
                if (photoBitmap != null) {
                    views.setImageViewBitmap(R.id.widget_bg_image, photoBitmap)
                } else {
                    val fallbackRes = when (style) {
                        WidgetSizeStyle.SMALL_2X2 -> milestone.palette.widgetBackgroundRes
                        WidgetSizeStyle.WIDE_4X2 -> milestone.palette.widgetWideBackgroundRes
                    }
                    views.setImageViewResource(R.id.widget_bg_image, fallbackRes)
                }
            }
            customArgb != null -> {
                val colorBitmap = ImageStorageUtils.createRoundedColorBitmap(
                    startColor = customArgb,
                    endColor = WidgetColorUtils.deriveGradientEnd(customArgb),
                    widthPx = widthPx,
                    heightPx = heightPx,
                    cornerRadiusPx = cornerPx,
                    horizontal = (style == WidgetSizeStyle.WIDE_4X2)
                )
                views.setImageViewBitmap(R.id.widget_bg_image, colorBitmap)
                useDarkText = WidgetColorUtils.isLightColor(customArgb)
            }
            else -> {
                val bgRes = when (style) {
                    WidgetSizeStyle.SMALL_2X2 -> milestone.palette.widgetBackgroundRes
                    WidgetSizeStyle.WIDE_4X2 -> milestone.palette.widgetWideBackgroundRes
                }
                views.setImageViewResource(R.id.widget_bg_image, bgRes)
            }
        }

        val primaryTextColor = if (useDarkText) Color.parseColor("#1F1A17") else Color.WHITE
        val secondaryTextColor = if (useDarkText) Color.parseColor("#CC1F1A17") else Color.parseColor("#E8FFFFFF")
        val pillBgRes = if (useDarkText) R.drawable.bg_widget_pill_dark else R.drawable.bg_widget_pill

        views.setTextViewText(R.id.widget_title, milestone.title)
        views.setTextColor(R.id.widget_title, primaryTextColor)
        views.setTextViewText(R.id.widget_days_number, DateUtils.formatDaysNumberText(daysLeft))
        views.setTextColor(R.id.widget_days_number, primaryTextColor)
        views.setTextViewText(R.id.widget_days_label, DateUtils.formatDaysStatusLabel(daysLeft))
        views.setTextColor(R.id.widget_days_label, secondaryTextColor)

        if (style == WidgetSizeStyle.SMALL_2X2) {
            views.setTextViewText(R.id.widget_date, DateUtils.formatCompactDateVi(effectiveTarget))
            views.setTextColor(R.id.widget_date, secondaryTextColor)
            views.setInt(R.id.widget_date, "setBackgroundResource", pillBgRes)
        } else {
            val categoryLabel = if (milestone.repeatYearly) {
                "${milestone.category.labelVi} • Hàng năm"
            } else {
                milestone.category.labelVi
            }
            views.setViewVisibility(R.id.widget_category, View.VISIBLE)
            views.setTextViewText(R.id.widget_category, categoryLabel)
            views.setTextColor(R.id.widget_category, secondaryTextColor)
            views.setInt(R.id.widget_category, "setBackgroundResource", pillBgRes)
            views.setTextViewText(R.id.widget_date, DateUtils.formatFullDateVi(effectiveTarget))
            views.setTextColor(R.id.widget_date, secondaryTextColor)
            views.setInt(R.id.widget_date, "setBackgroundResource", 0)
            views.setViewVisibility(R.id.widget_progress, View.VISIBLE)
            val progressPct = (milestone.progress(today) * 100f).toInt().coerceIn(4, 100)
            views.setProgressBar(R.id.widget_progress, 100, progressPct, false)
            if (useDarkText && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                views.setColorStateList(
                    R.id.widget_progress,
                    "setProgressTintList",
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#FF1F1A17"))
                )
                views.setColorStateList(
                    R.id.widget_progress,
                    "setProgressBackgroundTintList",
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#331F1A17"))
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                views.setColorStateList(
                    R.id.widget_progress,
                    "setProgressTintList",
                    android.content.res.ColorStateList.valueOf(Color.WHITE)
                )
                views.setColorStateList(
                    R.id.widget_progress,
                    "setProgressBackgroundTintList",
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#38FFFFFF"))
                )
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.ACTION_OPEN_MILESTONE"
            putExtra(EXTRA_MILESTONE_ID, milestone.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val reqCode = if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            10_000 + appWidgetId
        } else {
            milestone.id.toInt()
        }
        val openPending = PendingIntent.getActivity(
            context,
            reqCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPending)

        return views
    }
}
