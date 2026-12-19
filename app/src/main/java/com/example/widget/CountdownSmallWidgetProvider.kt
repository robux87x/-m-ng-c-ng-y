package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import com.example.data.model.WidgetPreferences

class CountdownSmallWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            MilestoneWidgetUpdater.updateSingleWidget(
                context = context,
                appWidgetId = appWidgetId,
                style = WidgetSizeStyle.SMALL_2X2
            )
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            WidgetPreferences.removeWidget(context, appWidgetId)
        }
    }
}
